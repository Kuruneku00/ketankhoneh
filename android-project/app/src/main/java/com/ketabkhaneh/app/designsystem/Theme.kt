package com.ketabkhaneh.app.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.ketabkhaneh.app.database.AppThemeMode

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = emptyList()
)

val VazirmatnFontFamily = FontFamily(
    Font(googleFont = GoogleFont("Vazirmatn"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Vazirmatn"), fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Vazirmatn"), fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Vazirmatn"), fontProvider = provider, weight = FontWeight.Bold)
)

fun buildKetabkhanehTypography(scale: Float = 1.0f): Typography {
    return Typography(
        headlineMedium = TextStyle(
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (22 * scale).sp,
            lineHeight = (32 * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * scale).sp,
            lineHeight = (26 * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (13 * scale).sp,
            lineHeight = (20 * scale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = VazirmatnFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12 * scale).sp,
            lineHeight = (16 * scale).sp
        )
    )
}

@Composable
fun KetabkhanehTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val palette = if (themeMode == AppThemeMode.DARK) DarkAcademiaColors else LightParchmentColors
    val m3Scheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primaryGold,
            secondary = palette.mutedLavender,
            tertiary = palette.burgundy,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.elevatedSurface,
            onPrimary = palette.background,
            onBackground = palette.primaryText,
            onSurface = palette.primaryText,
            onSurfaceVariant = palette.secondaryText,
            outline = palette.hairlineBorder
        )
    } else {
        lightColorScheme(
            primary = palette.primaryGold,
            secondary = palette.mutedLavender,
            tertiary = palette.burgundy,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.elevatedSurface,
            onPrimary = Color(0xFFFFFFFF),
            onBackground = palette.primaryText,
            onSurface = palette.primaryText,
            onSurfaceVariant = palette.secondaryText,
            outline = palette.hairlineBorder
        )
    }

    CompositionLocalProvider(
        LocalKetabkhanehColors provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = buildKetabkhanehTypography(fontScale),
            content = content
        )
    }
}
