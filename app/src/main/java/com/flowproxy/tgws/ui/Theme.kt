package com.flowproxy.tgws.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.flowproxy.tgws.R

data class FlowPalette(
    val key: String,
    val titleRes: Int,
    val swatch: List<Color>,
    val hero: List<Color>,
    val colors: ColorScheme
)

val LocalFlowPalette = staticCompositionLocalOf { oceanLight() }

private fun oceanLight() = FlowPalette(
    key = "light",
    titleRes = R.string.theme_ocean,
    swatch = listOf(Color(0xFF0B6E99), Color(0xFF4FC3F7), Color(0xFFB8F24B)),
    hero = listOf(Color(0xFF083F5C), Color(0xFF0D7A9E), Color(0xFF158C7A)),
    colors = lightColorScheme(
        primary = Color(0xFF0B6E99),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD5EEFF),
        onPrimaryContainer = Color(0xFF071A24),
        secondary = Color(0xFF2E7D5B),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDFF5E7),
        onSecondaryContainer = Color(0xFF0C2E20),
        tertiary = Color(0xFF7B5CD6),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFEAE2FF),
        onTertiaryContainer = Color(0xFF241545),
        background = Color(0xFFF2F8FA),
        onBackground = Color(0xFF071A24),
        surface = Color.White,
        onSurface = Color(0xFF071A24),
        surfaceVariant = Color(0xFFE4EEF2),
        onSurfaceVariant = Color(0xFF4A6570),
        surfaceContainerLow = Color(0xFFF5FAFC),
        surfaceContainer = Color(0xFFEBF4F7),
        surfaceContainerHigh = Color(0xFFE2EEF2),
        outline = Color(0xFFB8CBD3),
        outlineVariant = Color(0xFFD8E5EA),
        surfaceTint = Color(0xFF0B6E99)
    )
)

private fun pureBlack() = FlowPalette(
    key = "dark",
    titleRes = R.string.theme_black,
    swatch = listOf(Color.Black, Color(0xFF141414), Color(0xFF4FC3F7)),
    hero = listOf(Color(0xFF0C2736), Color(0xFF113E52), Color(0xFF0F5A63)),
    colors = darkColorScheme(
        primary = Color(0xFF4FC3F7),
        onPrimary = Color(0xFF04121A),
        primaryContainer = Color(0xFF123445),
        onPrimaryContainer = Color(0xFFD5EEFF),
        secondary = Color(0xFFB8F24B),
        onSecondary = Color(0xFF102005),
        secondaryContainer = Color(0xFF182B14),
        onSecondaryContainer = Color(0xFFE2F9C0),
        tertiary = Color(0xFFB7A6FF),
        onTertiary = Color(0xFF1A1038),
        tertiaryContainer = Color(0xFF241C42),
        onTertiaryContainer = Color(0xFFEAE3FF),
        background = Color.Black,
        onBackground = Color(0xFFF0F6F8),
        surface = Color(0xFF0A0A0A),
        onSurface = Color(0xFFF0F6F8),
        surfaceVariant = Color(0xFF141414),
        onSurfaceVariant = Color(0xFFA3B0B6),
        surfaceContainerLow = Color(0xFF080808),
        surfaceContainer = Color(0xFF101010),
        surfaceContainerHigh = Color(0xFF171717),
        outline = Color(0xFF33393D),
        outlineVariant = Color(0xFF24292C),
        surfaceTint = Color(0xFF4FC3F7)
    )
)

