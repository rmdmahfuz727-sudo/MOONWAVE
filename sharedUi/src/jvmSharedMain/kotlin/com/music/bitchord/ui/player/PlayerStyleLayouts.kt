package com.music.bitchord.ui.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.model.LikeStatus
import com.music.bitchord.data.model.PLAYER_ART_PX
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.data.settings.PlayerBackgroundMode
import com.music.bitchord.data.settings.PlayerLayoutStyle
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.sharedui.resources.*
import com.music.bitchord.ui.components.ExplicitBadge
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import com.music.bitchord.ui.icons.MoonwaveIcons
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

// ---- Expressive Artwork Shapes ----

enum class ExpressiveArtShape {
    SQUIRCLE,
    SCALLOP,
    CLOVER,
    BURST,
    ARCH,
}

fun expressiveShapeForSong(songKey: String, styleSeed: Int): ExpressiveArtShape {
    val pool = ExpressiveArtShape.entries
    val hash = abs(songKey.hashCode() * 265443576 + styleSeed * 159733467)
    return pool[hash % pool.size]
}

fun shapeForExpressiveKind(kind: ExpressiveArtShape): Shape = when (kind) {
    ExpressiveArtShape.SQUIRCLE -> RoundedCornerShape(28.dp)
    ExpressiveArtShape.ARCH -> ArchArtShape
    ExpressiveArtShape.SCALLOP -> ScallopArtShape
    ExpressiveArtShape.CLOVER -> CloverArtShape
    ExpressiveArtShape.BURST -> BurstArtShape
}

val ScallopArtShape: Shape = polarShape(lobes = 12, depth = 0.085f, steps = 180)
val CloverArtShape: Shape = polarShape(lobes = 4, depth = 0.145f, steps = 160)
val BurstArtShape: Shape = polarShape(lobes = 16, depth = 0.095f, steps = 192)
val ArchArtShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val bottomR = min(w, h) * 0.12f
    val topArchH = w * 0.5f
    moveTo(0f, topArchH)
    cubicTo(0f, topArchH * 0.2f, w * 0.2f, 0f, w * 0.5f, 0f)
    cubicTo(w * 0.8f, 0f, w, topArchH * 0.2f, w, topArchH)
    lineTo(w, h - bottomR)
    quadraticTo(w, h, w - bottomR, h)
    lineTo(bottomR, h)
    quadraticTo(0f, h, 0f, h - bottomR)
    close()
}

