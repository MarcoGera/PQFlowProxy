package com.flowproxy.tgws

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogEntry(
    val time: String,
    val level: String,
    val tag: String,
    val message: String
)

object AppLog {
    const val TAG = "PQFlowProxy"
    private const val NATIVE_TAG = "TgWsProxy"
    private const val MAX_ENTRIES = 500

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val entries = ArrayList<LogEntry>()
    private val seen = LinkedHashSet<String>()

    @Volatile
    private var snapshot: List<LogEntry> = emptyList()

    fun getEntries(): List<LogEntry> = snapshot

    @Synchronized
    fun add(
        level: String,
        tag: String,
        message: String,
        time: String = timeFormat.format(Date()),
        logToAndroid: Boolean = true
    ) {
        val key = "$level|$tag|$message"
        if (!seen.add(key)) return
        val entry = LogEntry(time, level, tag, message)
        entries.add(entry)
        while (entries.size > MAX_ENTRIES) {
            val removed = entries.removeAt(0)
            seen.remove("$removed.level|$removed.tag|$removed.message")
        }
        snapshot = entries.toList()
        if (logToAndroid) {
            Log.println(androidLevel(level), tag, message)
        }
    }

    fun d(message: String, tag: String = TAG) = add("D", tag, message)
    fun i(message: String, tag: String = TAG) = add("I", tag, message)
    fun w(message: String, tag: String = TAG) = add("W", tag, message)
    fun e(message: String, tag: String = TAG) = add("E", tag, message)

    @Synchronized
    fun clear() {
        entries.clear()
        seen.clear()
        snapshot = emptyList()
    }

    suspend fun pullNativeLogs() = withContext(Dispatchers.IO) {
        try {
            val process = Runtime.getRuntime().exec(
                arrayOf("logcat", "-d", "-t", "400", "-v", "threadtime", "-s", "$NATIVE_TAG:V", "$TAG:V")
            )
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val lines = ArrayList<String>()
            reader.useLines { seq -> seq.forEach { lines.add(it) } }
            try { process.waitFor() } catch (_: InterruptedException) {}
            for (line in lines) {
                parseThreadTime(line)?.let { (time, level, tag, msg) ->
                    // Show all engine events under our own brand, never the native tag.
                    if (tag != TAG) add(level, TAG, msg, time = time, logToAndroid = false)
                }
            }
        } catch (_: Exception) {
        }
    }

    private val threadTime = Regex(
        """^(\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{3})\s+\d+\s+\d+\s+([VDIWEA])\s+([^\s:]+):\s?(.*)$"""
    )
    private val brief = Regex("""^([VDIWEA])/([^()]+)\(\s*\d+\):\s?(.*)$""")

    private fun parseThreadTime(line: String): LogEntry? {
        threadTime.matchEntire(line)?.let { m ->
            return LogEntry(m.groupValues[1].substring(6), m.groupValues[2], m.groupValues[3], m.groupValues[4])
        }
        brief.matchEntire(line)?.let { m ->
            return LogEntry(timeFormat.format(Date()), m.groupValues[1], m.groupValues[2].trim(), m.groupValues[3])
        }
        return null
    }

    private fun androidLevel(level: String): Int = when (level) {
        "V" -> Log.VERBOSE
        "D" -> Log.DEBUG
        "W" -> Log.WARN
        "E" -> Log.ERROR
        "A" -> Log.ASSERT
        else -> Log.INFO
    }
}
