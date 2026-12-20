package com.flowproxy.tgws.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flowproxy.tgws.BuildConfig
import com.flowproxy.tgws.ProxyController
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
            }
        }
    ) { pad ->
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
    val infinite = rememberInfiniteTransition(label = "pulse")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer
                    )
                )
            )
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            val c = center
            val base = minOf(size.width, size.height) * 0.31f
            for (i in 0..2) {
                val r = base + i * 26f + (phase * 20f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f - i * 0.07f),
                    radius = r,
                    center = c,
                    style = Stroke(2f)
                )
            }
            for (i in 0..12) {
                val angle = (i / 12f) * Math.PI.toFloat() * 2f + phase * 0.5f
                val r1 = base + 8f
                val r2 = r1 + 10f + sin(phase * 6f + i) * 6f
                drawLine(
                    color = Color.White.copy(alpha = if (running) 0.75f else 0.28f),
                    start = Offset(c.x + kotlin.math.cos(angle) * r1, c.y + kotlin.math.sin(angle) * r1),
                    end = Offset(c.x + kotlin.math.cos(angle) * r2, c.y + kotlin.math.sin(angle) * r2),
                    strokeWidth = 3f
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (running) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(if (running) R.string.running else R.string.idle),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = stringResource(if (running) R.string.tap_stop else R.string.tap_start),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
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
    val theme by store.theme.collectAsStateWithLifecycle(initialValue = "system")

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
            Segmented(themeState) { themeState = it }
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
private fun Segmented(current: String, onChange: (String) -> Unit) {
    val options = listOf("system" to R.string.theme_system, "light" to R.string.theme_light, "dark" to R.string.theme_dark)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (value, label) ->
            SegmentedButton(
                selected = current == value,
                onClick = { onChange(value) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size)
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun AboutTab(modifier: Modifier) {
    val scroll = rememberScrollState()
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
    } catch (_: Exception) {
        Toast.makeText(context, R.string.open_failed, Toast.LENGTH_SHORT).show()
    }
}
