package com.flowproxy.tgws.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flowproxy.tgws.AppLog
import com.flowproxy.tgws.BuildConfig
import com.flowproxy.tgws.ProxyController
import com.flowproxy.tgws.ReleaseUpdater
import com.flowproxy.tgws.ProxyService
import com.flowproxy.tgws.R
import com.flowproxy.tgws.SettingsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun FlowScreen(store: SettingsStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val running by ProxyService.isRunning.collectAsStateWithLifecycle()

    var tab by remember { mutableIntStateOf(0) }
    var dismissedUpdate by remember { mutableStateOf<String?>(null) }
    var updating by remember { mutableStateOf(false) }
    val availableUpdate by ReleaseUpdater.available.collectAsStateWithLifecycle()
    val port by store.port.collectAsStateWithLifecycle(initialValue = "1443")
    val bind by store.bind.collectAsStateWithLifecycle(initialValue = "127.0.0.1")
    val secret by store.secret.collectAsStateWithLifecycle(initialValue = "")
    val pool by store.pool.collectAsStateWithLifecycle(initialValue = 4)
    val cf by store.cfEnabled.collectAsStateWithLifecycle(initialValue = true)

    LaunchedEffect(secret) {
        if (secret.isBlank()) store.ensureSecret()
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Stream, null) },
                    label = { Text(stringResource(R.string.tab_flow)) }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.Tune, null) },
                    label = { Text(stringResource(R.string.tab_tune)) }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.Article, null) },
                    label = { Text(stringResource(R.string.tab_about)) }
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Icon(Icons.Default.Terminal, null) },
                    label = { Text(stringResource(R.string.tab_log)) }
                )
            }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize()) {
            val update = availableUpdate
            if (update != null && dismissedUpdate != update.version) {
                UpdateBanner(
                    release = update,
                    busy = updating,
                    onUpdate = {
                        scope.launch {
                            updating = true
                            val result = ReleaseUpdater.downloadAndInstall(context, update)
                            updating = false
                            if (result.isFailure) {
                                AppLog.e("Не удалось загрузить обновление")
                                Toast.makeText(context, R.string.update_download_error, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onDismiss = { dismissedUpdate = update.version }
                )
            }
            when (tab) {
                0 -> FlowTab(
                    modifier = Modifier.padding(pad),
                    running = running,
                    port = port,
                    bind = bind,
                    secret = secret,
                    pool = pool,
                    cf = cf,
                    onToggle = {
                        if (running) ProxyController.stop(context)
                        else scope.launch { ProxyController.start(context) }
                    }
                )
                1 -> TuneTab(modifier = Modifier.padding(pad), store = store)
                2 -> AboutTab(modifier = Modifier.padding(pad))
                3 -> LogTab(modifier = Modifier.padding(pad), running = running)
            }
        }
    }
}

@Composable
private fun UpdateBanner(
    release: ReleaseUpdater.Release,
    busy: Boolean,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            Modifier.padding(start = 14.dp, top = 10.dp, end = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.update_banner_title, release.version),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }
            TextButton(onClick = onUpdate, enabled = !busy) {
                if (busy) {
                    CircularProgressIndicator(
                        Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    Text(
                        stringResource(R.string.update_check),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = stringResource(R.string.update_banner_close),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FlowTab(
    modifier: Modifier,
    running: Boolean,
    port: String,
    bind: String,
    secret: String,
    pool: Int,
    cf: Boolean,
    onToggle: () -> Unit
) {
    val context = LocalContext.current
    val url = "https://t.me/proxy?server=$bind&port=${port.toIntOrNull() ?: 1443}&secret=dd${secret.ifBlank { "0".repeat(32) }}"
    val scroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.flow_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(R.string.flow_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HeroCard(running = running, onToggle = onToggle)

        RouteCard(running = running, port = port, pool = pool, cf = cf)

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Link, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.link_title), fontWeight = FontWeight.SemiBold)
                }
                Text(
                    url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { openTelegram(context, url) },
                        enabled = running,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Send, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.apply))
                    }
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            cb.setPrimaryClip(android.content.ClipData.newPlainText("proxy", url))
                            Toast.makeText(context, R.string.copied, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.copy))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(running: Boolean, onToggle: () -> Unit) {
    val palette = LocalFlowPalette.current
    val infinite = rememberInfiniteTransition(label = "pulse")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val glowScale = if (running) 1f + sin(phase * Math.PI.toFloat() * 2f) * 0.05f else 1f
    val actionLabel = stringResource(if (running) R.string.tap_stop else R.string.tap_start)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(264.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Brush.linearGradient(palette.hero))
            .semantics { contentDescription = actionLabel }
            .clickable(onClick = onToggle, role = Role.Button),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Color.Black.copy(alpha = 0.12f))
            val c = Offset(center.x, center.y - 26f)
            val base = minOf(size.width, size.height) * 0.24f
            for (i in 0..3) {
                val r = base + i * 28f + (phase * 24f)
                drawCircle(
                    color = Color.White.copy(alpha = (if (running) 0.26f else 0.14f) - i * 0.055f),
                    radius = r,
                    center = c,
                    style = Stroke(2f)
                )
            }
            for (i in 0..18) {
                val angle = (i / 18f) * Math.PI.toFloat() * 2f + phase * (if (running) 0.7f else 0.2f)
                val r1 = base + 10f
                val r2 = r1 + 10f + sin(phase * 6f + i) * 7f
                drawLine(
                    color = Color.White.copy(alpha = if (running) 0.72f else 0.25f),
                    start = Offset(c.x + kotlin.math.cos(angle) * r1, c.y + kotlin.math.sin(angle) * r1),
                    end = Offset(c.x + kotlin.math.cos(angle) * r2, c.y + kotlin.math.sin(angle) * r2),
                    strokeWidth = 3f
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = if (running) 0.08f else 0.04f),
                radius = base * 1.5f,
                center = c
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (running) Color(0xFF6EF7A5) else Color(0xFFC7D3DA))
                )
                Text(
                    stringResource(if (running) R.string.badge_running else R.string.badge_idle),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(glowScale)
                    .shadow(20.dp, CircleShape, clip = false, ambientColor = Color.Black.copy(alpha = 0.35f))
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.98f), Color.White.copy(alpha = 0.80f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (running) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = palette.hero.first(),
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(if (running) R.string.running else R.string.idle),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.84f)
            )
        }
    }
}

