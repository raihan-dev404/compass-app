package com.raihan.compass

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat

private val CuteShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun CompassTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val scheme = if (settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        seedScheme(settings.seedColor, dark)
    }

    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }

    MaterialTheme(colorScheme = scheme, shapes = CuteShapes, content = content)
}

private fun hsl(h: Float, s: Float, l: Float): Color =
    Color(ColorUtils.HSLToColor(floatArrayOf(((h % 360f) + 360f) % 360f, s, l)))

/** Builds a Material-3-style color scheme from one seed color (used when wallpaper colors are off). */
private fun seedScheme(seed: Color, dark: Boolean): ColorScheme {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    val h = hsl[0]
    val t = h + 60f

    return if (!dark) {
        lightColorScheme(
            primary = hsl(h, .60f, .38f),
            onPrimary = Color.White,
            primaryContainer = hsl(h, .85f, .90f),
            onPrimaryContainer = hsl(h, .70f, .14f),
            secondary = hsl(h, .28f, .40f),
            onSecondary = Color.White,
            secondaryContainer = hsl(h, .40f, .90f),
            onSecondaryContainer = hsl(h, .40f, .14f),
            tertiary = hsl(t, .40f, .40f),
            onTertiary = Color.White,
            tertiaryContainer = hsl(t, .60f, .90f),
            onTertiaryContainer = hsl(t, .60f, .14f),
            background = hsl(h, .30f, .98f),
            onBackground = hsl(h, .15f, .10f),
            surface = hsl(h, .30f, .98f),
            onSurface = hsl(h, .15f, .10f),
            surfaceVariant = hsl(h, .25f, .90f),
            onSurfaceVariant = hsl(h, .15f, .30f),
            outline = hsl(h, .10f, .46f),
            outlineVariant = hsl(h, .18f, .80f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = hsl(h, .30f, .96f),
            surfaceContainer = hsl(h, .30f, .94f),
            surfaceContainerHigh = hsl(h, .30f, .92f),
            surfaceContainerHighest = hsl(h, .30f, .90f),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
        )
    } else {
        darkColorScheme(
            primary = hsl(h, .75f, .80f),
            onPrimary = hsl(h, .70f, .16f),
            primaryContainer = hsl(h, .55f, .28f),
            onPrimaryContainer = hsl(h, .85f, .90f),
            secondary = hsl(h, .35f, .78f),
            onSecondary = hsl(h, .35f, .18f),
            secondaryContainer = hsl(h, .25f, .28f),
            onSecondaryContainer = hsl(h, .40f, .90f),
            tertiary = hsl(t, .50f, .78f),
            onTertiary = hsl(t, .50f, .18f),
            tertiaryContainer = hsl(t, .35f, .28f),
            onTertiaryContainer = hsl(t, .60f, .90f),
            background = hsl(h, .15f, .09f),
            onBackground = hsl(h, .10f, .90f),
            surface = hsl(h, .15f, .09f),
            onSurface = hsl(h, .10f, .90f),
            surfaceVariant = hsl(h, .12f, .26f),
            onSurfaceVariant = hsl(h, .15f, .78f),
            outline = hsl(h, .08f, .60f),
            outlineVariant = hsl(h, .10f, .30f),
            surfaceContainerLowest = hsl(h, .15f, .06f),
            surfaceContainerLow = hsl(h, .15f, .11f),
            surfaceContainer = hsl(h, .15f, .13f),
            surfaceContainerHigh = hsl(h, .15f, .17f),
            surfaceContainerHighest = hsl(h, .15f, .21f),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
        )
    }
}