private fun aurora() = FlowPalette(
    key = "aurora",
    titleRes = R.string.theme_aurora,
    swatch = listOf(Color(0xFF0E3747), Color(0xFF3EE6C4), Color(0xFFA678FF)),
    hero = listOf(Color(0xFF0B4754), Color(0xFF185F80), Color(0xFF4C2C88)),
    colors = darkColorScheme(
        primary = Color(0xFF4DF0C4),
        onPrimary = Color(0xFF03221C),
        primaryContainer = Color(0xFF12443D),
        onPrimaryContainer = Color(0xFFC6FFF0),
        secondary = Color(0xFFB388FF),
        onSecondary = Color(0xFF240F45),
        secondaryContainer = Color(0xFF352159),
        onSecondaryContainer = Color(0xFFEDE2FF),
        tertiary = Color(0xFFFF8CC4),
        onTertiary = Color(0xFF420E29),
        tertiaryContainer = Color(0xFF542340),
        onTertiaryContainer = Color(0xFFFFE1EF),
        background = Color(0xFF07101C),
        onBackground = Color(0xFFE8F7F4),
        surface = Color(0xFF0E1B2E),
        onSurface = Color(0xFFE8F7F4),
        surfaceVariant = Color(0xFF162942),
        onSurfaceVariant = Color(0xFFA6C2D6),
        surfaceContainerLow = Color(0xFF0B1626),
        surfaceContainer = Color(0xFF122139),
        surfaceContainerHigh = Color(0xFF182B47),
        outline = Color(0xFF32516B),
        outlineVariant = Color(0xFF223A52),
        surfaceTint = Color(0xFF4DF0C4)
    )
)

private fun neon() = FlowPalette(
    key = "neon",
    titleRes = R.string.theme_neon,
    swatch = listOf(Color(0xFF090D1B), Color(0xFF00E5FF), Color(0xFFFF2E93)),
    hero = listOf(Color(0xFF0A4E69), Color(0xFF29508A), Color(0xFF9A1A67)),
    colors = darkColorScheme(
        primary = Color(0xFF00E5FF),
        onPrimary = Color(0xFF002128),
        primaryContainer = Color(0xFF0B3A48),
        onPrimaryContainer = Color(0xFFC2F7FF),
        secondary = Color(0xFFFF5BA8),
        onSecondary = Color(0xFF3D0020),
        secondaryContainer = Color(0xFF4E1335),
        onSecondaryContainer = Color(0xFFFFDCEB),
        tertiary = Color(0xFFC8FF47),
        onTertiary = Color(0xFF233200),
        tertiaryContainer = Color(0xFF334616),
        onTertiaryContainer = Color(0xFFEDFFC2),
        background = Color(0xFF05060F),
        onBackground = Color(0xFFEDF7FF),
        surface = Color(0xFF0D1020),
        onSurface = Color(0xFFEDF7FF),
        surfaceVariant = Color(0xFF171B32),
        onSurfaceVariant = Color(0xFFA9B4D0),
        surfaceContainerLow = Color(0xFF0A0D1A),
        surfaceContainer = Color(0xFF11162A),
        surfaceContainerHigh = Color(0xFF181E38),
        outline = Color(0xFF353F63),
        outlineVariant = Color(0xFF252D4B),
        surfaceTint = Color(0xFF00E5FF)
    )
)

private fun sunset() = FlowPalette(
    key = "sunset",
    titleRes = R.string.theme_sunset,
    swatch = listOf(Color(0xFF2A121C), Color(0xFFFF9E5E), Color(0xFFFF5E8A)),
    hero = listOf(Color(0xFF9E3A2C), Color(0xFFC64B5A), Color(0xFF6B2668)),
    colors = darkColorScheme(
        primary = Color(0xFFFFA96B),
        onPrimary = Color(0xFF3A1505),
        primaryContainer = Color(0xFF57301D),
        onPrimaryContainer = Color(0xFFFFE4CE),
        secondary = Color(0xFFFF7EA3),
        onSecondary = Color(0xFF3F0B20),
        secondaryContainer = Color(0xFF5A1E36),
        onSecondaryContainer = Color(0xFFFFDFE9),
        tertiary = Color(0xFFD4A3FF),
        onTertiary = Color(0xFF2E104A),
        tertiaryContainer = Color(0xFF452363),
        onTertiaryContainer = Color(0xFFF1E2FF),
        background = Color(0xFF140B12),
        onBackground = Color(0xFFFFF0F2),
        surface = Color(0xFF23131D),
        onSurface = Color(0xFFFFF0F2),
        surfaceVariant = Color(0xFF341C2A),
        onSurfaceVariant = Color(0xFFD5AEBD),
        surfaceContainerLow = Color(0xFF1C0F17),
        surfaceContainer = Color(0xFF281622),
        surfaceContainerHigh = Color(0xFF331C2B),
        outline = Color(0xFF634255),
        outlineVariant = Color(0xFF48303E),
        surfaceTint = Color(0xFFFFA96B)
    )
)

