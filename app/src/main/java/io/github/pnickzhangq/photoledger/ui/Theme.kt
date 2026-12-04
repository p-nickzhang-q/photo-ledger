package io.github.pnickzhangq.photoledger.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightScheme = lightColorScheme(
    primary = Color(0xFF254F3D), onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EEE4), onPrimaryContainer = Color(0xFF193C2C),
    secondary = Color(0xFF606B63), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EEE4), onSecondaryContainer = Color(0xFF254F3D),
    tertiary = Color(0xFF889C64), onTertiary = Color(0xFF202D26),
    error = Color(0xFF9D4236), onError = Color.White,
    errorContainer = Color(0xFFF4E5E0), onErrorContainer = Color(0xFF753226),
    background = Color(0xFFF7F8F2), onBackground = Color(0xFF202D26),
    surface = Color(0xFFF7F8F2), onSurface = Color(0xFF202D26),
    surfaceVariant = Color(0xFFE8EEE4), onSurfaceVariant = Color(0xFF606B63),
    surfaceDim = Color(0xFFE8EEE4), surfaceBright = Color.White,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF0F3EB), surfaceContainerHigh = Color(0xFFE8EEE4),
    surfaceContainerHighest = Color(0xFFDCE2D7),
    outline = Color(0xFF889487), outlineVariant = Color(0xFFDCE2D7),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFC4D7B2), onPrimary = Color(0xFF202D26),
    primaryContainer = Color(0xFF254F3D), onPrimaryContainer = Color(0xFFF7F8F2),
    secondary = Color(0xFFB4BDB5), onSecondary = Color(0xFF202D26),
    secondaryContainer = Color(0xFF254F3D), onSecondaryContainer = Color(0xFFC4D7B2),
    tertiary = Color(0xFFD9C6A0), onTertiary = Color(0xFF202D26),
    error = Color(0xFFE58A70), onError = Color(0xFF3F140A),
    errorContainer = Color(0xFF5C2415), onErrorContainer = Color(0xFFF6DAD0),
    background = Color(0xFF202D26), onBackground = Color(0xFFF7F8F2),
    surface = Color(0xFF202D26), onSurface = Color(0xFFF7F8F2),
    surfaceVariant = Color(0xFF254F3D), onSurfaceVariant = Color(0xFFB4BDB5),
    surfaceDim = Color(0xFF19271F), surfaceBright = Color(0xFF344A3B),
    surfaceContainerLowest = Color(0xFF193C2C), surfaceContainerLow = Color(0xFF193C2C),
    surfaceContainer = Color(0xFF24382C), surfaceContainerHigh = Color(0xFF2C4334),
    surfaceContainerHighest = Color(0xFF344A3B),
    outline = Color(0xFF98A88F), outlineVariant = Color(0xFF485C4C),
)

private fun ledgerText(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    fontFeatureSettings = "tnum",
)

private val LedgerTypography = Typography(
    displaySmall = ledgerText(44, 52, FontWeight.Medium),
    headlineLarge = ledgerText(32, 40, FontWeight.Medium),
    headlineMedium = ledgerText(28, 36, FontWeight.Medium),
    headlineSmall = ledgerText(24, 32, FontWeight.Medium),
    titleLarge = ledgerText(22, 30, FontWeight.SemiBold),
    titleMedium = ledgerText(17, 24, FontWeight.SemiBold),
    titleSmall = ledgerText(15, 22, FontWeight.Medium),
    bodyLarge = ledgerText(15, 24),
    bodyMedium = ledgerText(14, 22),
    bodySmall = ledgerText(12, 20),
    labelLarge = ledgerText(14, 20, FontWeight.Medium),
    labelMedium = ledgerText(12, 18, FontWeight.Medium),
    labelSmall = ledgerText(12, 18),
)

@Composable
fun LedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = LedgerTypography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(24.dp),
        ),
        content = content,
    )
}