@Composable
private fun RouteCard(running: Boolean, port: String, pool: Int, cf: Boolean) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RouteNode(Icons.Default.Smartphone, stringResource(R.string.node_client), active = running)
            RouteLine(active = running)
            RouteNode(Icons.Default.Hub, stringResource(R.string.node_proxy), active = running)
            RouteLine(active = running)
            RouteNode(Icons.Default.Cloud, stringResource(if (cf) R.string.node_cloud else R.string.node_dc), active = running)
        }
    }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Chip(stringResource(R.string.chip_port, port))
        Chip(stringResource(R.string.chip_pool, pool))
        Chip(stringResource(if (cf) R.string.chip_cf else R.string.chip_direct))
    }
}

@Composable
private fun RouteNode(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun RowScope.RouteLine(active: Boolean) {
    Box(
        Modifier
            .height(2.dp)
            .weight(1f)
            .padding(horizontal = 6.dp)
            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
    )
}

@Composable
private fun Chip(text: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.height(32.dp)
    ) {
        Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TuneTab(modifier: Modifier, store: SettingsStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val port by store.port.collectAsStateWithLifecycle(initialValue = "1443")
    val bind by store.bind.collectAsStateWithLifecycle(initialValue = "127.0.0.1")
    val pool by store.pool.collectAsStateWithLifecycle(initialValue = 4)
    val cf by store.cfEnabled.collectAsStateWithLifecycle(initialValue = true)
    val domain by store.cfDomain.collectAsStateWithLifecycle(initialValue = "")
    val auto by store.dcAuto.collectAsStateWithLifecycle(initialValue = true)
    val dc2 by store.dc2.collectAsStateWithLifecycle(initialValue = "")
    val dc4 by store.dc4.collectAsStateWithLifecycle(initialValue = "")
    val autoBoot by store.autostart.collectAsStateWithLifecycle(initialValue = false)
    val theme by store.theme.collectAsStateWithLifecycle(initialValue = "dark")

    var portText by remember(port) { mutableStateOf(port) }
    var bindText by remember(bind) { mutableStateOf(bind) }
    var poolValue by remember(pool) { mutableFloatStateOf(pool.toFloat()) }
    var cfState by remember(cf) { mutableStateOf(cf) }
    var domainText by remember(domain) { mutableStateOf(domain) }
    var dcAutoState by remember(auto) { mutableStateOf(auto) }
    var dc2Text by remember(dc2) { mutableStateOf(dc2) }
    var dc4Text by remember(dc4) { mutableStateOf(dc4) }
    var bootState by remember(autoBoot) { mutableStateOf(autoBoot) }
    var themeState by remember(theme) { mutableStateOf(theme) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(stringResource(R.string.tune_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        SettingsGroup(stringResource(R.string.group_connection)) {
            OutlinedTextField(
                value = portText,
                onValueChange = { portText = it.filter { c -> c.isDigit() }.take(5) },
                label = { Text(stringResource(R.string.field_port)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bindText,
                onValueChange = { bindText = it },
                label = { Text(stringResource(R.string.field_bind)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SettingsGroup(stringResource(R.string.group_route)) {
            SwitchRow(stringResource(R.string.switch_cf), cfState) { cfState = it }
            if (cfState) {
                OutlinedTextField(
                    value = domainText,
                    onValueChange = { domainText = it },
                    label = { Text(stringResource(R.string.field_domain)) },
                    supportingText = { Text(stringResource(R.string.field_domain_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            SwitchRow(stringResource(R.string.switch_dc_auto), dcAutoState) { dcAutoState = it }
            if (!dcAutoState) {
                OutlinedTextField(value = dc2Text, onValueChange = { dc2Text = it }, label = { Text("DC2") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dc4Text, onValueChange = { dc4Text = it }, label = { Text("DC4") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            Text(stringResource(R.string.pool_label, poolValue.toInt()), style = MaterialTheme.typography.bodyMedium)
            Slider(value = poolValue, onValueChange = { poolValue = it }, valueRange = 0f..12f, steps = 11)
        }

        SettingsGroup(stringResource(R.string.group_system)) {
            SwitchRow(stringResource(R.string.switch_boot), bootState) { bootState = it }
            Text(
                stringResource(R.string.theme_section),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            ThemeGrid(themeState) { key ->
                themeState = key
                scope.launch { store.saveTheme(key) }
            }
        }

        Button(
            onClick = {
                scope.launch {
                    store.saveAll(
                        port = portText,
                        bind = bindText,
                        pool = poolValue.toInt(),
                        cfEnabled = cfState,
                        cfDomain = domainText,
                        autostart = bootState,
                        dcAuto = dcAutoState,
                        dc2 = dc2Text,
                        dc4 = dc4Text,
                        theme = themeState
                    )
                    AppLog.i("Настройки сохранены: $bindText:$portText · CF=${if (cfState) "вкл" else "выкл"} · тема=$themeState")
                    Toast.makeText(context, R.string.saved, Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(stringResource(R.string.save))
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ThemeGrid(current: String, onChange: (String) -> Unit) {
    val systemDark = isSystemInDarkTheme()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        themeKeys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    ThemeTile(
                        palette = paletteFor(key, systemDark),
                        selected = current == key,
                        modifier = Modifier.weight(1f),
                        onClick = { onChange(key) }
                    )
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ThemeTile(
    palette: FlowPalette,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick, role = Role.Button)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(palette.swatch))
        ) {
            Row(
                Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                palette.swatch.drop(1).take(2).forEach { c ->
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(palette.titleRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (selected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutTab(modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    val autoUpdate by ReleaseUpdater.available.collectAsStateWithLifecycle()
    var latest by remember { mutableStateOf<ReleaseUpdater.Release?>(ReleaseUpdater.cachedLatest) }
    var available by remember { mutableStateOf<ReleaseUpdater.Release?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        runCatching { ReleaseUpdater.fetchLatest() }
            .onSuccess { latest = it }
    }

    LaunchedEffect(autoUpdate) {
        val release = autoUpdate ?: return@LaunchedEffect
        available = release
        status = context.getString(R.string.update_available, release.version)
    }

    val openUrl: (String) -> Unit = { url ->
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            Toast.makeText(context, url, Toast.LENGTH_SHORT).show()
        }
    }

    val checkUpdate: () -> Unit = {
        scope.launch {
            if (checking || downloading) return@launch
            checking = true
            status = null
            try {
                val release = ReleaseUpdater.fetchLatest()
                latest = release
                if (ReleaseUpdater.isNewer(release.version, BuildConfig.VERSION_NAME)) {
                    available = release
                    status = context.getString(R.string.update_available, release.version)
                } else {
                    available = null
                    status = context.getString(R.string.update_current)
                }
            } catch (_: Exception) {
                status = context.getString(R.string.update_error)
            } finally {
                checking = false
            }
        }
    }

    val downloadUpdate: (ReleaseUpdater.Release) -> Unit = { release ->
        scope.launch {
            if (downloading) return@launch
            downloading = true
            status = context.getString(R.string.update_downloading)
            try {
                val file = ReleaseUpdater.downloadApk(
                    context,
                    release.apkUrl,
                    "PQFlowProxy-${release.version}.apk"
                )
                try {
                    ReleaseUpdater.installApk(context, file)
                } catch (_: Exception) {
                    Toast.makeText(context, R.string.update_install_error, Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                status = context.getString(R.string.update_download_error)
            } finally {
                downloading = false
            }
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(stringResource(R.string.about_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        InfoCard(stringResource(R.string.about_text))
        InfoCard(stringResource(R.string.about_route))

        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_emblem),
                    contentDescription = null,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.about_links),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LinkRow(
                    icon = Icons.Default.Code,
                    label = stringResource(R.string.about_repo),
                    subtitle = ReleaseUpdater.REPO_URL,
                    onClick = { openUrl(ReleaseUpdater.REPO_URL) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LinkRow(
                    icon = Icons.Default.Download,
                    label = stringResource(R.string.about_apk),
                    subtitle = latest?.apkUrl ?: ReleaseUpdater.RELEASES_URL,
                    onClick = { openUrl(latest?.apkUrl ?: ReleaseUpdater.RELEASES_URL) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LinkRow(
                    icon = Icons.Default.OpenInNew,
                    label = stringResource(R.string.about_releases),
                    subtitle = ReleaseUpdater.RELEASES_URL,
                    onClick = { openUrl(ReleaseUpdater.RELEASES_URL) }
                )
            }
        }

        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.update_check), fontWeight = FontWeight.SemiBold)
                        status?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Button(
                    onClick = checkUpdate,
                    enabled = !checking && !downloading,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (checking) {
                        CircularProgressIndicator(
                            Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(if (checking) R.string.update_checking else R.string.update_check))
                }
                available?.let { release ->
                    if (ReleaseUpdater.isNewer(release.version, BuildConfig.VERSION_NAME)) {
                        Button(
                            onClick = { downloadUpdate(release) },
                            enabled = !downloading,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            if (downloading) {
                                CircularProgressIndicator(
                                    Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Default.Download, null, Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(if (downloading) R.string.update_downloading else R.string.update_download))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick, role = Role.Button)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InfoCard(text: String) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp)) {
            Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LogTab(modifier: Modifier, running: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var entries by remember { mutableStateOf(AppLog.getEntries()) }
    var filter by remember { mutableIntStateOf(0) }
    var refreshing by remember { mutableStateOf(false) }

    fun refresh() {
        scope.launch {
            refreshing = true
            AppLog.pullNativeLogs()
            entries = AppLog.getEntries()
            refreshing = false
        }
    }

    LaunchedEffect(Unit) { refresh() }
    LaunchedEffect(running) { refresh() }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3500)
            AppLog.pullNativeLogs()
            entries = AppLog.getEntries()
        }
    }

    val visible = remember(entries, filter) {
        when (filter) {
            1 -> entries.filter { it.level in setOf("I", "W", "E", "A") }
            2 -> entries.filter { it.level in setOf("W", "E", "A") }
            else -> entries
        }
    }

    LaunchedEffect(visible.size) {
        if (visible.isNotEmpty()) listState.animateScrollToItem(visible.lastIndex)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.log_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Box(
                Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (running) Color(0xFF5BE38E) else Color(0xFF8A969C))
            )
        }
        Text(
            stringResource(R.string.log_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filter == 0,
                onClick = { filter = 0 },
                label = { Text(stringResource(R.string.log_filter_all)) }
            )
            FilterChip(
                selected = filter == 1,
                onClick = { filter = 1 },
                label = { Text(stringResource(R.string.log_filter_info)) }
            )
            FilterChip(
                selected = filter == 2,
                onClick = { filter = 2 },
                label = { Text(stringResource(R.string.log_filter_errors)) }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { refresh() },
                enabled = !refreshing,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(Icons.Default.Refresh, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.log_refresh), maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    val text = entries.joinToString("\n") { "${it.time} ${it.level}/${it.tag}: ${it.message}" }
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cb.setPrimaryClip(android.content.ClipData.newPlainText("pqflowproxy_logs", text))
                    Toast.makeText(context, R.string.log_copied, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(Icons.Default.ContentCopy, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.log_copy), maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    AppLog.clear()
                    entries = emptyList()
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.log_clear), maxLines = 1)
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            if (visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Default.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            stringResource(R.string.log_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(visible, key = { "${it.time}|${it.tag}|${it.message}" }) { entry ->
                        val levelColor = when (entry.level) {
                            "E", "A" -> Color(0xFFFF5E6E)
                            "W" -> Color(0xFFFFC24D)
                            "I" -> Color(0xFF5BE38E)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                entry.time,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                entry.level,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = levelColor
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    entry.tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    entry.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

private val tgPackages = listOf(
    "org.telegram.messenger", "com.radolyn.ayugram", "com.exteragram.messenger",
    "org.telegram.plus", "ir.ilmili.telegraph", "org.telegram.BifToGram",
    "tw.nekomimi.nekogram", "xyz.nextalone.nagram", "uz.unnarsx.cherrygram",
    "org.telegram.mdgram", "org.forkclient.messenger.beta", "app.nicegram",
    "top.qwq2333.nullgram", "com.iMe.android", "ru.dahl.messenger",
    "com.scriptsaz.litegram", "org.thunderdog.challegram"
)

private fun openTelegram(context: Context, httpsUrl: String) {
    val tgUrl = httpsUrl.replaceFirst("https://t.me/proxy", "tg://proxy")
    val pm = context.packageManager

    val tgHandlers = linkedSetOf<String>()
    val httpsHandlers = linkedSetOf<String>()

    // Android 11+ restricts package visibility; the manifest <queries> above
    // makes these handlers visible to queryIntentActivities().
    for (info in pm.queryIntentActivities(Intent(Intent.ACTION_VIEW, Uri.parse(tgUrl)), 0)) {
        val pkg = info.activityInfo.packageName
        if (pkg != context.packageName) tgHandlers.add(pkg)
    }
    for (info in pm.queryIntentActivities(Intent(Intent.ACTION_VIEW, Uri.parse(httpsUrl)), 0)) {
        val pkg = info.activityInfo.packageName
        if (pkg != context.packageName) httpsHandlers.add(pkg)
    }

    val packages = linkedSetOf<String>().apply {
        addAll(tgHandlers)
        addAll(httpsHandlers)
        for (pkg in tgPackages) {
            try {
                pm.getPackageInfo(pkg, 0)
                add(pkg)
            } catch (_: PackageManager.NameNotFoundException) {
            }
        }
    }

    if (packages.isEmpty()) {
        // Last resort: let the system show whatever can open the link.
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(httpsUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            Toast.makeText(context, R.string.no_client, Toast.LENGTH_SHORT).show()
        }
        return
    }

    val intents = packages.map { pkg ->
        val targetUrl = if (pkg in tgHandlers && pkg !in httpsHandlers) tgUrl else httpsUrl
        Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
            .setPackage(pkg)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        if (intents.size == 1) {
            context.startActivity(intents[0])
        } else {
            context.startActivity(
                Intent.createChooser(intents[0], context.getString(R.string.choose_client)).apply {
                    putExtra(Intent.EXTRA_INITIAL_INTENTS, intents.drop(1).toTypedArray())
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
        AppLog.i("Ссылка подключения передана Telegram-клиенту (${intents.size})")
    } catch (_: Exception) {
        AppLog.e("Не удалось открыть Telegram-клиент")
        Toast.makeText(context, R.string.open_failed, Toast.LENGTH_SHORT).show()
    }
}