private fun polarShape(lobes: Int, depth: Float, steps: Int): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseR = min(cx, cy) * (1f - depth)
    for (i in 0..steps) {
        val theta = (i.toFloat() / steps) * (2f * PI.toFloat())
        val r = baseR * (1f + depth * cos(lobes * theta))
        val x = cx + r * cos(theta)
        val y = cy + r * sin(theta)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

// ---- Player Background Layer ----

@Composable
fun PlayerCustomBackgroundOverlay(
    mode: PlayerBackgroundMode,
    animatedGradient: Boolean,
    reduceAnimation: Boolean,
    imageUrl: String?,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    if (mode == PlayerBackgroundMode.ARTWORK) return

    val context = LocalPlatformContext.current
    var paletteColors by remember(imageUrl) {
        mutableStateOf(
            listOf(
                Color(0xFF4F2D7F),
                Color(0xFF9E3A64),
                Color(0xFF1F3B5C),
            ),
        )
    }
    LaunchedEffect(imageUrl) {
        if (!imageUrl.isNullOrBlank()) {
            prefetchArtworkPalette(context, imageUrl)?.colors?.takeIf { it.isNotEmpty() }?.let {
                paletteColors = it
            }
        }
    }

    val primaryAccent by animateColorAsState(
        targetValue = paletteColors.first(),
        animationSpec = tween(700),
        label = "bgAccent1",
    )
    val secondaryAccent by animateColorAsState(
        targetValue = paletteColors.getOrElse(1) { primaryAccent },
        animationSpec = tween(700),
        label = "bgAccent2",
    )

    val phase = if (animatedGradient && !reduceAnimation && active && mode != PlayerBackgroundMode.DARK) {
        val transition = rememberInfiniteTransition(label = "bgDrift")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bgPhase",
        )
        p
    } else {
        0.35f
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (mode) {
            PlayerBackgroundMode.DARK -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF101014), Color(0xFF060608), Color.Black),
                            ),
                        ),
                )
            }
            PlayerBackgroundMode.ACCENT -> {
                val baseDark = lerp(primaryAccent, Color(0xFF0A0A0D), 0.72f)
                val midDark = lerp(primaryAccent, Color(0xFF060608), 0.86f)
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(baseDark, midDark, Color(0xFF050507)),
                        ),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryAccent.copy(alpha = 0.36f), Color.Transparent),
                            center = Offset(size.width * (0.25f + 0.5f * phase), size.height * 0.28f),
                            radius = size.maxDimension * 0.65f,
                        ),
                        center = Offset(size.width * (0.25f + 0.5f * phase), size.height * 0.28f),
                        radius = size.maxDimension * 0.65f,
                    )
                }
            }
            PlayerBackgroundMode.GRADIENT -> {
                val topColor = lerp(primaryAccent, Color(0xFF111116), 0.56f)
                val bottomColor = lerp(secondaryAccent, Color(0xFF060609), 0.78f)
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(topColor, bottomColor, Color(0xFF060608)),
                            start = Offset(size.width * (0.15f + 0.7f * phase), 0f),
                            end = Offset(size.width * (0.85f - 0.7f * phase), size.height),
                        ),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(secondaryAccent.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * (0.8f - 0.55f * phase), size.height * 0.42f),
                            radius = size.maxDimension * 0.55f,
                        ),
                        center = Offset(size.width * (0.8f - 0.55f * phase), size.height * 0.42f),
                        radius = size.maxDimension * 0.55f,
                    )
                }
            }
            PlayerBackgroundMode.ARTWORK -> Unit
        }
    }
}

// ---- Display Names ----

fun playerLayoutStyleLabel(style: PlayerLayoutStyle): String = when (style) {
    PlayerLayoutStyle.CLASSIC -> "Classic"
    PlayerLayoutStyle.ARC -> "Arc"
    PlayerLayoutStyle.ASYMMETRIC -> "Asymmetric"
    PlayerLayoutStyle.CARD -> "Card"
    PlayerLayoutStyle.DISC -> "Disc"
    PlayerLayoutStyle.FULL_BLEED -> "Full Bleed"
    PlayerLayoutStyle.CAPSULE -> "Capsule"
    PlayerLayoutStyle.M3_WAVY -> "M3 Wavy"
    PlayerLayoutStyle.M3_SCALLOP -> "M3 Scallop"
    PlayerLayoutStyle.M3_CLOVER -> "M3 Clover"
    PlayerLayoutStyle.M3_BURST -> "M3 Burst"
    PlayerLayoutStyle.VISTA -> "Vista"
    PlayerLayoutStyle.IMMERSIVE -> "Immersive"
}

// ---- Styled Portrait Player Layouts (all non-Classic styles) ----