private fun sakura() = FlowPalette(
    key = "sakura",
    titleRes = R.string.theme_sakura,
    swatch = listOf(Color(0xFFFFF5F8), Color(0xFFE0447B), Color(0xFFB07CC6)),
    hero = listOf(Color(0xFFC13C70), Color(0xFFE0628C), Color(0xFF8E5AB8)),
    colors = lightColorScheme(
        primary = Color(0xFFC93B73),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFD9E6),
        onPrimaryContainer = Color(0xFF530D2B),
        secondary = Color(0xFF8654AD),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF1E4FB),
        onSecondaryContainer = Color(0xFF341447),
        tertiary = Color(0xFFC77A2E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFE8D1),
        onTertiaryContainer = Color(0xFF4A2606),
        background = Color(0xFFFFF5F8),
        onBackground = Color(0xFF3A1425),
        surface = Color.White,
        onSurface = Color(0xFF3A1425),
        surfaceVariant = Color(0xFFF9E6EE),
        onSurfaceVariant = Color(0xFF7A4A5D),
        surfaceContainerLow = Color(0xFFFFFAFC),
        surfaceContainer = Color(0xFFFDEEF3),
        surfaceContainerHigh = Color(0xFFFAE4EC),
        outline = Color(0xFFE2B5C7),
        outlineVariant = Color(0xFFF1D3DE),
        surfaceTint = Color(0xFFC93B73)
    )
)

private fun mint() = FlowPalette(
    key = "mint",
    titleRes = R.string.theme_mint,
    swatch = listOf(Color(0xFFF1FBF6), Color(0xFF0B8A66), Color(0xFF2D9CDB)),
    hero = listOf(Color(0xFF0B7D60), Color(0xFF12A686), Color(0xFF178BB8)),
    colors = lightColorScheme(
        primary = Color(0xFF0B8A66),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCFF5E5),
        onPrimaryContainer = Color(0xFF04291D),
        secondary = Color(0xFF1F8AC0),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD6EEFC),
        onSecondaryContainer = Color(0xFF092C42),
        tertiary = Color(0xFFC67C26),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFEBD3),
        onTertiaryContainer = Color(0xFF422306),
        background = Color(0xFFF1FBF6),
        onBackground = Color(0xFF0A2B20),
        surface = Color.White,
        onSurface = Color(0xFF0A2B20),
        surfaceVariant = Color(0xFFE1F3EA),
        onSurfaceVariant = Color(0xFF3E6A59),
        surfaceContainerLow = Color(0xFFF7FDF9),
        surfaceContainer = Color(0xFFEAF7F0),
        surfaceContainerHigh = Color(0xFFE0F2E9),
        outline = Color(0xFFB0D6C4),
        outlineVariant = Color(0xFFCFE8DC),
        surfaceTint = Color(0xFF0B8A66)
    )
)

private fun emerald() = FlowPalette(
    key = "emerald",
    titleRes = R.string.theme_emerald,
    swatch = listOf(Color(0xFF06150E), Color(0xFF3BE58E), Color(0xFFA6F06B)),
    hero = listOf(Color(0xFF0B5A37), Color(0xFF14874F), Color(0xFF1E9B72)),
    colors = darkColorScheme(
        primary = Color(0xFF3BE58E),
        onPrimary = Color(0xFF042014),
        primaryContainer = Color(0xFF10432A),
        onPrimaryContainer = Color(0xFFC5FFDF),
        secondary = Color(0xFFA6F06B),
        onSecondary = Color(0xFF1F2D06),
        secondaryContainer = Color(0xFF2A4218),
        onSecondaryContainer = Color(0xFFE7FFCC),
        tertiary = Color(0xFF5CE0C4),
        onTertiary = Color(0xFF05241E),
        tertiaryContainer = Color(0xFF123F36),
        onTertiaryContainer = Color(0xFFD0FFF3),
        background = Color(0xFF06150E),
        onBackground = Color(0xFFE4F9EC),
        surface = Color(0xFF0C2218),
        onSurface = Color(0xFFE4F9EC),
        surfaceVariant = Color(0xFF133225),
        onSurfaceVariant = Color(0xFFA1CCB2),
        surfaceContainerLow = Color(0xFF091C13),
        surfaceContainer = Color(0xFF102A1E),
        surfaceContainerHigh = Color(0xFF163729),
        outline = Color(0xFF33624A),
        outlineVariant = Color(0xFF244A37),
        surfaceTint = Color(0xFF3BE58E)
    )
)

