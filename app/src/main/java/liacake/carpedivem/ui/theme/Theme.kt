package liacake.carpedivem.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFCFB36E),
    onPrimary = Color(0xFF362900),
    primaryContainer = Color(0xFF4E3C00),
    onPrimaryContainer = Color(0xFFEDD087),
    secondary = Color(0xFF9A4522),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF7A3318),
    onSecondaryContainer = Color(0xFFFFDBCF),
    tertiary = Color(0xFF4FC3F7),
    background = Color(0xFF1A1208),
    surface = Color(0xFF1A1208),
    onBackground = Color(0xFFF0E6CC),
    onSurface = Color(0xFFF0E6CC),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6B5000),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDD087),
    onPrimaryContainer = Color(0xFF211600),
    secondary = Color(0xFF9A4522),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBCF),
    onSecondaryContainer = Color(0xFF3A0B00),
    tertiary = Color(0xFF0277BD),
    background = Color(0xFFFFF8EC),
    surface = Color(0xFFFFF8EC),
    onBackground = Color(0xFF1C1200),
    onSurface = Color(0xFF1C1200),
)

@Composable
fun YgoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
