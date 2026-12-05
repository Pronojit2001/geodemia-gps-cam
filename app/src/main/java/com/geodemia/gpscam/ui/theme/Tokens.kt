package com.geodemia.gpscam.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Geodemia "Liquid Glass" design system (v2).
 * White, airy surfaces + frosted glass cards + deep-navy/soft-sage brand accents.
 * Principles:
 *  1. Proof first: integrity states are always visible and unambiguous.
 *  2. The frame is sacred: chrome stays calm and out of the photo.
 *  3. Readable in the sun, with gloves on: big targets, strong contrast.
 *  4. Simple by default, deep on demand.
 *  5. Calm, premium, trustworthy.
 */

/** Camera/HUD layer: deep glass navy over imagery. */
object ChromeTokens {
    val Base = Color(0xFF101C34)
    val Raised = Color(0xFF172748)
    val Pill = Color(0xCC1A2C4A)
    val Ink = Color(0xFFF7FAF8)
    val InkMuted = Color(0xD6F2F6F4)
    val Muted = Color(0x9CF2F6F4)
    val Outline = Color(0xFF36507A)
    val OutlineSoft = Color(0x42FFFFFF)
    /** Translucent control background over the live preview. */
    val Glass = Color(0xA81A2B48)
    val GlassBorder = Color(0x52FFFFFF)
    /** Text/icons on an Ink-filled button. */
    val OnInk = Color(0xFF172B52)
}

/** Light "liquid glass" surface tokens for cards/sheets. */
object GlassTokens {
    val Card = Color(0xEFFFFFFF)
    val CardStrong = Color(0xFAFFFFFF)
    val CardSoft = Color(0xD9F7FAF6)
    val Border = Color(0x33445C82)
    val BorderSoft = Color(0x1F445C82)
    val Highlight = Color(0xCCFFFFFF)
    val SageTint = Color(0x1A7DAA64)
    val NavyTint = Color(0x0F172B52)
}

/**
 * Proof and status colours. Fixed in every theme (including dynamic colour)
 * because their meaning must never shift. Always paired with an icon and a
 * word, never colour alone.
 */
object ProofColors {
    val Verified = Color(0xFF7DAA64)
    /** Same hue, darker, for 4.5:1 contrast on light surfaces. */
    val VerifiedOnLight = Color(0xFF3F6D2D)
    val Live = Color(0xFF4F83D6)
    val Pending = Color(0xFFD8922B)
    val Tamper = Color(0xFFD94A45)

    /** Verified green that reads on whatever surface is current. */
    val verified: Color
        @Composable @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background.luminance() > 0.5f) VerifiedOnLight else Verified
}

/** 4dp grid. Screen margins are [L] on phones, [XL] from 600dp wide. */
object Spacing {
    val XXS = 2.dp
    val XS = 4.dp
    val S = 8.dp
    val M = 12.dp
    val L = 16.dp
    val XL = 24.dp
    val XXL = 32.dp
}

/** Corner radii. A nested corner is the outer radius minus the padding between them. */
object Radii {
    val XS = 6.dp
    val S = 10.dp
    val M = 16.dp
    val L = 24.dp
}

/** Durations (ms). Motion explains a change; nothing loops or decorates. */
object Motion {
    const val QUICK = 120
    const val STANDARD = 220
    const val FRAME = 280
    const val EMPHASIZED = 400
}

val GeoTagShapes = Shapes(
    extraSmall = RoundedCornerShape(Radii.XS),
    small = RoundedCornerShape(Radii.S),
    medium = RoundedCornerShape(Radii.M),
    large = RoundedCornerShape(Radii.L),
    extraLarge = RoundedCornerShape(28.dp)
)
