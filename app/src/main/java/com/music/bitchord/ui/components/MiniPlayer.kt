package com.music.bitchord.ui.components

import com.music.bitchord.R

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.ui.components.thumbnailBorder
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import com.music.bitchord.playback.MusicOnlyPlayback
import com.music.bitchord.ui.player.PlayerDock
import com.music.bitchord.ui.player.PlayerSkipGlyph
import com.music.bitchord.ui.player.PlayerSkipMotion
import com.music.bitchord.ui.player.rememberPlayerSkipMotion
import com.music.bitchord.ui.player.PlayerPlayPauseGlyph
import com.music.bitchord.ui.player.rememberPlayerPlayPauseMotion
import com.music.bitchord.ui.player.AndroidMusicVideo
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import com.music.bitchord.data.settings.MusicBarStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * The transport buttons' touch target. Material's default 48dp is what a bar
 * this slim is really made of, so it sets the height on its own.
 */
private val GLYPH_SLOT = 40.dp

/**
 * The play and skip glyphs themselves.
 *
 * Deliberately grown inside [GLYPH_SLOT] rather than by growing the slot: the
 * slot is level with the 40dp artwork opposite it, and it is the taller of the
 * two that sets the row's height — so a bigger slot would make the whole bar
 * taller, which is not what a bigger glyph is being asked for. At 32 there is
 * still 4dp of clearance to the slot's edge on every side.
 */
private val GLYPH_SIZE = 32.dp

/** The spinner that stands in for the play glyph, kept in proportion to it. */
private val SPINNER_SIZE = 22.dp

/**
 * The gap between the two transport controls.
 *
 * Material asks for at least 8dp between adjacent touch targets, and these had
 * none: two [GLYPH_SLOT] boxes sharing an edge, so the boundary between "pause"
 * and "skip" was a line with nothing either side of it. What space there looked
 * to be was only the margin each glyph keeps inside its own slot, and a thumb
 * lands on a target's edge far more often than it lands on a glyph's.
 *
 * Taken from the title's width rather than the bar's height, so nothing above
 * or below it moves.
 */
private val TRANSPORT_GAP = 8.dp

/**
 * Vertical padding, which with the 40dp artwork sets the bar's height at 56dp
 * and so its pill radius at 28.
 */
private val ROW_PADDING_VERTICAL = 8.dp

/**
 * Horizontal padding, deliberately larger than the vertical.
 *
 * A pill's ends are semicircles, so the edge nearest the artwork is not the
 * one beside it but the one curving away above and below it. At the artwork's
 * top corner that edge has already come 8.4dp in from the left — level with
 * where square corners would have put the whole side. Padding the ends by the
 * vertical figure would leave the artwork touching the curve; 12 clears it
 * with room, and reads as centred rather than jammed into the round.
 */
private val ROW_PADDING_HORIZONTAL = 12.dp

/**
 * The artwork's corner, on the 8dp every other thumbnail in the app carries.
 *
 * It used to be 7, picked so the bar's corner could sit concentric with it.
 * A pill has no corner to be concentric with — its radius is whatever half the
 * height happens to be — so that constraint is gone and the artwork can go
 * back to matching [SongRow].
 */
private val ART_CORNER = 8.dp

/** Distance that makes a horizontal drag an intentional track change. */
private val TRACK_SWIPE_THRESHOLD = 72.dp

/**
 * How much further a drag may go sideways than up and still be a pull. A
 * thumb swiping up from the bottom of the screen travels on an arc, and judged
 * level, 1:1, a good share of real pulls came out sideways — too short to skip
 * a track, so they did nothing at all. Steeper than about 34 degrees above
 * level is a pull.
 */
private const val PULL_BIAS = 1.5f

/**
 * The finger distance over which the bar's own rise slows to about half its
 * starting rate. It is the player that follows the finger; the bar gives a
 * little and then less, so the pull visibly takes hold of something before
 * the player has come up over it.
 */
private val PULL_LIFT_EASE = 72.dp

