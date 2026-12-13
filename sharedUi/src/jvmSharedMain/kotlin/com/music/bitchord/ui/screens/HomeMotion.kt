package com.music.bitchord.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Dp

/**
 * One place for the home feed's motion, so the header, cards and shelves all
 * settle with the same weight. Nothing here drives an endless loop; every
 * animation is a response to scrolling, loading or a tap.
 */
internal object HomeMotion {
    /** Card/page selection: deliberate, with enough damping to avoid wobble. */
    val card = spring<Float>(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)

    /** The header is lighter and settles faster than content. */
    val header = spring<Float>(dampingRatio = 0.92f, stiffness = Spring.StiffnessMedium)

    /** Shelf entrance and skeleton replacement. */
    val reveal = spring<Dp>(dampingRatio = 0.88f, stiffness = 260f)

    /** Page dots and transport pills. */
    val indicator = spring<Dp>(dampingRatio = 0.9f, stiffness = 320f)

    /** Fade used when rows appear after data arrives. */
    val fade = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)

    /** Delay between neighbouring shelves; capped by the caller. */
    const val STAGGER_MS = 45L

    /** Maximum number of stagger steps, so a long feed never lags behind a tap. */
    const val MAX_STAGGER_STEPS = 6
}
