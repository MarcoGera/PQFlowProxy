package com.flowproxy.tgws

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket

class ProxyService : Service() {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var wakeLock: PowerManager.WakeLock? = null
    private var statsJob: Job? = null
    @Volatile private var running = false

    companion object {
        const val ACTION_START = "com.flowproxy.tgws.START"
        const val ACTION_STOP = "com.flowproxy.tgws.STOP"
        const val EXTRA_PORT = "port"
        const val EXTRA_BIND = "bind"
        const val EXTRA_POOL = "pool"
        const val EXTRA_CF = "cf"
        const val EXTRA_DOMAIN = "domain"
        const val EXTRA_SECRET = "secret"
        const val EXTRA_DC_IPS = "dc_ips"

        private const val CHANNEL_ID = "flowproxy_channel"
        private const val NOTIFICATION_ID = 3001
        private const val TAG = "PQFlowProxy"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val port = intent.getIntExtra(EXTRA_PORT, 1443)
                val bind = intent.getStringExtra(EXTRA_BIND) ?: "127.0.0.1"
                val pool = intent.getIntExtra(EXTRA_POOL, 4)
                val cf = intent.getBooleanExtra(EXTRA_CF, true)
                val domain = intent.getStringExtra(EXTRA_DOMAIN) ?: ""
                val secret = intent.getStringExtra(EXTRA_SECRET).orEmpty()
                val dcIps = intent.getStringExtra(EXTRA_DC_IPS) ?: ""
                startProxy(bind, port, pool, cf, domain, secret, dcIps)
            }
            ACTION_STOP -> stopProxy()
            else -> if (!running) stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startProxy(
        bind: String,
        port: Int,
        pool: Int,
        cf: Boolean,
        domain: String,
        secret: String,
        dcIps: String
    ) {
        if (running) return
        startForegroundCompat(createNotification(getString(R.string.notification_starting)))
        acquireWakeLock()

        Thread {
            try {
                if (!portAvailable(bind, port)) {
                    AppLog.e("Порт $port занят на $bind")
                    scope.launch(Dispatchers.Main) {
                        Toast.makeText(this@ProxyService, getString(R.string.port_busy, port), Toast.LENGTH_SHORT).show()
                        updateNotification(getString(R.string.port_busy, port))
                    }
                    stopSelf()
                    return@Thread
                }

                AppLog.d("Конфигурация ядра: pool=$pool cf=$cf domain=${domain.ifBlank { "auto" }}")
                NativeProxy.configure(
                    poolSize = pool,
                    cfEnabled = cf,
                    cfDomain = if (cf) domain else "",
                    cacheDir = cacheDir.absolutePath
                )
                val result = NativeProxy.start(bind, port, dcIps, secret, 1)
                if (result == 0) {
                    running = true
                    _isRunning.value = true
                    AppLog.i("Прокси запущен на $bind:$port")
                    updateNotification(getString(R.string.notification_running))
                    startStatsLoop(port)
                } else {
                    AppLog.e("Ошибка запуска ядра, код $result")
                    updateNotification(getString(R.string.start_failed, result))
                    stopSelf()
                }
            } catch (e: Throwable) {
                AppLog.e("Ошибка запуска: ${e.javaClass.simpleName}: ${e.message.orEmpty()}")
                updateNotification(getString(R.string.start_error, e.message.orEmpty()))
                stopSelf()
            }
        }.start()
    }

    private fun startStatsLoop(port: Int) {
        statsJob?.cancel()
        statsJob = scope.launch {
            while (isActive && running) {
                delay(4000)
                try {
                    val stats = NativeProxy.stats() ?: continue
                    val up = extract(stats, "up=")
                    val down = extract(stats, "down=")
                    AppLog.d("Трафик ↑$up ↓$down · порт $port")
                    updateNotification(getString(R.string.notification_traffic, up, down, port))
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun extract(text: String, key: String): String {
        val i = text.indexOf(key)
        if (i < 0) return "0B"
        val start = i + key.length
        val end = text.indexOf(' ', start)
        return if (end < 0) text.substring(start) else text.substring(start, end)
    }

    private fun portAvailable(host: String, port: Int): Boolean = try {
        ServerSocket().use { it.reuseAddress = true; it.bind(InetSocketAddress(InetAddress.getByName(host), port)); true }
    } catch (_: Exception) { false }

    private fun stopProxy() {
        if (!running) {
            stopSelf()
            return
        }
        running = false
        _isRunning.value = false
        statsJob?.cancel()
        statsJob = null
        AppLog.i("Остановка прокси, вызов StopProxy")
        Thread {
            try { NativeProxy.stop() } catch (e: Exception) { AppLog.e("Ошибка остановки: ${e.message.orEmpty()}") }
            releaseWakeLock()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }.start()
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, createNotification(text))
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.notification_channel),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(false)
                }
            )
        }
    }

    private fun createNotification(text: String): Notification {
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stop = PendingIntent.getService(
            this, 1,
            Intent(this, ProxyService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_stat_flow)
            .setContentIntent(open)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, getString(R.string.stop), stop)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(PowerManager::class.java)
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PQFlowProxy::lock").apply {
                acquire(30 * 60 * 1000L)
            }
        } catch (_: Exception) {}
    }

    private fun releaseWakeLock() {
        try { if (wakeLock?.isHeld == true) wakeLock?.release() } catch (_: Exception) {}
        wakeLock = null
    }

    override fun onDestroy() {
        statsJob?.cancel()
        releaseWakeLock()
        _isRunning.value = false
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