/** The bar's rise per pixel of finger as a pull starts. */
private const val PULL_LIFT_RATE = 0.5f

/**
 * How far the bar rises for [pulled] pixels of finger: [PULL_LIFT_RATE] of the
 * finger to begin with, slowing the further it goes — a rubber band with no
 * end to it, so the bar keeps creeping up for as long as the finger does
 * rather than meeting a ceiling. Its rate is RATE / sqrt(1 + pulled / ease).
 */
private fun pullLift(pulled: Float, ease: Float): Float =
    if (pulled <= 0f || ease <= 0f) {
        0f
    } else {
        PULL_LIFT_RATE * 2f * ease * (sqrt(1f + pulled / ease) - 1f)
    }

/**
 * Pulling the mini player up into the full player, the way the full player is
 * pulled back down into it: the player follows the finger the whole way, and
 * on release carries on to whichever end the gesture meant — open for a flick
 * upwards or for most of the way up, closed for anything less.
 *
 * Implemented by the host, which owns the player's sheet.
 */
interface MiniPlayerPull {
    /** The finger moved this far, in pixels — negative is upwards. */
    fun drag(delta: Float)

    /** The finger lifted, moving this fast in pixels a second. */
    fun release(velocity: Float)
}

/**
 * Both of the bar's drags, for both mini-player materials: sideways through
 * the queue — a left swipe advances, a right one goes back, matching the full
 * player's artwork — and up into the player through [pull].
 *
 * One detector rather than one per axis, so a gesture is decided once, by the
 * way it is heading as it passes the touch slop. Two detectors raced each
 * other to their own axis's slop, and the sideways one was asked first — see
 * [PULL_BIAS] for what that did to pulls. The tap to expand is left to the
 * clickable, and is cancelled by this consuming the drag, as it was before.
 *
 * Under a pull the bar itself rises with it, less and less ([pullLift]), so this goes
 * where the bar's own transforms start: the finger is read outside that lift,
 * so a rising bar doesn't take distance off the finger it is following.
 *
 * Track swipes wait until the finger lifts, so one long gesture never skips
 * more than one item.
 */
