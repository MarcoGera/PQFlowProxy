package com.flowproxy.tgws

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.flowPrefs: DataStore<Preferences> by preferencesDataStore(name = "flowproxy_settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val PORT = stringPreferencesKey("port")
        val BIND = stringPreferencesKey("bind")
        val POOL = intPreferencesKey("pool")
        val CF = booleanPreferencesKey("cf")
        val CF_DOMAIN = stringPreferencesKey("cf_domain")
        val SECRET = stringPreferencesKey("secret")
        val AUTOSTART = booleanPreferencesKey("autostart")
        val DC_AUTO = booleanPreferencesKey("dc_auto")
        val DC2 = stringPreferencesKey("dc2")
        val DC4 = stringPreferencesKey("dc4")
        val THEME = stringPreferencesKey("theme")
    }

    val port: Flow<String> = context.flowPrefs.data.map { it[Keys.PORT] ?: "1443" }
    val bind: Flow<String> = context.flowPrefs.data.map { it[Keys.BIND] ?: "127.0.0.1" }
    val pool: Flow<Int> = context.flowPrefs.data.map { it[Keys.POOL] ?: 4 }
    val cfEnabled: Flow<Boolean> = context.flowPrefs.data.map { it[Keys.CF] ?: true }
    val cfDomain: Flow<String> = context.flowPrefs.data.map { it[Keys.CF_DOMAIN] ?: "" }
    val secret: Flow<String> = context.flowPrefs.data.map { it[Keys.SECRET] ?: "" }
    val autostart: Flow<Boolean> = context.flowPrefs.data.map { it[Keys.AUTOSTART] ?: false }
    val dcAuto: Flow<Boolean> = context.flowPrefs.data.map { it[Keys.DC_AUTO] ?: true }
    val dc2: Flow<String> = context.flowPrefs.data.map { it[Keys.DC2] ?: "149.154.167.220" }
    val dc4: Flow<String> = context.flowPrefs.data.map { it[Keys.DC4] ?: "149.154.167.220" }
    val theme: Flow<String> = context.flowPrefs.data.map {
        val saved = it[Keys.THEME] ?: "dark"
        if (saved == "system") "dark" else saved
    }

    suspend fun ensureSecret(): String {
        val current = secret.first().trim()
        if (isValidSecret(current)) return current
        val bytes = ByteArray(16)
        java.security.SecureRandom().nextBytes(bytes)
        val generated = bytes.joinToString("") { "%02x".format(it) }
        context.flowPrefs.edit { it[Keys.SECRET] = generated }
        return generated
    }

    suspend fun saveAll(
        port: String,
        bind: String,
        pool: Int,
        cfEnabled: Boolean,
        cfDomain: String,
        autostart: Boolean,
        dcAuto: Boolean,
        dc2: String,
        dc4: String,
        theme: String
    ) {
        context.flowPrefs.edit {
            it[Keys.PORT] = port.trim()
            it[Keys.BIND] = bind.trim().ifBlank { "127.0.0.1" }
            it[Keys.POOL] = pool.coerceIn(0, 16)
            it[Keys.CF] = cfEnabled
            it[Keys.CF_DOMAIN] = cfDomain.trim()
            it[Keys.AUTOSTART] = autostart
            it[Keys.DC_AUTO] = dcAuto
            it[Keys.DC2] = dc2.trim()
            it[Keys.DC4] = dc4.trim()
            it[Keys.THEME] = theme
        }
    }

    suspend fun saveTheme(theme: String) {
        context.flowPrefs.edit { it[Keys.THEME] = theme }
    }

    companion object {
        fun isValidSecret(value: String): Boolean =
            value.length == 32 && value.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
    }
}