private fun gold() = FlowPalette(
    key = "gold",
    titleRes = R.string.theme_gold,
    swatch = listOf(Color(0xFF1A1306), Color(0xFFFFC94D), Color(0xFFF6E2A0)),
    hero = listOf(Color(0xFF7A4E0B), Color(0xFFB88118), Color(0xFF8C5C1A)),
    colors = darkColorScheme(
        primary = Color(0xFFFFC94D),
        onPrimary = Color(0xFF2A1B00),
        primaryContainer = Color(0xFF4A3408),
        onPrimaryContainer = Color(0xFFFFECC2),
        secondary = Color(0xFFF6DC9B),
        onSecondary = Color(0xFF2E2105),
        secondaryContainer = Color(0xFF4E3B13),
        onSecondaryContainer = Color(0xFFFFF0CC),
        tertiary = Color(0xFFE0B070),
        onTertiary = Color(0xFF2E1A04),
        tertiaryContainer = Color(0xFF4E3110),
        onTertiaryContainer = Color(0xFFFFE2BE),
        background = Color(0xFF120E05),
        onBackground = Color(0xFFFFF6E2),
        surface = Color(0xFF1E1709),
        onSurface = Color(0xFFFFF6E2),
        surfaceVariant = Color(0xFF2C220F),
        onSurfaceVariant = Color(0xFFD8C398),
        surfaceContainerLow = Color(0xFF171106),
        surfaceContainer = Color(0xFF241B0B),
        surfaceContainerHigh = Color(0xFF30240F),
        outline = Color(0xFF6A5529),
        outlineVariant = Color(0xFF4D3C1C),
        surfaceTint = Color(0xFFFFC94D)
    )
)

private fun rose() = FlowPalette(
    key = "rose",
    titleRes = R.string.theme_rose,
    swatch = listOf(Color(0xFF2A0A1B), Color(0xFFFF5FA2), Color(0xFFFFB3D1)),
    hero = listOf(Color(0xFF9B1F5C), Color(0xFFD63384), Color(0xFF7A1F72)),
    colors = darkColorScheme(
        primary = Color(0xFFFF6EB0),
        onPrimary = Color(0xFF3D0020),
        primaryContainer = Color(0xFF591638),
        onPrimaryContainer = Color(0xFFFFDCEB),
        secondary = Color(0xFFFFB3D1),
        onSecondary = Color(0xFF3D0D24),
        secondaryContainer = Color(0xFF5C2440),
        onSecondaryContainer = Color(0xFFFFE4F0),
        tertiary = Color(0xFFC98BFF),
        onTertiary = Color(0xFF2A0A45),
        tertiaryContainer = Color(0xFF42205F),
        onTertiaryContainer = Color(0xFFF2E2FF),
        background = Color(0xFF180710),
        onBackground = Color(0xFFFFEDF5),
        surface = Color(0xFF2B0F1E),
        onSurface = Color(0xFFFFEDF5),
        surfaceVariant = Color(0xFF3D182B),
        onSurfaceVariant = Color(0xFFE3B4CC),
        surfaceContainerLow = Color(0xFF210A16),
        surfaceContainer = Color(0xFF321324),
        surfaceContainerHigh = Color(0xFF40192E),
        outline = Color(0xFF7A3D5C),
        outlineVariant = Color(0xFF5A2A42),
        surfaceTint = Color(0xFFFF6EB0)
    )
)