@Composable
internal fun StyledPortraitPlayerBody(
    style: PlayerLayoutStyle,
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    shown: () -> Float,
    onScrub: (Float) -> Unit,
    onScrubFinished: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    hasPrevious: Boolean,
    hasNext: Boolean,
    pastRestartPoint: Boolean,
    controlsLocked: Boolean,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    autoplayEnabled: Boolean,
    likeStatus: LikeStatus,
    signedIn: Boolean,
    accountName: String?,
    hideVolumeBar: Boolean,
    hideLyricsPreview: Boolean,
    syncedLyricsEnabled: Boolean,
    displayedLyrics: List<LyricLine>,
    lyricsUnavailable: Boolean,
    lyricsLoadingText: String,
    lyricsPlayhead: LyricPlayhead?,
    volumeLevel: () -> Float,
    onVolumeChange: (Float) -> Unit,
    onVolumeChangeFinished: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAutoplay: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenOutput: () -> Unit,
    onListenTogether: () -> Unit,
    onOpenListenTogetherMembers: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
    reduceAnimation: Boolean,
    compactPreview: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val artModel = remember(song.videoId, song.thumbnailUrl) {
        song.thumbnailUrl?.artworkAt(PLAYER_ART_PX)
    }
    val haptics = rememberHaptics()
    val liked = likeStatus == LikeStatus.LIKE
    val previousEnabled = !controlsLocked && (hasPrevious || pastRestartPoint)
    val nextEnabled = !controlsLocked && hasNext

    val discRotation by rememberDiscRotation(isPlaying && !reduceAnimation && style == PlayerLayoutStyle.DISC)

    // Choose shape based on style
    val artShape: Shape = when (style) {
        PlayerLayoutStyle.ARC, PlayerLayoutStyle.DISC -> CircleShape
        PlayerLayoutStyle.CAPSULE -> RoundedCornerShape(36.dp)
        PlayerLayoutStyle.M3_WAVY -> shapeForExpressiveKind(expressiveShapeForSong(song.videoId, style.ordinal))
        PlayerLayoutStyle.M3_SCALLOP -> ScallopArtShape
        PlayerLayoutStyle.M3_CLOVER -> CloverArtShape
        PlayerLayoutStyle.M3_BURST -> BurstArtShape
        PlayerLayoutStyle.CARD -> RoundedCornerShape(22.dp)
        PlayerLayoutStyle.ASYMMETRIC -> RoundedCornerShape(24.dp)
        PlayerLayoutStyle.FULL_BLEED -> RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
        PlayerLayoutStyle.VISTA, PlayerLayoutStyle.IMMERSIVE -> RoundedCornerShape(26.dp)
        PlayerLayoutStyle.CLASSIC -> RoundedCornerShape(18.dp)
    }

    val paddingH = if (compactPreview) 16.dp else 24.dp

    if (style == PlayerLayoutStyle.ARC || style == PlayerLayoutStyle.ASYMMETRIC) {
        // Editorial asymmetric / arc layout: large hero artwork on top + lower title/vertical right controls rail
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = paddingH),
        ) {
            Spacer(Modifier.height(if (compactPreview) 8.dp else 14.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val artFraction = if (style == PlayerLayoutStyle.ARC) 0.78f else 0.90f
                Box(
                    modifier = Modifier
                        .fillMaxWidth(artFraction)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = artModel,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(artShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.14f), artShape),
                    )
                    if (style == PlayerLayoutStyle.ARC) {
                        val progress = shown().coerceIn(0f, 1f)
                        Canvas(Modifier.fillMaxSize().padding(2.dp)) {
                            val strokeW = 3.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.18f),
                                startAngle = 25f,
                                sweepAngle = 130f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = 155f,
                                sweepAngle = -130f * progress,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (!compactPreview) {
                        PlaybackQualityLabel(song = song, isLoading = isLoading)
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compactPreview) 20.sp else 26.sp,
                            letterSpacing = (-0.6).sp,
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(enabled = !song.albumId.isNullOrBlank()) {
                            song.albumId?.let(onOpenAlbum)
                        },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (compactPreview) 14.sp else 16.sp,
                        ),
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (!compactPreview) {
                        PlayerScrubber(
                            shown = shown,
                            durationMs = durationMs,
                            loading = false,
                            mixing = false,
                            transitionWindow = null,
                            onScrub = onScrub,
                            onScrubFinished = onScrubFinished,
                        ) {}
                    } else {
                        CompactLinearProgress(shown = shown, durationMs = durationMs)
                    }
                }
                Spacer(Modifier.width(14.dp))
                // Vertical right control column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (signedIn || song.localUri != null) {
                        StyleGlyphButton(
                            icon = if (liked) MoonwaveIcons.StarFilled else MoonwaveIcons.Star,
                            active = liked,
                            onClick = {
                                haptics.play(if (liked) Haptic.ToggleOff else Haptic.ToggleOn)
                                onToggleLike()
                            },
                        )
                    }
                    StyleGlyphButton(
                        icon = Icons.Rounded.SkipPrevious,
                        enabled = previousEnabled,
                        onClick = {
                            haptics.play(Haptic.SkipPrevious)
                            onPrevious()
                        },
                    )
                    StylePlayCircle(
                        isPlaying = isPlaying,
                        isLoading = isLoading,
                        size = if (compactPreview) 46.dp else 56.dp,
                        onClick = onPlayPause,
                    )
                    StyleGlyphButton(
                        icon = Icons.Rounded.SkipNext,
                        enabled = nextEnabled,
                        onClick = {
                            haptics.play(Haptic.SkipNext)
                            onNext()
                        },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (!compactPreview) {
                PlayerActionRow(
                    lyricsOpen = false,
                    queueOpen = false,
                    shuffleEnabled = shuffleEnabled,
                    repeatMode = repeatMode,
                    autoplayEnabled = autoplayEnabled,
                    onToggleLyrics = onOpenLyrics,
                    onToggleQueue = onOpenQueue,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onToggleAutoplay = onToggleAutoplay,
                    onOpenOutput = onOpenOutput,
                    onListenTogether = onListenTogether,
                    onOpenListenTogetherMembers = onOpenListenTogetherMembers,
                )
                Spacer(Modifier.height(14.dp))
            }
        }
        return
    }

    // Centered / FullBleed / Card / Disc / M3 Expressive / Vista / Immersive layouts
    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (style == PlayerLayoutStyle.FULL_BLEED) Modifier else Modifier.padding(horizontal = paddingH)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if ((style == PlayerLayoutStyle.VISTA || style == PlayerLayoutStyle.IMMERSIVE) && !compactPreview) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    PlaybackQualityLabel(song = song, isLoading = isLoading)
                }
            }
        }

        // Artwork hero region
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val isFullBleed = style == PlayerLayoutStyle.FULL_BLEED
            val artMod = if (isFullBleed) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxWidth(if (style == PlayerLayoutStyle.CARD) 0.86f else 0.84f)
                    .aspectRatio(1f)
            }
            Box(
                modifier = artMod
                    .then(
                        if (style == PlayerLayoutStyle.CARD) {
                            Modifier
                                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                                .padding(8.dp)
                        } else if (style == PlayerLayoutStyle.IMMERSIVE) {
                            Modifier.shadow(28.dp, artShape, clip = false)
                        } else Modifier,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = artModel,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (style == PlayerLayoutStyle.DISC) {
                                rotationZ = discRotation
                            }
                        }
                        .clip(artShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .then(
                            if (style.isM3Expressive || style == PlayerLayoutStyle.VISTA) {
                                Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), artShape)
                            } else Modifier,
                        ),
                )
                if (style == PlayerLayoutStyle.DISC) {
                    // Center spindle hole for vinyl Disc style
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                    )
                }
                if (isFullBleed) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.55f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.86f),
                                ),
                            ),
                    )
                }
            }
        }

        // Metadata + controls block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (style == PlayerLayoutStyle.FULL_BLEED) Modifier.padding(horizontal = paddingH) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    MarqueeText(
                        text = song.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactPreview) 17.sp else 21.sp,
                        ),
                        color = Color.White,
                        enabled = !compactPreview,
                        leading = if (song.isExplicit == true) {
                            { ExplicitBadge(color = Color.White.copy(alpha = 0.65f)) }
                        } else null,
                        modifier = Modifier.clickable(enabled = !song.albumId.isNullOrBlank()) {
                            song.albumId?.let(onOpenAlbum)
                        },
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = if (compactPreview) 13.sp else 16.sp,
                        ),
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable {
                            onOpenArtist(song.artistId, song.artist)
                        },
                    )
                }
                if (signedIn || song.localUri != null) {
                    Spacer(Modifier.width(8.dp))
                    StyleGlyphButton(
                        icon = if (liked) MoonwaveIcons.StarFilled else MoonwaveIcons.Star,
                        active = liked,
                        onClick = {
                            haptics.play(if (liked) Haptic.ToggleOff else Haptic.ToggleOn)
                            onToggleLike()
                        },
                    )
                }
                if (!compactPreview) {
                    Spacer(Modifier.width(6.dp))
                    StyleGlyphButton(
                        icon = Icons.Rounded.MoreVert,
                        onClick = onOpenMenu,
                    )
                }
            }

            if (!compactPreview && syncedLyricsEnabled && !hideLyricsPreview && lyricsPlayhead != null) {
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(26.dp), contentAlignment = Alignment.CenterStart) {
                    CurrentLyricStrip(
                        lines = displayedLyrics,
                        trackKey = song.videoId,
                        playhead = lyricsPlayhead,
                        isPlaying = isPlaying && position.advancing,
                        durationMs = durationMs,
                        lyricsUnavailable = lyricsUnavailable,
                        loadingText = lyricsLoadingText,
                        onClick = onOpenLyrics,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            if (!compactPreview) {
                PlayerScrubber(
                    shown = shown,
                    durationMs = durationMs,
                    loading = false,
                    mixing = false,
                    transitionWindow = null,
                    onScrub = onScrub,
                    onScrubFinished = onScrubFinished,
                ) {
                    if (style != PlayerLayoutStyle.VISTA && style != PlayerLayoutStyle.IMMERSIVE) {
                        PlaybackQualityLabel(
                            song = song,
                            isLoading = isLoading,
                            modifier = Modifier.align(Alignment.Center).padding(horizontal = 8.dp),
                        )
                    }
                }
            } else {
                CompactLinearProgress(shown = shown, durationMs = durationMs)
            }

            Spacer(Modifier.height(if (compactPreview) 10.dp else 14.dp))

            // Transport controls: M3 expressive styles use pill-morph play button
            if (style.isM3Expressive || style == PlayerLayoutStyle.CAPSULE) {
                val playShapeRadius by animateDpAsState(
                    targetValue = if (isPlaying) 18.dp else 32.dp,
                    animationSpec = tween(220),
                    label = "m3PlayMorph",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compactPreview) 40.dp else 48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(enabled = previousEnabled) {
                                haptics.play(Haptic.SkipPrevious)
                                onPrevious()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(Res.string.widget_previous),
                            tint = Color.White.copy(alpha = if (previousEnabled) 1f else 0.35f),
                            modifier = Modifier.size(if (compactPreview) 22.dp else 26.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(if (compactPreview) 66.dp else 88.dp)
                            .height(if (compactPreview) 46.dp else 60.dp)
                            .clip(RoundedCornerShape(playShapeRadius))
                            .background(Color.White)
                            .clickable {
                                haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                onPlayPause()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.Black,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                                tint = Color.Black,
                                modifier = Modifier.size(if (compactPreview) 28.dp else 34.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(if (compactPreview) 40.dp else 48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(enabled = nextEnabled) {
                                haptics.play(Haptic.SkipNext)
                                onNext()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            contentDescription = stringResource(Res.string.widget_next),
                            tint = Color.White.copy(alpha = if (nextEnabled) 1f else 0.35f),
                            modifier = Modifier.size(if (compactPreview) 22.dp else 26.dp),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StyleGlyphButton(
                        icon = Icons.Rounded.SkipPrevious,
                        enabled = previousEnabled,
                        size = if (compactPreview) 40.dp else 48.dp,
                        onClick = {
                            haptics.play(Haptic.SkipPrevious)
                            onPrevious()
                        },
                    )
                    StylePlayCircle(
                        isPlaying = isPlaying,
                        isLoading = isLoading,
                        size = if (compactPreview) 50.dp else 66.dp,
                        onClick = {
                            haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                            onPlayPause()
                        },
                    )
                    StyleGlyphButton(
                        icon = Icons.Rounded.SkipNext,
                        enabled = nextEnabled,
                        size = if (compactPreview) 40.dp else 48.dp,
                        onClick = {
                            haptics.play(Haptic.SkipNext)
                            onNext()
                        },
                    )
                }
            }

            if (!compactPreview) {
                if (!hideVolumeBar) {
                    Spacer(Modifier.height(12.dp))
                    VolumeRow(
                        value = volumeLevel,
                        onValueChange = onVolumeChange,
                        onValueChangeFinished = onVolumeChangeFinished,
                    )
                }
                Spacer(Modifier.height(10.dp))
                PlayerActionRow(
                    lyricsOpen = false,
                    queueOpen = false,
                    shuffleEnabled = shuffleEnabled,
                    repeatMode = repeatMode,
                    autoplayEnabled = autoplayEnabled,
                    onToggleLyrics = onOpenLyrics,
                    onToggleQueue = onOpenQueue,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onToggleAutoplay = onToggleAutoplay,
                    onOpenOutput = onOpenOutput,
                    onListenTogether = onListenTogether,
                    onOpenListenTogetherMembers = onOpenListenTogetherMembers,
                )
                Spacer(Modifier.height(14.dp))
                OutputCaption(
                    accountName = accountName,
                    onOpenOutput = onOpenOutput,
                    onOpenMembers = onOpenListenTogetherMembers,
                )
                Spacer(Modifier.height(14.dp))
            } else {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        MoonwaveIcons.LyricsQuote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp).clickable(onClick = onOpenLyrics),
                    )
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = null,
                        tint = if (shuffleEnabled) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(16.dp).clickable(onClick = onToggleShuffle),
                    )
                    Icon(
                        if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = null,
                        tint = if (repeatMode != 0) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(16.dp).clickable(onClick = onCycleRepeat),
                    )
                    Icon(
                        MoonwaveIcons.Queue,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp).clickable(onClick = onOpenQueue),
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

// ---- Full-Screen Interactive Player Style Gallery Overlay ----

@Composable
fun PlayerStyleGalleryOverlay(
    initialStyle: PlayerLayoutStyle,
    currentSong: Song?,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    likeStatus: LikeStatus,
    onToggleLike: () -> Unit,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onApply: (PlayerLayoutStyle) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val styles = remember { PlayerLayoutStyle.entries }
    val initialIndex = remember(initialStyle) { styles.indexOf(initialStyle).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialIndex) { styles.size }
    val currentStyle = styles[pagerState.currentPage]
    val haptics = rememberHaptics()
    val previewSong = remember(currentSong) {
        currentSong ?: Song(
            videoId = "preview",
            title = "MOONWAVE Audio",
            artist = "Select a track to control live playback",
            thumbnailUrl = null,
            durationText = "3:24",
            fromAutoplay = false,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0C))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header: Back · <Style Name> Style
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                )
            }
            Text(
                text = "${playerLayoutStyleLabel(currentStyle)} Style",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.size(40.dp))
        }

        Spacer(Modifier.height(16.dp))

        // Live Interactive Pager of Player Style Cards
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 42.dp),
            pageSpacing = 14.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            val pageStyle = styles[page]
            val selected = page == pagerState.currentPage
            val scale by animateFloatAsState(
                targetValue = if (selected) 1f else 0.92f,
                animationSpec = tween(220),
                label = "galleryScale",
            )
            val cardAlpha by animateFloatAsState(
                targetValue = if (selected) 1f else 0.62f,
                animationSpec = tween(220),
                label = "galleryAlpha",
            )
            val cardShape = RoundedCornerShape(28.dp)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = cardAlpha
                    }
                    .clip(cardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3E1919), Color(0xFF1A0D0E), Color(0xFF0E0E11)),
                        ),
                    )
                    .border(
                        width = if (pageStyle == initialStyle) 2.dp else 1.dp,
                        color = if (pageStyle == initialStyle) Color.White else Color.White.copy(alpha = 0.16f),
                        shape = cardShape,
                    ),
            ) {
                StyledPortraitPlayerBody(
                    style = pageStyle,
                    song = previewSong,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    position = position,
                    durationMs = durationMs,
                    shown = {
                        if (durationMs > 0L) (position.positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0.35f
                    },
                    onScrub = onSeekFraction,
                    onScrubFinished = {},
                    onPrevious = onPrevious,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    hasPrevious = currentSong != null,
                    hasNext = currentSong != null,
                    pastRestartPoint = position.positionMs > 3000L,
                    controlsLocked = currentSong == null,
                    repeatMode = repeatMode,
                    shuffleEnabled = shuffleEnabled,
                    autoplayEnabled = false,
                    likeStatus = likeStatus,
                    signedIn = true,
                    accountName = null,
                    hideVolumeBar = true,
                    hideLyricsPreview = true,
                    syncedLyricsEnabled = false,
                    displayedLyrics = emptyList(),
                    lyricsUnavailable = true,
                    lyricsLoadingText = "",
                    lyricsPlayhead = null,
                    volumeLevel = { 1f },
                    onVolumeChange = {},
                    onVolumeChangeFinished = {},
                    onToggleLike = onToggleLike,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onToggleAutoplay = {},
                    onOpenLyrics = onOpenLyrics,
                    onOpenQueue = onOpenQueue,
                    onOpenMenu = {},
                    onOpenOutput = {},
                    onListenTogether = {},
                    onOpenListenTogetherMembers = {},
                    onOpenAlbum = {},
                    onOpenArtist = { _, _ -> },
                    reduceAnimation = false,
                    compactPreview = true,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Dots indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            styles.forEachIndexed { idx, _ ->
                val isCurrent = idx == pagerState.currentPage
                val dotW by animateDpAsState(
                    targetValue = if (isCurrent) 16.dp else 6.dp,
                    animationSpec = tween(200),
                    label = "dotW",
                )
                Box(
                    modifier = Modifier
                        .width(dotW)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (isCurrent) Color.White else Color.White.copy(alpha = 0.25f)),
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Prominent Save / Apply pill button
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White)
                .clickable {
                    haptics.play(Haptic.Select)
                    onApply(currentStyle)
                }
                .padding(horizontal = 28.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Save",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.Black,
            )
        }
    }
}

