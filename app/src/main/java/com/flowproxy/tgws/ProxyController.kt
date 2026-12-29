package com.flowproxy.tgws

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.first

object ProxyController {

    suspend fun start(context: Context) {
        val store = SettingsStore(context)
        val port = store.port.first().toIntOrNull() ?: 1443
        val bind = store.bind.first().trim().ifBlank { "127.0.0.1" }
        val pool = store.pool.first()
        val cf = store.cfEnabled.first()
        val domain = store.cfDomain.first()
        val secret = store.ensureSecret()
        val dcAuto = store.dcAuto.first()
        val dc2 = store.dc2.first()
        val dc4 = store.dc4.first()

        val dcIps = if (dcAuto) "" else buildList {
            if (dc2.isNotBlank()) add("2:$dc2")
            if (dc4.isNotBlank()) add("4:$dc4")
        }.joinToString(",")

        AppLog.i(
            "Запуск: $bind:$port · пул=$pool · CF=${if (cf) "вкл" else "выкл"}" +
                (if (cf && domain.isNotBlank()) " · домен=$domain" else "") +
                " · DC=${dcIps.ifBlank { "авто" }}"
        )
        ContextCompat.startForegroundService(
            context,
            Intent(context, ProxyService::class.java).apply {
                action = ProxyService.ACTION_START
                putExtra(ProxyService.EXTRA_PORT, port)
                putExtra(ProxyService.EXTRA_BIND, bind)
                putExtra(ProxyService.EXTRA_POOL, pool)
                putExtra(ProxyService.EXTRA_CF, cf)
                putExtra(ProxyService.EXTRA_DOMAIN, domain)
                putExtra(ProxyService.EXTRA_SECRET, secret)
                putExtra(ProxyService.EXTRA_DC_IPS, dcIps)
            }
        )
    }

    fun stop(context: Context) {
        AppLog.i("Запрос на остановку прокси")
        context.startService(Intent(context, ProxyService::class.java).apply {
            action = ProxyService.ACTION_STOP
        })
    }
}