@Composable
internal fun Modifier.miniPlayerGestures(
    pull: MiniPlayerPull?,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    /** Listening in a party whose host holds the controls. Swipes say so instead of skipping. */
    locked: Boolean = false,
    onBlocked: () -> Unit = {},
): Modifier {
    // Playback state updates can recompose the bar while a finger is down.
    // Keep the gesture coroutine alive through those updates while still
    // dispatching to the latest controller callbacks when the drag finishes.
    val currentPull by rememberUpdatedState(pull)
    val currentOnNext by rememberUpdatedState(onNext)
    val currentOnPrevious by rememberUpdatedState(onPrevious)
    val currentLocked by rememberUpdatedState(locked)
    val currentOnBlocked by rememberUpdatedState(onBlocked)
    val scope = rememberCoroutineScope()
    // Read at draw only, in the layer below: a pull moves the bar without
    // recomposing it.
    val lift = remember { mutableFloatStateOf(0f) }
    val settle = remember { arrayOfNulls<Job>(1) }
    return pointerInput(Unit) {
        val trackThreshold = TRACK_SWIPE_THRESHOLD.toPx()
        val liftEase = PULL_LIFT_EASE.toPx()
        val maxVelocity = viewConfiguration.maximumFlingVelocity
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val pointer = down.id
            // Up to the slop: which way this is heading, or nothing at all.
            var start: PointerInputChange? = null
            var vertical = false
            while (start == null) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == pointer }
                    ?: return@awaitEachGesture
                // Lifted inside the slop is a tap, and the tap is the clickable's.
                if (!change.pressed || change.isConsumed) return@awaitEachGesture
                val moved = change.position - down.position
                if (moved.getDistance() < viewConfiguration.touchSlop) continue
                vertical = moved.y < 0f && abs(moved.x) < -moved.y * PULL_BIAS
                // Downwards has nothing to do on the bar, and nor has a pull
                // with no player to pull: left as they always were, a drag that
                // ends inside the bar still counts as its tap.
                if (!vertical && abs(moved.x) < abs(moved.y)) return@awaitEachGesture
                if (vertical && currentPull == null) return@awaitEachGesture
                change.consume()
                start = change
            }
            val slopped = start ?: return@awaitEachGesture

            if (!vertical) {
                var dragged = slopped.position.x - down.position.x
                // Read before consuming: a consumed change reports no movement.
                val finished = drag(pointer) { change ->
                    dragged += change.positionChange().x
                    change.consume()
                }
                if (!finished) return@awaitEachGesture
                val crossed = dragged <= -trackThreshold || dragged >= trackThreshold
                when {
                    currentLocked -> if (crossed) currentOnBlocked()
                    dragged <= -trackThreshold -> currentOnNext()
                    dragged >= trackThreshold -> currentOnPrevious()
                }
                return@awaitEachGesture
            }

            val target = currentPull ?: return@awaitEachGesture
            settle[0]?.cancel()
            val tracker = VelocityTracker()
            tracker.addPointerInputChange(down)
            tracker.addPointerInputChange(slopped)
            // The player gets all of it from the touch down, slop included, so
            // it starts out level with the finger. The bar starts from here,
            // from nothing: lifted by the slop as well, it jumped a few pixels
            // in one frame before it began to follow.
            target.drag(slopped.position.y - down.position.y)
            var pulled = 0f
            val finished = drag(pointer) { change ->
                val delta = change.positionChange().y
                change.consume()
                tracker.addPointerInputChange(change)
                pulled -= delta
                target.drag(delta)
                lift.floatValue = pullLift(pulled, liftEase)
            }
            target.release(
                if (finished) tracker.calculateVelocity().y.coerceIn(-maxVelocity, maxVelocity) else 0f,
            )
            // Let go, the bar springs home: under the player on its way up, or
            // in full view if the pull fell short and the player went back.
            val from = lift.floatValue
            settle[0] = scope.launch {
                animate(
                    initialValue = from,
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.65f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { value, _ -> lift.floatValue = value }
            }
        }
    }.graphicsLayer { translationY = -lift.floatValue }
}

/**
 * The mini player's cover as one end of the player opening and closing — see
 * [PlayerDock]. Shared by both mini-player materials.
 *
 * Reports where it is on being placed, and nothing more: the coordinates are
 * the same object for as long as the cover is on screen, and the player turns
 * them into a position only on the frames it is actually flying to them, so a
 * bar folding and unfolding on every scroll pays nothing for this.
 *
 * Stands aside while the player's own artwork is on its way to or from here.
 * Read at draw, off the sheet's offset — a layer property per frame of the
 * sheet's travel, never a recomposition of the bar.
 */
@Composable
internal fun Modifier.playerDockArt(dock: PlayerDock?, corner: Dp): Modifier {
    if (dock == null) return this
    val placed = remember { arrayOfNulls<LayoutCoordinates>(1) }
    DisposableEffect(dock) {
        onDispose { placed[0]?.let(dock::releaseMiniArt) }
    }
    return this
        .onPlaced { coordinates ->
            placed[0] = coordinates
            dock.reportMiniArt(coordinates, corner)
        }
        .graphicsLayer { alpha = if (dock.coversMiniArt) 0f else 1f }
}

/** The mini player's cover for a music video: 16:9 at the cover's 40dp height. */
private val VIDEO_ART_WIDTH = 71.dp