private fun cosmos() = FlowPalette(
    key = "cosmos",
    titleRes = R.string.theme_cosmos,
    swatch = listOf(Color(0xFF0B0720), Color(0xFFB69CFF), Color(0xFF7AD7FF)),
    hero = listOf(Color(0xFF33237A), Color(0xFF6438B0), Color(0xFF215F9C)),
    colors = darkColorScheme(
        primary = Color(0xFFC0ABFF),
        onPrimary = Color(0xFF1A0D3D),
        primaryContainer = Color(0xFF33245E),
        onPrimaryContainer = Color(0xFFEAE2FF),
        secondary = Color(0xFF7AD7FF),
        onSecondary = Color(0xFF002736),
        secondaryContainer = Color(0xFF16475A),
        onSecondaryContainer = Color(0xFFD7F4FF),
        tertiary = Color(0xFFFF9AD5),
        onTertiary = Color(0xFF3D0B2A),
        tertiaryContainer = Color(0xFF572244),
        onTertiaryContainer = Color(0xFFFFE0F2),
        background = Color(0xFF0B0720),
        onBackground = Color(0xFFF0ECFF),
        surface = Color(0xFF161034),
        onSurface = Color(0xFFF0ECFF),
        surfaceVariant = Color(0xFF221A4A),
        onSurfaceVariant = Color(0xFFBFB5E5),
        surfaceContainerLow = Color(0xFF110C2A),
        surfaceContainer = Color(0xFF1B143E),
        surfaceContainerHigh = Color(0xFF251C50),
        outline = Color(0xFF4E4085),
        outlineVariant = Color(0xFF382D66),
        surfaceTint = Color(0xFFC0ABFF)
    )
)

private fun lava() = FlowPalette(
    key = "lava",
    titleRes = R.string.theme_lava,
    swatch = listOf(Color(0xFF1E0806), Color(0xFFFF6B3D), Color(0xFFFFD166)),
    hero = listOf(Color(0xFF8C2318), Color(0xFFC43D1E), Color(0xFF7A3410)),
    colors = darkColorScheme(
        primary = Color(0xFFFF7A4D),
        onPrimary = Color(0xFF330B04),
        primaryContainer = Color(0xFF5A1D10),
        onPrimaryContainer = Color(0xFFFFDFD2),
        secondary = Color(0xFFFFC857),
        onSecondary = Color(0xFF332000),
        secondaryContainer = Color(0xFF543B0A),
        onSecondaryContainer = Color(0xFFFFF0C2),
        tertiary = Color(0xFFE85D75),
        onTertiary = Color(0xFF3A0712),
        tertiaryContainer = Color(0xFF591925),
        onTertiaryContainer = Color(0xFFFFDCE2),
        background = Color(0xFF1E0806),
        onBackground = Color(0xFFFFF0EA),
        surface = Color(0xFF2D110C),
        onSurface = Color(0xFFFFF0EA),
        surfaceVariant = Color(0xFF401B13),
        onSurfaceVariant = Color(0xFFE3B3A5),
        surfaceContainerLow = Color(0xFF250B08),
        surfaceContainer = Color(0xFF34140E),
        surfaceContainerHigh = Color(0xFF421C14),
        outline = Color(0xFF7A4437),
        outlineVariant = Color(0xFF5B3026),
        surfaceTint = Color(0xFFFF7A4D)
    )
)

private fun pq() = FlowPalette(
    key = "pq",
    titleRes = R.string.theme_pq,
    swatch = listOf(Color.Black, Color(0xFFFF2E4C), Color(0xFF8A0E22)),
    hero = listOf(Color(0xFF230206), Color(0xFF7A0A1E), Color(0xFFB8102C)),
    colors = darkColorScheme(
        primary = Color(0xFFFF3B57),
        onPrimary = Color(0xFF2A0006),
        primaryContainer = Color(0xFF590715),
        onPrimaryContainer = Color(0xFFFFDCE2),
        secondary = Color(0xFFFF8A9A),
        onSecondary = Color(0xFF330308),
        secondaryContainer = Color(0xFF5E1420),
        onSecondaryContainer = Color(0xFFFFE1E6),
        tertiary = Color(0xFFE85A6A),
        onTertiary = Color(0xFF33040A),
        tertiaryContainer = Color(0xFF56111C),
        onTertiaryContainer = Color(0xFFFFDBE0),
        background = Color.Black,
        onBackground = Color(0xFFFFF0F2),
        surface = Color(0xFF0B0203),
        onSurface = Color(0xFFFFF0F2),
        surfaceVariant = Color(0xFF180507),
        onSurfaceVariant = Color(0xFFDDA9B1),
        surfaceContainerLow = Color(0xFF070102),
        surfaceContainer = Color(0xFF100305),
        surfaceContainerHigh = Color(0xFF170608),
        outline = Color(0xFF6E2833),
        outlineVariant = Color(0xFF4A1921),
        surfaceTint = Color(0xFFFF3B57)
    )
)

