package com.hotelcianjur.housekeeping.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Immutable
class HociColors(
    val gold: Color,
    val onGold: Color,
    val goldSoft: Color,
    val success: Color,
    val successSoft: Color,
    val warn: Color,
    val warnSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val headerA: Color,
    val headerB: Color,
)

val LocalHoci = staticCompositionLocalOf<HociColors> { error("HociColors belum disediakan") }

object Hoci {
    val colors: HociColors
        @Composable get() = LocalHoci.current
}

private val LightHoci = HociColors(
    gold = Color(0xFFF2B632), onGold = Color(0xFF3A2A05), goldSoft = Color(0xFFFFF3D6),
    success = Color(0xFF1E8E5A), successSoft = Color(0xFFDDF3E8),
    warn = Color(0xFFB5651D), warnSoft = Color(0xFFFCEBD3),
    danger = Color(0xFFC0392B), dangerSoft = Color(0xFFFBE3E0),
    headerA = Color(0xFF0A5C5C), headerB = Color(0xFF14A38B),
)

private val DarkHoci = HociColors(
    gold = Color(0xFFF2B632), onGold = Color(0xFF3A2A05), goldSoft = Color(0xFF3A3015),
    success = Color(0xFF5ED3A0), successSoft = Color(0xFF163A2E),
    warn = Color(0xFFF0A860), warnSoft = Color(0xFF3D2B14),
    danger = Color(0xFFFF8A80), dangerSoft = Color(0xFF4A201C),
    headerA = Color(0xFF06302F), headerB = Color(0xFF0E6F66),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF0E7C7B), onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F0EB), onPrimaryContainer = Color(0xFF0B5E55),
    secondary = Color(0xFF14A38B), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F0EB), onSecondaryContainer = Color(0xFF0B5E55),
    tertiary = Color(0xFFF2B632), onTertiary = Color(0xFF3A2A05),
    background = Color(0xFFEEF6F4), onBackground = Color(0xFF12332F),
    surface = Color(0xFFF6FBFA), onSurface = Color(0xFF12332F),
    surfaceVariant = Color(0xFFE3EFEC), onSurfaceVariant = Color(0xFF5E7B77),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFF1F7F6),
    surfaceContainerHighest = Color(0xFFE3EFEC),
    outline = Color(0xFF9DBAB5), outlineVariant = Color(0xFFD9E8E4),
    error = Color(0xFFC0392B), onError = Color.White,
    errorContainer = Color(0xFFFBE3E0), onErrorContainer = Color(0xFF7A1D14),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF4FD1BE), onPrimary = Color(0xFF00201C),
    primaryContainer = Color(0xFF0B4A47), onPrimaryContainer = Color(0xFFBFEFE7),
    secondary = Color(0xFF3CC9AE), onSecondary = Color(0xFF00201C),
    secondaryContainer = Color(0xFF0B4A47), onSecondaryContainer = Color(0xFFBFEFE7),
    tertiary = Color(0xFFF2B632), onTertiary = Color(0xFF3A2A05),
    background = Color(0xFF0A1A18), onBackground = Color(0xFFE3F1EE),
    surface = Color(0xFF0A1A18), onSurface = Color(0xFFE3F1EE),
    surfaceVariant = Color(0xFF1B3A37), onSurfaceVariant = Color(0xFF9BB8B3),
    surfaceContainerLowest = Color(0xFF112725), surfaceContainerLow = Color(0xFF112725),
    surfaceContainer = Color(0xFF0F2220), surfaceContainerHigh = Color(0xFF173330),
    surfaceContainerHighest = Color(0xFF1B3A37),
    outline = Color(0xFF3A5F5A), outlineVariant = Color(0xFF25423E),
    error = Color(0xFFFF8A80), onError = Color(0xFF3A0905),
    errorContainer = Color(0xFF5A1F1B), onErrorContainer = Color(0xFFFFDAD6),
)

private val base = Typography()
private val HociTypography = base.copy(
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

private val HociShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun HociTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHoci provides (if (dark) DarkHoci else LightHoci)) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = HociTypography,
            shapes = HociShapes,
            content = content,
        )
    }
}