/** Frosted mini player that rides just above the floating tab bar. */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    hazeState: HazeState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    /** @see com.music.bitchord.data.listentogether.ListenTogether.State.controlsLocked */
    controlsLocked: Boolean = false,
    onBlockedControl: () -> Unit = {},
    /** Where the player's artwork lands when it closes into this bar. */
    dock: PlayerDock? = null,
    /** Dragging the bar up into the player. */
    pull: MiniPlayerPull? = null,
    /** False while the expanded player covers this bar. */
    animationsActive: Boolean = true,
    modifier: Modifier = Modifier,
    progress: () -> Float = { 0f },
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)? = null,
) {
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val style by AppSettings.musicBarStyle.collectAsStateWithLifecycle()
    val barBlurEnabled by AppSettings.musicBarBlurEnabled.collectAsStateWithLifecycle()
    val barBlurIntensity by AppSettings.musicBarBlurIntensity.collectAsStateWithLifecycle()
    val frostedBar by AppSettings.frostedMusicBar.collectAsStateWithLifecycle()
    val barTransparency by AppSettings.musicBarTransparency.collectAsStateWithLifecycle()
    val barCornerRadius by AppSettings.musicBarCornerRadius.collectAsStateWithLifecycle()
    val accentTint by AppSettings.musicBarAccentTint.collectAsStateWithLifecycle()

    val haptics = rememberHaptics()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val nextMotion = rememberPlayerSkipMotion(active = animationsActive, reduceMotion = reduceAnimation)
    val playPauseMotion = rememberPlayerPlayPauseMotion(
        isPlaying = isPlaying,
        active = animationsActive && !isLoading,
        reduceMotion = reduceAnimation,
    )

    val useBlur = !reduceDynamicBlur && barBlurEnabled && barBlurIntensity > 0.5f
    val isFrostedSurface = frostedBar || style == MusicBarStyle.FROSTED
    val baseSurface = MaterialTheme.colorScheme.surface
    val accentColor = MaterialTheme.colorScheme.primary

    val resolvedRadius = when (style) {
        MusicBarStyle.CLASSIC -> 28.dp
        MusicBarStyle.COMPACT -> 22.dp
        MusicBarStyle.FROSTED -> 26.dp
        MusicBarStyle.FLOATING -> barCornerRadius.dp
        MusicBarStyle.MINIMAL -> 14.dp
        MusicBarStyle.CAPSULE -> 28.dp
        MusicBarStyle.EXPRESSIVE -> barCornerRadius.dp
    }
    val shape = RoundedCornerShape(resolvedRadius)
    val outerGutter = if (style == MusicBarStyle.FLOATING) BAR_GUTTER + 8.dp else BAR_GUTTER
    val surfaceAlpha = barTransparency.coerceIn(0.25f, 1f)
    val effectiveFill = when {
        isFrostedSurface -> Color.White.copy(alpha = (0.12f * surfaceAlpha + 0.04f).coerceIn(0.08f, 0.28f))
        style == MusicBarStyle.MINIMAL -> baseSurface.copy(alpha = (0.55f * surfaceAlpha).coerceIn(0.18f, 0.65f))
        accentTint -> Color(
            red = (baseSurface.red * 0.72f + accentColor.red * 0.28f).coerceIn(0f, 1f),
            green = (baseSurface.green * 0.72f + accentColor.green * 0.28f).coerceIn(0f, 1f),
            blue = (baseSurface.blue * 0.72f + accentColor.blue * 0.28f).coerceIn(0f, 1f),
            alpha = surfaceAlpha,
        )
        else -> baseSurface.copy(alpha = surfaceAlpha)
    }

    fun Modifier.miniBarSurface(targetShape: RoundedCornerShape, fillColor: Color): Modifier = this
        .clip(targetShape)
        .then(
            if (!useBlur) {
                Modifier.background(fillColor)
            } else {
                Modifier.optimizedHazeEffect(
                    state = hazeState,
                    style = HazeStyle(
                        backgroundColor = baseSurface.copy(alpha = if (isFrostedSurface) 0.14f else surfaceAlpha * 0.72f),
                        tints = listOf(HazeTint(fillColor)),
                        blurRadius = barBlurIntensity.dp,
                        noiseFactor = if (isFrostedSurface) 0.04f else 0f,
                    ),
                )
            },
        )
        .border(
            width = if (isFrostedSurface) 0.8.dp else 0.5.dp,
            color = if (isFrostedSurface) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f),
            shape = targetShape,
        )

    @Composable
    fun ArtTile(artSize: Dp, corner: Dp) {
        val showsPicture = song.isVideo && MusicOnlyPlayback.showsPicture(song.videoId)
        val artWidth by animateDpAsState(
            targetValue = if (showsPicture && !VideoThumbnails.square) VIDEO_ART_WIDTH else artSize,
            label = "miniArtWidth",
        )
        Box(
            modifier = Modifier
                .size(width = artWidth, height = artSize)
                .playerDockArt(dock, corner)
                .clip(RoundedCornerShape(corner))
                .thumbnailBorder(RoundedCornerShape(corner))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            MiniPlayerArtwork(song, autoMixArtwork)
            if (showsPicture) {
                AndroidMusicVideo(
                    videoId = song.videoId,
                    fit = false,
                    onRenderedChanged = {},
                    modifier = Modifier.fillMaxSize(),
                    priority = 0,
                )
            }
        }
    }

    @Composable
    fun PlayPauseButton(slotSize: Dp = GLYPH_SLOT, glyphSize: Dp = GLYPH_SIZE) {
        if (isLoading) {
            Box(Modifier.size(slotSize), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onBackground,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(SPINNER_SIZE),
                )
            }
        } else {
            IconButton(
                onClick = {
                    haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                    playPauseMotion.onTap()
                    onPlayPause()
                },
                modifier = Modifier.size(slotSize),
            ) {
                PlayerPlayPauseGlyph(
                    motion = playPauseMotion,
                    play = Icons.Rounded.PlayArrow,
                    pause = Icons.Rounded.Pause,
                    playPainter = rememberVectorPainter(Icons.Rounded.PlayArrow),
                    pausePainter = rememberVectorPainter(Icons.Rounded.Pause),
                    contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(glyphSize),
                )
            }
        }
    }

    @Composable
    fun NextButton(slotSize: Dp = GLYPH_SLOT) {
        IconButton(
            onClick = {
                haptics.play(Haptic.SkipNext)
                nextMotion.onTap()
                onNext()
            },
            enabled = !controlsLocked,
            modifier = Modifier.size(slotSize),
        ) {
            MiniPlayerNextGlyph(
                motion = nextMotion,
                tint = MaterialTheme.colorScheme.onBackground
                    .copy(alpha = if (controlsLocked) 0.3f else 1f),
            )
        }
    }

    @Composable
    fun PrevButton(slotSize: Dp = GLYPH_SLOT) {
        IconButton(
            onClick = {
                haptics.play(Haptic.SkipPrevious)
                onPrevious()
            },
            enabled = !controlsLocked,
            modifier = Modifier.size(slotSize),
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = stringResource(R.string.widget_previous),
                tint = MaterialTheme.colorScheme.onBackground
                    .copy(alpha = if (controlsLocked) 0.3f else 0.9f),
                modifier = Modifier.size(22.dp),
            )
        }
    }

    val gestureWrapper = modifier
        .padding(horizontal = outerGutter)
        .miniPlayerGestures(
            pull = pull,
            onNext = {
                haptics.play(Haptic.SkipNext)
                onNext()
            },
            onPrevious = {
                haptics.play(Haptic.SkipPrevious)
                onPrevious()
            },
            locked = controlsLocked,
            onBlocked = onBlockedControl,
        )

    if (style == MusicBarStyle.CAPSULE) {
        // 3 separated capsule segments (Looper Sections inspiration): track pill + play + next
        val leftShape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 14.dp, bottomEnd = 14.dp)
        val midShape = RoundedCornerShape(14.dp)
        val rightShape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp, topEnd = 28.dp, bottomEnd = 28.dp)
        Row(
            modifier = gestureWrapper.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .miniBarSurface(leftShape, effectiveFill)
                    .clickable(onClick = onExpand)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArtTile(artSize = 40.dp, corner = 20.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    ExplicitSongTitle(
                        song = song,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        badgeColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        fadeOverflow = true,
                    )
                    FadingLine(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .miniBarSurface(midShape, accentColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                PlayPauseButton()
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(52.dp, 56.dp)
                    .miniBarSurface(rightShape, effectiveFill),
                contentAlignment = Alignment.Center,
            ) {
                NextButton()
            }
        }
        return
    }

    val isCompact = style == MusicBarStyle.COMPACT
    val isMinimal = style == MusicBarStyle.MINIMAL
    val isFloating = style == MusicBarStyle.FLOATING
    val isExpressive = style == MusicBarStyle.EXPRESSIVE

    val artSize = when {
        isCompact -> 34.dp
        isMinimal -> 38.dp
        else -> 40.dp
    }
    val artCorner = when {
        isMinimal -> 8.dp
        isExpressive -> artSize / 2
        else -> ART_CORNER
    }

    Box(
        modifier = gestureWrapper
            .then(if (isFloating) Modifier.shadow(14.dp, shape, clip = false) else Modifier)
            .miniBarSurface(shape, effectiveFill)
            .then(
                if (isExpressive || accentTint) {
                    Modifier.background(
                        Brush.horizontalGradient(
                            listOf(
                                accentColor.copy(alpha = if (isExpressive) 0.26f else 0.14f),
                                Color.Transparent,
                            ),
                        ),
                    )
                } else Modifier,
            )
            .clickable(onClick = onExpand),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isCompact) 10.dp else ROW_PADDING_HORIZONTAL,
                        vertical = if (isCompact) 5.dp else ROW_PADDING_VERTICAL,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArtTile(artSize = artSize, corner = artCorner)
                Spacer(Modifier.width(if (isCompact) 8.dp else 10.dp))
                Column(Modifier.weight(1f)) {
                    ExplicitSongTitle(
                        song = song,
                        style = if (isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        badgeColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        fadeOverflow = true,
                    )
                    FadingLine(
                        text = song.artist,
                        style = if (isCompact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isExpressive) {
                    PrevButton(slotSize = 36.dp)
                }
                PlayPauseButton(
                    slotSize = if (isCompact) 36.dp else GLYPH_SLOT,
                    glyphSize = if (isCompact) 26.dp else GLYPH_SIZE,
                )
                if (!isCompact) {
                    Spacer(Modifier.width(TRANSPORT_GAP))
                }
                NextButton(slotSize = if (isCompact) 36.dp else GLYPH_SLOT)
            }
            if (isMinimal || isFloating || isExpressive) {
                val p = progress().coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isMinimal) 10.dp else 16.dp)
                        .padding(bottom = if (isMinimal) 4.dp else 6.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.14f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(p)
                            .background(if (isExpressive) accentColor else MaterialTheme.colorScheme.onBackground),
                    )
                }
            }
        }
    }
}

@Composable
internal fun MiniPlayerArtwork(song: Song, autoMixArtwork: (@Composable (String?, Modifier) -> Unit)?) {
    val model = rememberRemoteArtworkUrl(song)?.artworkAt(ROW_ART_PX)
    val modifier = Modifier.fillMaxSize()
    if (autoMixArtwork != null) {
        autoMixArtwork(model, modifier)
    } else {
        AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    }
}

/**
 * The full player's skip-forward glyph, at the mini player's scale.
 *
 * Sized against the play glyph beside it the way the full player sizes it
 * against its own play button — about half as wide again and two thirds as
 * tall — and squashed by the same 0.85, so the two players' next buttons
 * read as one glyph at two sizes. Shared with the glass bar's docked player.
 */
@Composable
internal fun MiniPlayerNextGlyph(tint: Color, motion: PlayerSkipMotion) {
    PlayerSkipGlyph(
        motion = motion,
        contentDescription = stringResource(R.string.widget_next),
        tint = tint,
        modifier = Modifier
            .size(NEXT_GLYPH_SIZE)
            .graphicsLayer { scaleY = 0.85f },
    )
}

private val NEXT_GLYPH_SIZE = 25.dp
