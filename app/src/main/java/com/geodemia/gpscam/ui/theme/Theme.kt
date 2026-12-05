package com.geodemia.gpscam.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Tokens from docs/Geodemia GPS Cam Design System.dc.html (section 01, Color).
 *
 * Two schemes, matching the doc exactly: Chrome is the camera layer and is
 * always dark, a viewfinder that flips to white in daylight mode would blow
 * out the photo it's framing. Surface (Gallery/Settings/Detail/Verify/About)
 * follows the system light/dark preference like a normal app. Material You
 * dynamic color is deferred (see docs/features.md roadmap); this ships a
 * fixed brand palette instead, entirely through named tokens, so flipping
 * that switch later is a token-source swap, not a rebuild.
 *
 * Every M3 role below maps to how the mockups actually use color, not a
 * default M3 assumption: filled buttons and "on" switches are ink, not an
 * accent hue. Accent (verified/live/pending/tamper) is reserved for status
 * chips and dots, never for general chrome.
 */
private val AccentLive = ProofColors.Live
private val AccentPending = ProofColors.Pending
private val AccentTamper = ProofColors.Tamper

private val ChromeBase = ChromeTokens.Base
private val ChromeRaised = ChromeTokens.Raised
private val ChromePill = ChromeTokens.Pill
private val ChromeInk = ChromeTokens.Ink
private val ChromeMuted = Color(0xFFB7C7DD)
private val ChromeOutline = ChromeTokens.Outline

// Liquid-glass light surfaces (from figcraft v2 palette)
private val SurfaceBg = Color(0xFFF6F8F4)
private val SurfaceCard = Color(0xFFFFFFFF)
private val SurfaceDim = Color(0xFFEDF2EC)
private val SurfaceInk = Color(0xFF172B52)
private val SurfaceMuted = Color(0xFF5E6F84)
private val SurfaceOutline = Color(0xFFD5DED3)

private val SurfaceLightColors = lightColorScheme(
    primary = Color(0xFF172B52),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7F6),
    onPrimaryContainer = Color(0xFF172B52),
    secondary = Color(0xFF6F9B57),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EEE0),
    onSecondaryContainer = Color(0xFF243B1E),
    tertiary = ProofColors.Live,
    onTertiary = Color.White,
    background = SurfaceBg,
    onBackground = SurfaceInk,
    surface = SurfaceCard,
    onSurface = SurfaceInk,
    surfaceVariant = SurfaceDim,
    onSurfaceVariant = SurfaceMuted,
    surfaceContainer = Color(0xFFF9FBF8),
    surfaceContainerLow = Color(0xFFFCFDFC),
    surfaceContainerHigh = Color(0xFFF1F5EF),
    surfaceContainerHighest = Color(0xFFEAF0E8),
    outline = SurfaceOutline,
    outlineVariant = Color(0xFFE3EAE1),
    error = AccentTamper,
    onError = Color.White
)

private val SurfaceDarkColors = darkColorScheme(
    primary = ChromeInk,
    onPrimary = SurfaceInk,
    primaryContainer = ChromePill,
    onPrimaryContainer = ChromeInk,
    secondary = AccentLive,
    onSecondary = SurfaceInk,
    secondaryContainer = ChromeOutline,
    onSecondaryContainer = ChromeInk,
    tertiary = ProofColors.Verified,
    onTertiary = SurfaceInk,
    background = ChromeRaised,
    onBackground = ChromeInk,
    surface = ChromeRaised,
    onSurface = ChromeInk,
    surfaceVariant = ChromePill,
    onSurfaceVariant = ChromeMuted,
    outline = ChromeOutline,
    error = AccentTamper,
    onError = Color.White
)

/** Camera layer: Capture, Launch, Onboarding, Signature pad. Always this scheme, never the system's. */
private val ChromeColors = darkColorScheme(
    primary = ChromeInk,
    onPrimary = ChromeBase,
    primaryContainer = ChromePill,
    onPrimaryContainer = ChromeInk,
    secondary = AccentLive,
    onSecondary = ChromeBase,
    secondaryContainer = ChromeOutline,
    onSecondaryContainer = ChromeInk,
    tertiary = ProofColors.Verified,
    onTertiary = ChromeBase,
    background = ChromeBase,
    onBackground = ChromeInk,
    surface = ChromeRaised,
    onSurface = ChromeInk,
    surfaceVariant = ChromePill,
    onSurfaceVariant = ChromeMuted,
    outline = ChromeOutline,
    error = AccentTamper,
    onError = Color.White
)

/** Top-level theme for Gallery/Settings/Detail/Verify/About. Follows the system. */
@Composable
fun GeodemiaGPSCameraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SurfaceDarkColors else SurfaceLightColors
    MaterialTheme(colorScheme = colorScheme, typography = GeodemiaGPSCameraTypography, shapes = GeoTagShapes, content = content)
}

/** Nested override for the camera layer. Wrap Capture/Launch/Onboarding/Signature content in this. */
@Composable
fun GeoTagChromeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ChromeColors, typography = GeodemiaGPSCameraTypography, shapes = GeoTagShapes, content = content)
}

/**
 * The app is edge-to-edge (transparent bars, see MainActivity), so only the
 * bar icon colour needs choosing: light icons over the dark camera layer and
 * dark mode, dark icons over the light surface theme. Called once from the
 * nav host with the current destination, so it follows every navigation
 * instead of whichever theme happened to compose last.
 */
@Composable
fun SystemBarIcons(darkBackground: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as Activity).window
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkBackground
            isAppearanceLightNavigationBars = !darkBackground
        }
    }
}
