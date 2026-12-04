package com.novacall.app.core.designsystem

import android.content.res.ColorStateList
import androidx.compose.foundation.isFocused
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.ripple.RippleTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BitmapShader
import androidx.compose.ui.graphics.CompositeTextureMode
import androidx.compose.ui.graphics.FillColor
import androidx.compose.ui.graphics.LinearGradient
import androidx.compose.ui.graphics.RadialGradient
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.deflate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.painter.RectanglePainter
import androidx.compose.ui.graphics.painter.ShaderPainter
import androidx.compose.ui.graphics.solidColor
import androidx.compose.ui.graphics.vector.AnimatedVectorDrawable
import androidx.compose.ui.graphics.vector.vectorResource
import androidx.compose.ui.modifier.background
import androidx.compose.ui.modifier.clickable
import androidx.compose.ui.modifier.focusColor
import androidx.compose.ui.modifier.focusRect
import androidx.compose.ui.modifier.layoutSize
import androidx.compose.ui.modifier.padding
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.ProviderStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.semanticsPropertyKey
import androidx.compose.ui.semantics.visibleToUser
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.int.dp
import androidx.compose.ui.unit.environmentSize
import androidx.compose.ui.unit.environmentSize
import androidx.compose.ui.unit.environmentSize
import androidx.compose.ui.unit.enumerateDensity
import androidx.compose.ui.unit.enumerateDensity
import androidx.compose.ui.unit.enumerateDensity
import androidx.compose.ui.util.UpdatedCanvasState
import androidx.compose.util.performTraversals
import com.novacall.app.R

/**
 * Color scheme for Nova Call - Material 3 with AMOLED dark mode support
 * Inspired by Google Phone dark theme
 */
object NovaCallColorScheme {

    // Light color scheme - clean and readable
    const val LightPrimary = "#1976D2"
    const val LightSecondary = "#9C27B0"
    const val LightBackground = "#FFFFFF"
    const val LightSurface = "#F5F5F5"
    const val LightError = "#B00020"
    const val LightOnPrimary = "#FFFFFF"
    const val LightOnSecondary = "#FFFFFF"
    const val LightOnBackground = "#000000"
    const val LightOnSurface = "#212121"
    const val LightOnError = "#FFFFFF"

    // Dark color scheme - AMOLED optimized
    const val DarkPrimary = "#BB86FC"
    const val DarkSecondary = "#03DAC6"
    const val DarkBackground = "#121212"  // AMOLED true black
    const val DarkSurface = "#1E1E1E"
    const val DarkError = "#CF6679"
    const val DarkOnPrimary = "#000000"
    const val DarkOnSecondary = "#000000"
    const val DarkOnBackground = "#FFFFFF"
    const val DarkOnSurface = "#E0E0E0"
    const val DarkOnError = "#000000"

    // Contact avatar colors (dynamic based on contact initials)
    private val avatarLightColors = arrayOf(
        "#FF6B6B", "#4ECDC4", "#44AA99", "#F9C74F", "#6C5CE7", "#00D1B2"
    )
    private val avatarDarkColors = arrayOf(
        "#FF6B6B", "#4ECDC4", "#44AA99", "#F9C74F", "#6C5CE7", "#00D1B2"
    )

    fun getAvatarColor(index: Int, isDark: Boolean): String {
        val colors = if (isDark) avatarDarkColors else avatarLightColors
        return colors[index % colors.size]
    }
}

/**
 * Nova Call Typography - following Material 3 specifications
 */
object NovaCallTypography {

    val displayLarge = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.SerifDisplay,
        fontWeight = FontWeight.values().last(),
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = 0.03f
    )

    val displayMedium = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.SerifDisplay,
        fontWeight = FontWeight.EXTRA_BOLD,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.03f
    )

    val displaySmall = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.SerifDisplay,
        fontWeight = FontWeight.EXTRA_BOLD,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.02f
    )

    val headlineLarge = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.BOLD,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.01f
    )

    val headlineMedium = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.BOLD,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.01f
    )

    val headlineSmall = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.BOLD,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.01f
    )

    val titleLarge = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.01f
    )

    val titleMedium = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.00f
    )

    val titleSmall = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.00f
    )

    val labelLarge = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.01f
    )

    val labelMedium = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.01f
    )

    val labelSmall = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Regular,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.02f
    )

    val bodyLarge = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Regular,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.00f
    )

    val bodyMedium = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Regular,
        fontSize = 14.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.00f
    )

    val bodySmall = androidx.compose.ui.text.style.TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Regular,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.00f
    )
}

/**
 * Nova Call Material Theme - Dark and Light with dynamic color support
 */
