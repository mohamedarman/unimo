package unimo.ui.theme

import androidx.compose.material3.MaterialTheme3
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContextComposition
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import unimo.ui.theme.padding

// Light color scheme - following the design guidelines
val LightColorScheme = lightColorScheme(
    primary = unimo.ui.theme.colors.DriveBlue,
    onPrimary = Color.White,
    secondary = unimo.ui.theme.colors.SeaGreen,
    onSecondary = Color.White,
    background = unimo.ui.theme.colors.BackgroundLight,
    onBackground = ColorBlack,
    surface = unimo.ui.theme.colors.BackgroundLight,
    onSurface = ColorBlack,
    error = unimo.ui.theme.colors.ErrorRed,
    onError = Color.White,
    surfaceVariant = unimo.ui.theme.colors.SurfaceVariant,
    onSurfaceVariant = ColorBlack
)

// Dark color scheme
val DarkColorScheme = darkColorScheme(
    primary = unimo.ui.theme.colors.DriveBlue,
    onPrimary = Color.White,
    secondary = unimo.ui.theme.colors.SeaGreen,
    onSecondary = Color.White,
    background = unimo.ui.theme.colors.BackgroundDark,
    onBackground = ColorWhite,
    surface = unimo.ui.theme.colors.BackgroundDark,
    onSurface = ColorWhite,
    error = unimo.ui.theme.colors.ErrorRed,
    onError = Color.White,
    surfaceVariant = unimo.ui.theme.colors.SurfaceVariant,
    onSurfaceVariant = ColorWhite
)

// Color palette following the design language
private object colors {
    val DriveBlue = androidx.compose.ui.graphics.Color(0xFF1B5E20)
    val SeaGreen = androidx.compose.ui.graphics.Color(0xFF2E7D32)
    val BackgroundLight = androidx.compose.ui.graphics.Color(0xFFFFFBFF)
    val BackgroundDark = androidx.compose.ui.graphics.Color(0xFF121212)
    val SurfaceVariant = androidx.compose.ui.graphics.Color(0xFFE8EAF6)
    val ErrorRed = androidx.compose.ui.graphics.Color(0xFFC62828)
    val TextPrimary = androidx.compose.ui.graphics.Color(0xFF212121)
    val TextSecondary = androidx.compose.ui.graphics.Color(0xFF757575)
    val OnWhite = Color.White
    val OnDriveBlue = Color.White
}

// Shape for UI elements (rounded corners)
val ShapeRounded = androidx.compose.ui.graphics.RoundedShape(12f)

// Text typography
private object typography {
    val displayLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 32f,
        fontWeight = androidx.compose.ui.text.FontWeight.Normal,
        color = colors.TextPrimary
    )
    val displayMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 24f,
        fontWeight = androidx.compose.ui.text.FontWeight.Normal,
        color = colors.TextPrimary
    )
    val bodyLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 16f,
        fontWeight = androidx.compose.ui.text.FontWeight.Normal,
        color = colors.TextPrimary
    )
    val bodySmall = androidx.compose.ui.text.TextStyle(
        fontSize = 14f,
        fontWeight = androidx.compose.ui.text.FontWeight.Normal,
        color = colors.TextSecondary
    )
}

// Default composable theme
@Composable
fun UnimoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme3(
        colorScheme = colorScheme,
        typography = typography,
        shapes = { ShapeRounded },
        content = content
    )
}

// Apply semantics flags for accessibility
@Composable
fun applySemantics(
    content: @Composable () -> Unit
) {
    // Default semantics configuration for the app
    // Ensures interactive elements have proper descriptions
    clearAndSetSemantics {
        content()
    }
}