package ir.moodz.sarafkoochooloo.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryColor,
    onPrimary = Color(0xFF192300),
    primaryContainer = Color(0xFF344A10),
    onPrimaryContainer = Color(0xFFE0F6B5),
    secondary = Color(0xFFC2CBB1),
    onSecondary = Color(0xFF2C3324),
    secondaryContainer = Color(0xFF3E4932),
    onSecondaryContainer = Color(0xFFE0E8D4),
    tertiary = Color(0xFFACCFC3),
    tertiaryContainer = Color(0xFF294D42),
    onTertiaryContainer = Color(0xFFD0EDE3),
    background = Color(0xFF10130E),
    onBackground = Color(0xFFE4E8DE),
    surface = Color(0xFF10130E),
    onSurface = Color(0xFFE4E8DE),
    surfaceVariant = Color(0xFF42483B),
    onSurfaceVariant = Color(0xFFC3C9B9),
    surfaceContainerLowest = Color(0xFF0B0F09),
    surfaceContainerLow = Color(0xFF181D15),
    surfaceContainer = Color(0xFF1E231A),
    surfaceContainerHigh = Color(0xFF282D24),
    surfaceContainerHighest = Color(0xFF33382E),
    outline = Color(0xFF8D9583),
    outlineVariant = Color(0xFF42483B),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF51201D),
    onErrorContainer = Color(0xFFFFDAD5)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryColor,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF2BE),
    onPrimaryContainer = Color(0xFF182E00),
    secondary = Color(0xFF566347),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0EACC),
    onSecondaryContainer = Color(0xFF18230D),
    tertiary = Color(0xFF3E685A),
    tertiaryContainer = Color(0xFFC1ECDD),
    onTertiaryContainer = Color(0xFF002117),
    background = Color(0xFFF7FAF0),
    onBackground = Color(0xFF191D16),
    surface = Color(0xFFF7FAF0),
    onSurface = Color(0xFF191D16),
    surfaceVariant = Color(0xFFE1E7D7),
    onSurfaceVariant = Color(0xFF444C3C),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F5E9),
    surfaceContainer = Color(0xFFEBEFE3),
    surfaceContainerHigh = Color(0xFFE5E9DD),
    surfaceContainerHighest = Color(0xFFDFE3D7),
    outline = Color(0xFF747D69),
    outlineVariant = Color(0xFFC4CCBA),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun NerkhbazTheme(
    isDarkMode: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDarkMode) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDarkMode -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