// ---- Helper Composable Primitives ----

@Composable
private fun rememberDiscRotation(spinning: Boolean): androidx.compose.runtime.State<Float> {
    val angle = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(spinning) {
        if (!spinning) return@LaunchedEffect
        var last = androidx.compose.runtime.withFrameNanos { it }
        while (spinning) {
            val now = androidx.compose.runtime.withFrameNanos { it }
            val dtSec = (now - last) / 1_000_000_000f
            last = now
            angle.floatValue = (angle.floatValue + dtSec * 24f) % 360f
        }
    }
    return angle
}

@Composable
private fun StylePlayCircle(
    isPlaying: Boolean,
    isLoading: Boolean,
    size: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.Black,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(size * 0.44f),
            )
        } else {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.Black,
                modifier = Modifier.size(size * 0.56f),
            )
        }
    }
}

@Composable
private fun StyleGlyphButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    active: Boolean = false,
    size: Dp = 42.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (active) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = if (enabled) 1f else 0.35f),
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
private fun CompactLinearProgress(
    shown: () -> Float,
    durationMs: Long,
) {
    val p = shown().coerceIn(0f, 1f)
    Column(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(p)
                    .background(Color.White),
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = formatCompactMs((p * durationMs).toLong()),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
            )
            Text(
                text = formatCompactMs(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
            )
        }
    }
}

private fun formatCompactMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "$min:${sec.toString().padStart(2, '0')}"
}