private fun sand() = FlowPalette(
    key = "sand",
    titleRes = R.string.theme_sand,
    swatch = listOf(Color(0xFFFBF6EE), Color(0xFFB8763E), Color(0xFF8A522B)),
    hero = listOf(Color(0xFF8A522B), Color(0xFFB8763E), Color(0xFFC9935B)),
    colors = lightColorScheme(
        primary = Color(0xFF9A5628),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF6DEC7),
        onPrimaryContainer = Color(0xFF3B1B07),
        secondary = Color(0xFF6F7C46),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE6ECD6),
        onSecondaryContainer = Color(0xFF222B0E),
        tertiary = Color(0xFFB8763E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFBE8D6),
        onTertiaryContainer = Color(0xFF422205),
        background = Color(0xFFFBF6EE),
        onBackground = Color(0xFF332215),
        surface = Color.White,
        onSurface = Color(0xFF332215),
        surfaceVariant = Color(0xFFF2E8D9),
        onSurfaceVariant = Color(0xFF6E5845),
        surfaceContainerLow = Color(0xFFFDF9F3),
        surfaceContainer = Color(0xFFF6EDE1),
        surfaceContainerHigh = Color(0xFFF0E3D2),
        outline = Color(0xFFD5C0A8),
        outlineVariant = Color(0xFFE8D9C8),
        surfaceTint = Color(0xFF9A5628)
    )
)

private fun volt() = FlowPalette(
    key = "volt",
    titleRes = R.string.theme_volt,
    swatch = listOf(Color(0xFF080C18), Color(0xFFF2E94B), Color(0xFF4CE0FF)),
    hero = listOf(Color(0xFF1C2A5E), Color(0xFF3E4C9E), Color(0xFFA89C16)),
    colors = darkColorScheme(
        primary = Color(0xFFF2E94B),
        onPrimary = Color(0xFF222000),
        primaryContainer = Color(0xFF484413),
        onPrimaryContainer = Color(0xFFFFFBC7),
        secondary = Color(0xFF4CE0FF),
        onSecondary = Color(0xFF00232E),
        secondaryContainer = Color(0xFF104654),
        onSecondaryContainer = Color(0xFFD2F7FF),
        tertiary = Color(0xFFB49CFF),
        onTertiary = Color(0xFF1E1045),
        tertiaryContainer = Color(0xFF362463),
        onTertiaryContainer = Color(0xFFECE4FF),
        background = Color(0xFF080C18),
        onBackground = Color(0xFFF3F6FF),
        surface = Color(0xFF11182C),
        onSurface = Color(0xFFF3F6FF),
        surfaceVariant = Color(0xFF1B2540),
        onSurfaceVariant = Color(0xFFB2C0DC),
        surfaceContainerLow = Color(0xFF0C1222),
        surfaceContainer = Color(0xFF151D34),
        surfaceContainerHigh = Color(0xFF1C2743),
        outline = Color(0xFF43527A),
        outlineVariant = Color(0xFF2F3B5B),
        surfaceTint = Color(0xFFF2E94B)
    )
)

val themeKeys = listOf(
    "light", "dark", "aurora", "neon",
    "sunset", "sakura", "mint", "emerald",
    "gold", "rose", "cosmos", "lava",
    "pq", "sand", "volt"
)

fun paletteFor(key: String, systemDark: Boolean): FlowPalette = when (key) {
    "dark" -> pureBlack()
    "light" -> oceanLight()
    "aurora" -> aurora()
    "neon" -> neon()
    "sunset" -> sunset()
    "sakura" -> sakura()
    "mint" -> mint()
    "emerald" -> emerald()
    "gold" -> gold()
    "rose" -> rose()
    "cosmos" -> cosmos()
    "lava" -> lava()
    "pq" -> pq()
    "sand" -> sand()
    "volt" -> volt()
    else -> if (systemDark) pureBlack() else oceanLight()
}

@Composable
fun FlowTheme(
    theme: String,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(theme, isSystemInDarkTheme())
    CompositionLocalProvider(LocalFlowPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.colors,
            content = content
        )
    }
}