@Composable
fun Theme(
    darkTheme: Boolean = isSystemInDarkMode(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        // AMOLED dark color scheme
        ColorScheme.light(
            brightness = androidx.compose.ui.platform.Brightness.Dark,
            primary = Color(MaterialTheme.colorScheme.primary),
            secondary = Color(NovaCallColorScheme.DarkSecondary),
            surface = Color(NovaCallColorScheme.DarkSurface),
            error = Color(NovaCallColorScheme.DarkError),
            onPrimary = Color(NovaCallColorScheme.DarkOnPrimary),
            onSecondary = Color(NovaCallColorScheme.DarkOnSecondary),
            onSurface = Color(NovaCallColorScheme.DarkOnSurface),
            onBackground = Color(NovaCallColorScheme.DarkOnBackground)
        ).copy(
            primary = Color(NovaCallColorScheme.DarkPrimary),
            secondary = Color(NovaCallColorScheme.DarkSecondary)
        )
    } else {
        // Light color scheme
        ColorScheme.light(
            brightness = androidx.compose.ui.platform.Brightness.Light,
            primary = Color(MaterialTheme.colorScheme.primary),
            secondary = Color(MaterialTheme.colorScheme.secondary),
            surface = Color(MaterialTheme.colorScheme.surface),
            error = Color(MaterialTheme.colorScheme.error),
            onPrimary = Color(MaterialTheme.colorScheme.onPrimary),
            onSecondary = Color(MaterialTheme.colorScheme.onSecondary),
            onSurface = Color(MaterialTheme.colorScheme.onSurface),
            onBackground = Color(MaterialTheme.colorScheme.onBackground)
        )
    }

    val typography = NuclearTypography

    // Ripple configuration for dark theme
    val rippleTheme = if (darkTheme) {
        RippleTheme.defaultDark
    } else {
        RippleTheme.defaultLight
    }

    MaterialTheme.colorScheme = colorScheme
    MaterialTheme.typography = typography
    RippleTheme RippleTheme.set(rippleTheme) {
        // Apply the ripple theme
    }
}

/**
 * App bar configuration for Nova Call
 */
@Composable
fun NovaCallAppBar(
    title: String = "",
    actions: @Composable (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    scrollBehavior: ScrollBehavior = ScrollBehavior.AnimateToStart,
    elevationDp: Dp = 4.dp
) {
    MaterialTheme.appBarListTitle(
        title = title,
        titleDefaults = AppBarDefaults.Large
    )
}

/**
 * Contact avatar composable with rounded corners and initials-based coloring
 */
@Composable
fun ContactAvatar(
    contactName: String,
    contentDescription: String = "Contact avatar",
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showInitials: Boolean = true
) {
    var avatarIndex by remember { mutableStateOf(0) }

    // Calculate avatar index from contact name
    val index = remember(contactName) {
        contactName.hashCode() % 6
    }

    var showInitials by remember { mutableStateOf(true) }

    // Get color based on index and theme
    val isDark = isSystemInDarkMode()
    val colorHex = NovaCallColorScheme.getAvatarColor(index, isDark)
    val color = Color.parseColor(colorHex)

    // Extract initials
    val initials = remember {
        contactName.split(" ").take(2).joinToString(" ").uppercase()
    }

    Box(
        modifier = modifier
            .size(size)
            .background(color, CircleShape)
            .focusable(),
        contentDescription = contentDescription
    ) {
        if (showInitials) {
            Text(
                text = if (contactName.contains(" ")) initials.take(2) else initials,
                style = NovaCallTypography.bodyLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        } else {
            // Could show icon placeholder
        }
    }
}

/**
 * Rounded button style for Nova Call
 */
@Composable
fun NovaCallButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
    enabled: Boolean = true,
    shape: BorderStroke? = null,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Button(
        onClick = if (enabled) onClick else {},
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (enabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonElevation.default,
        contentDescription = contentDescription
    ) {
        content()
    }
}

/**
 * Divider style for Nova Call
 */
@Composable
fun NovaCallDivider(modifier: Modifier = Modifier) {
    Divider(
        modifier = modifier
            .height(1.dp)
            . thickness(1.dp)
            .color(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    )
}

/**
 * Call state indicator - shows call state with color and icon
 */
@Composable
fun CallStateIndicator(
    callState: String,
    modifier: Modifier = Modifier
) {
    val (stateText, stateColor, stateIcon) when (callState) {
        "RINGING" -> (
            "Incoming call",
            Color.Red,
            "📞"
        )
        "ACTIVE" -> (
            "On call",
            Color.Green,
            "📱"
        )
        "ON_HOLD" -> (
            "On hold",
            Color.Blue,
            "⏸️"
        )
        "ENDED" -> (
            "Ended",
            Color.Gray,
            "✅"
        )
        "DISCONNECTED" -> (
            "Disconnected",
            Color.Gray,
            "❌"
        )
        else -> (
            callState,
            MaterialTheme.colorScheme.onSurface,
            "ℹ️"
        )
    }

    Row(
        modifier = modifier
            .padding(8.dp)
            .background(stateColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
    ) {
        Text(
            text = stateIcon,
            style = NovaCallTypography.labelMedium,
            color = stateColor
        )
        Text(
            text = stateText,
            style = NovaCallTypography.bodySmall,
            color = stateColor
        )
    }
}

/**
 * Safe area padding for notches and system bars
 */
@Composable
fun SafeArea(modifier: Modifier = Modifier) {
    val view = LocalView.current
    if (view != null) {
        val insets = view.rootWindowInsets
        if (insets != null) {
            BoxWithConstraints(
                modifier = modifier
                    .padding(insets)
            ) {
                it
            }
        } else {
            it
        }
    } else {
        it
    }
}