package com.music.bitchord.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.music.bitchord.data.canvas.CanvasArtwork
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.TopPick
import com.music.bitchord.data.model.TopPickKind
import com.music.bitchord.data.model.TopPickMood
import com.music.bitchord.data.model.UserPlaylist
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.*
import com.music.bitchord.ui.AppUi
import com.music.bitchord.ui.components.ShimmerBox
import com.music.bitchord.ui.components.contextClick
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.player.CanvasArtworkPlayer
import com.music.bitchord.ui.player.MeshGradientBackground
import com.music.bitchord.ui.player.MeshPalette
import com.music.bitchord.ui.player.rememberArtworkColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** Hero occupies 60% of portrait height (527/874 in the reference layout). */
private const val HERO_HEIGHT_FRACTION = 0.60f
private const val HERO_LANDSCAPE_HEIGHT_FRACTION = 0.80f

/** First shelf tucks slightly into the hero's pure-background bottom edge. */
private val HERO_SECTION_TUCK = 7.dp

private val HeroSlideEasing = CubicBezierEasing(0.32f, 0f, 0.15f, 1f)
private const val HERO_SLIDE_MILLIS = 1150
private const val HERO_ADVANCE_MILLIS = 5500L
private const val HERO_STILL_FROM = 0.08f

private val HeroPillContent = Color(0xFF2F2F2F)
private val HeroPillFill = Color.White.copy(alpha = 0.64f)
private val HeroLabelColor = Color.White.copy(alpha = 0.69f)
private const val HeroDim = 0.36f

private const val PAGE_MEDIA_TRAVEL = 0.18f
private const val PAGE_TEXT_TRAVEL = 0.42f
private const val PAGE_WIPE_FEATHER = 0.55f
private const val PAGE_WIPE_TRAIL = 0.25f
private const val PAGE_WIPE_CURVE_REACH = 0.6f
private const val PAGE_WIPE_FLAT = 0.04f
private const val PAGE_WIPE_SETTLED = 0.001f
private const val PAGE_WIPE_HIDDEN = 0.999f

private const val COVER_ZOOM = 0.18f
private const val COVER_FADE_FROM = 0.20f
private const val COVER_FADE_TO = 0.88f
private const val COVER_DIM = 0.22f
private const val COVER_FOLLOW = 0.18f

private val FeatherEase = floatArrayOf(0f, 0.104f, 0.352f, 0.648f, 0.896f, 1f)

/** Computes the full-bleed hero height for a given viewport size. */
fun heroHeightFor(viewportWidth: Dp, viewportHeight: Dp): Dp {
    val fraction = if (viewportWidth > viewportHeight && viewportWidth > 600.dp) {
        HERO_LANDSCAPE_HEIGHT_FRACTION
    } else {
        HERO_HEIGHT_FRACTION
    }
    return (viewportHeight * fraction).coerceIn(360.dp, 560.dp)
}

internal sealed interface HeroSlide {
    val key: String
    val artworkUrl: String?

    @Immutable
    data class Continue(
        val song: Song,
        val isActiveSession: Boolean,
    ) : HeroSlide {
        override val key: String = "continue:${song.videoId}"
        override val artworkUrl: String? = song.thumbnailUrl
    }

    @Immutable
    data class Replay(
        val badge: ReplayYearBadge,
    ) : HeroSlide {
        override val key: String = "replay:${badge.year}"
        override val artworkUrl: String? = badge.artworkUrl
    }

    @Immutable
    data class Gacha(
        val pool: List<Song>,
    ) : HeroSlide {
        override val key: String = "gacha"
        override val artworkUrl: String? = pool.firstOrNull()?.thumbnailUrl
    }

    @Immutable
    data class TopPickSlide(
        val pick: TopPick,
    ) : HeroSlide {
        override val key: String = "pick:${pick.kind}:${pick.browseId ?: pick.watch?.playlistId ?: pick.title}"
        override val artworkUrl: String? = pick.images.firstOrNull()
    }

    @Immutable
    data class ShelfPick(
        val item: ShelfItem,
        val shelfTitle: String,
        val reasonType: ReasonType,
    ) : HeroSlide {
        enum class ReasonType { YOU_MAY_LIKE, BECAUSE_YOU_LIKE, FROM_PLAYLISTS }

        override val key: String = "shelf:${item.videoId ?: item.browseId ?: item.title}"
        override val artworkUrl: String? = item.thumbnailUrl
    }
}

/**
 * Builds the ordered hero slides matching the reference carousel:
 * Continue -> Replay (when active) -> Gacha (when >= 4 seeded tracks) ->
 * interleaved Top Picks & shelf recommendations -> user playlists.
 */
internal fun buildHeroSlides(
    continueSong: Song?,
    isCurrentSessionSong: Boolean,
    replayYear: ReplayYearBadge?,
    gachaPool: List<Song>,
    topPicks: List<TopPick>,
    shelves: List<HomeShelf>,
    userPlaylists: List<UserPlaylist>,
): List<HeroSlide> = buildList {
    if (continueSong != null && !continueSong.thumbnailUrl.isNullOrBlank()) {
        add(HeroSlide.Continue(continueSong, isActiveSession = isCurrentSessionSong))
    }
    if (replayYear != null) {
        add(HeroSlide.Replay(replayYear))
    }
    if (gachaPool.size >= GACHA_MIN_POOL) {
        add(HeroSlide.Gacha(gachaPool))
    }

    val seenIds = HashSet<String>()
    continueSong?.videoId?.let(seenIds::add)

    val pickSlides = topPicks.mapNotNull { pick ->
        val id = pick.browseId ?: pick.watch?.playlistId
        if (id != null && !seenIds.add(id)) return@mapNotNull null
        HeroSlide.TopPickSlide(pick)
    }

    val shelfSlides = buildList {
        shelves.forEach { shelf ->
            val candidate = shelf.items.firstOrNull { item ->
                val id = item.videoId ?: item.browseId
                !item.thumbnailUrl.isNullOrBlank() && (id == null || seenIds.add(id))
            } ?: return@forEach
            val reason = if (shelf.title.contains("like", ignoreCase = true) ||
                shelf.title.contains("similar", ignoreCase = true)
            ) {
                HeroSlide.ShelfPick.ReasonType.BECAUSE_YOU_LIKE
            } else {
                HeroSlide.ShelfPick.ReasonType.YOU_MAY_LIKE
            }
            add(HeroSlide.ShelfPick(candidate, shelf.title, reason))
        }
    }.take(4)

    for (i in 0 until maxOf(pickSlides.size, shelfSlides.size)) {
        pickSlides.getOrNull(i)?.let(::add)
        shelfSlides.getOrNull(i)?.let(::add)
    }

    userPlaylists
        .filter { !it.thumbnailUrl.isNullOrBlank() && seenIds.add(it.browseId) }
        .take(2)
        .forEach { playlist ->
            add(
                HeroSlide.ShelfPick(
                    item = ShelfItem(
                        title = playlist.title,
                        subtitle = playlist.subtitle,
                        thumbnailUrl = playlist.thumbnailUrl,
                        videoId = null,
                        browseId = playlist.browseId,
                    ),
                    shelfTitle = playlist.title,
                    reasonType = HeroSlide.ShelfPick.ReasonType.FROM_PLAYLISTS,
                ),
            )
        }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeHeroCarousel(
    slides: List<HeroSlide>,
    heroHeight: Dp,
    listenerName: String?,
    currentSong: Song?,
    isPlaying: Boolean,
    scrollProgress: () -> Float,
    onPlaySong: (Song, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onTopPickClick: (TopPick, String) -> Unit,
    onTopPickLongPress: ((TopPick) -> Unit)?,
    onShelfItemClick: (ShelfItem, String) -> Unit,
    onShelfItemLongPress: ((ShelfItem) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (slides.isEmpty()) return

    val context = LocalPlatformContext.current
    val scope = rememberCoroutineScope()
    val gachaState = remember { GachaState() }

    val gachaPool = remember(slides) {
        slides.filterIsInstance<HeroSlide.Gacha>().firstOrNull()?.pool.orEmpty()
    }
    LaunchedEffect(gachaPool) {
        if (gachaState.phase != GachaPhase.Idle) return@LaunchedEffect
        val available = gachaPool.distinctBy { it.videoId }
        if (gachaState.candidates.isEmpty() ||
            (gachaState.candidates.size < GACHA_CANDIDATES && available.size > gachaState.candidates.size)
        ) {
            gachaState.candidates = available.shuffled().take(GACHA_CANDIDATES)
        }
    }

    val singleSlide = slides.size == 1
    val initialPage = remember(slides.size) {
        if (singleSlide) 0 else (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % slides.size)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { if (singleSlide) 1 else Int.MAX_VALUE },
    )

    val haptic = LocalHapticFeedback.current
    LaunchedEffect(gachaState) {
        snapshotFlow { gachaState.reel.value.roundToInt() }
            .collect {
                if (gachaState.phase != GachaPhase.Rolling) return@collect
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                launch {
                    gachaState.pointerKick.snapTo(1f)
                    gachaState.pointerKick.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = 900f))
                }
            }
    }

    fun rollGacha() {
        if (gachaState.phase == GachaPhase.Rolling || gachaState.candidates.size < 2) return
        scope.launch {
            gachaState.phase = GachaPhase.Rolling
            try {
                gachaState.candidates = refreshHiddenCandidates(gachaState, gachaPool)
                val candidates = gachaState.candidates
                val count = candidates.size
                val winner = Random.nextInt(count)
                val duration = Random.nextInt(GACHA_MIN_ROLL_MILLIS, GACHA_MAX_ROLL_MILLIS + 1)
                val start = gachaState.reel.value.roundToInt()
                gachaState.reel.snapTo(start.toFloat())
                val spins = count * (2 + duration / 2500)
                val landing = start + spins + (winner - (start + spins)).mod(count)
                gachaState.reel.animateTo(landing.toFloat(), tween(duration, easing = GachaRollEasing))

                val won = candidates[winner]
                gachaState.result = won
                gachaState.phase = GachaPhase.Landed
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                launch {
                    gachaState.landPop.snapTo(1f)
                    gachaState.landPop.animateTo(1.1f, tween(120))
                    gachaState.landPop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 320f))
                }
                launch {
                    gachaState.burst.snapTo(0.001f)
                    gachaState.burst.animateTo(1f, tween(1100, easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f)))
                    gachaState.burst.snapTo(0f)
                }
                onPlaySong(won, "Gacha")
            } finally {
                if (gachaState.phase == GachaPhase.Rolling) gachaState.phase = GachaPhase.Idle
            }
        }
    }

    val latestRoll by rememberUpdatedState(::rollGacha)
    val onRoll = remember { { latestRoll() } }

    if (!singleSlide) {
        val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
        LaunchedEffect(pagerState, slides.size, isDragged, gachaState.phase) {
            if (isDragged) return@LaunchedEffect
            while (true) {
                val active = slides[pagerState.currentPage.mod(slides.size)]
                if (active is HeroSlide.Gacha && gachaState.phase != GachaPhase.Idle) return@LaunchedEffect
                delay(if (active is HeroSlide.Gacha) HERO_ADVANCE_MILLIS * 2 else HERO_ADVANCE_MILLIS)
                if (scrollProgress() > HERO_STILL_FROM) continue
                pagerState.animateScrollToPage(
                    pagerState.currentPage + 1,
                    animationSpec = tween(HERO_SLIDE_MILLIS, easing = HeroSlideEasing),
                )
            }
        }

        // Pre-warm the next slide's full-resolution cover so swipes stay instant.
        LaunchedEffect(pagerState.currentPage, slides) {
            val nextUrl = slides[(pagerState.currentPage + 1).mod(slides.size)].artworkUrl ?: return@LaunchedEffect
            SingletonImageLoader.get(context).enqueue(
                ImageRequest.Builder(context).data(nextUrl.artworkAt(HEADER_ART_PX)).build(),
            )
        }
    }

    var userSwipe by remember { mutableStateOf(false) }
    val dragging by pagerState.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(dragging) { if (dragging) userSwipe = true }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress }.collect { if (!it) userSwipe = false }
    }
    val wipeCurve by animateFloatAsState(if (userSwipe) 1f else 0f, tween(260), label = "heroWipeCurve")

    ScrollAwayCover(
        progress = scrollProgress,
        follow = COVER_FOLLOW,
        softFrom = HERO_STILL_FROM,
        modifier = modifier
            .heroTuck()
            .fillMaxWidth()
            .height(heroHeight),
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !singleSlide && gachaState.phase != GachaPhase.Rolling,
            pageSize = PageSize.Fill,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val slide = slides[page.mod(slides.size)]
            val pageOffset = { (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction }
            when (slide) {
                is HeroSlide.Replay -> ReplayHeroPage(
                    badge = slide.badge,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                )
                is HeroSlide.Gacha -> GachaHeroPage(
                    state = gachaState,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    isResultPlaying = isPlaying && gachaState.result != null && currentSong?.videoId == gachaState.result?.videoId,
                    onRoll = onRoll,
                )
                is HeroSlide.Continue -> ContinueHeroPage(
                    slide = slide,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    isThisPlaying = isPlaying && currentSong?.videoId == slide.song.videoId,
                    isPagerMoving = { pagerState.isScrollInProgress },
                    scrollProgress = scrollProgress,
                    onPillClick = {
                        if (currentSong?.videoId == slide.song.videoId) {
                            onTogglePlayPause()
                        } else {
                            onPlaySong(slide.song, "Continue")
                        }
                    },
                )
                is HeroSlide.TopPickSlide -> TopPickHeroPage(
                    pick = slide.pick,
                    listenerName = listenerName,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    isPagerMoving = { pagerState.isScrollInProgress },
                    scrollProgress = scrollProgress,
                    onClick = { title -> onTopPickClick(slide.pick, title) },
                    onLongPress = onTopPickLongPress?.let { { it(slide.pick) } },
                )
                is HeroSlide.ShelfPick -> ShelfPickHeroPage(
                    slide = slide,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    isThisPlaying = isPlaying && slide.item.videoId != null && currentSong?.videoId == slide.item.videoId,
                    isPagerMoving = { pagerState.isScrollInProgress },
                    scrollProgress = scrollProgress,
                    onClick = {
                        if (slide.item.videoId != null && currentSong?.videoId == slide.item.videoId) {
                            onTogglePlayPause()
                        } else {
                            onShelfItemClick(slide.item, slide.shelfTitle)
                        }
                    },
                    onLongPress = onShelfItemLongPress?.let { { it(slide.item) } },
                )
            }
        }
    }
}

@Composable
private fun ContinueHeroPage(
    slide: HeroSlide.Continue,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    isThisPlaying: Boolean,
    isPagerMoving: () -> Boolean,
    scrollProgress: () -> Float,
    onPillClick: () -> Unit,
) {
    val labelText = stringResource(
        when {
            isThisPlaying -> Res.string.now_playing
            slide.isActiveSession -> Res.string.hero_continue
            else -> Res.string.hero_recently_played
        },
    )
    val title = if (slide.song.artist.isNotBlank()) "${slide.song.title} - ${slide.song.artist}" else slide.song.title
    StandardHeroPage(
        artworkUrl = slide.song.thumbnailUrl,
        motionLookup = MotionLookup.Song(slide.song.albumName ?: slide.song.title, slide.song.artist),
        paletteSeed = slide.song.videoId,
        label = HeroLabel(labelText),
        title = title,
        pill = if (isThisPlaying) HeroPillKind.Pause else HeroPillKind.Play,
        pageOffset = pageOffset,
        wipeCurve = wipeCurve,
        isPagerMoving = isPagerMoving,
        scrollProgress = scrollProgress,
        onClick = onPillClick,
        onLongPress = null,
    )
}

@Composable
private fun TopPickHeroPage(
    pick: TopPick,
    listenerName: String?,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    isPagerMoving: () -> Boolean,
    scrollProgress: () -> Float,
    onClick: (String) -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val copy = heroTextForPick(pick, listenerName)
    val displayTitle = if (copy.subtitle.isNotBlank()) "${copy.title} - ${copy.subtitle}" else copy.title
    val motionLookup = when (pick.kind) {
        TopPickKind.LATEST_RELEASE -> MotionLookup.Song(pick.title, pick.artistName.orEmpty())
        TopPickKind.ARTIST_AND_SIMILAR, TopPickKind.FEATURED_ARTIST ->
            pick.artistBrowseId?.let { MotionLookup.Artist(it, pick.artistName.orEmpty()) }
        else -> null
    }
    StandardHeroPage(
        artworkUrl = pick.images.firstOrNull(),
        motionLookup = motionLookup,
        paletteSeed = pick.title.ifEmpty { pick.kind.name },
        fallbackPalette = rememberPickPalette(pick),
        label = HeroLabel(copy.label),
        title = displayTitle,
        pill = if (pick.kind == TopPickKind.LATEST_RELEASE) HeroPillKind.View else HeroPillKind.Play,
        pageOffset = pageOffset,
        wipeCurve = wipeCurve,
        isPagerMoving = isPagerMoving,
        scrollProgress = scrollProgress,
        onClick = { onClick(copy.title) },
        onLongPress = onLongPress,
    )
}

@Composable
private fun ShelfPickHeroPage(
    slide: HeroSlide.ShelfPick,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    isThisPlaying: Boolean,
    isPagerMoving: () -> Boolean,
    scrollProgress: () -> Float,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val reasonText = stringResource(
        when (slide.reasonType) {
            HeroSlide.ShelfPick.ReasonType.BECAUSE_YOU_LIKE -> Res.string.hero_because_you_like
            HeroSlide.ShelfPick.ReasonType.FROM_PLAYLISTS -> Res.string.hero_from_playlists
            HeroSlide.ShelfPick.ReasonType.YOU_MAY_LIKE -> Res.string.hero_you_may_like
        },
    )
    val displayTitle = if (slide.item.subtitle.isNotBlank() && slide.item.videoId != null) {
        "${slide.item.title} - ${slide.item.subtitle}"
    } else {
        slide.item.title
    }
    val opensPage = slide.item.videoId == null
    StandardHeroPage(
        artworkUrl = slide.item.thumbnailUrl,
        motionLookup = null,
        paletteSeed = slide.key,
        label = HeroLabel(if (isThisPlaying) stringResource(Res.string.now_playing) else reasonText),
        title = displayTitle,
        pill = when {
            opensPage -> HeroPillKind.View
            isThisPlaying -> HeroPillKind.Pause
            else -> HeroPillKind.Play
        },
        pageOffset = pageOffset,
        wipeCurve = wipeCurve,
        isPagerMoving = isPagerMoving,
        scrollProgress = scrollProgress,
        onClick = onClick,
        onLongPress = onLongPress,
    )
}

private sealed interface MotionLookup {
    data class Song(val album: String, val artist: String) : MotionLookup
    data class Artist(val browseId: String, val artistName: String) : MotionLookup
}

@Composable
private fun StandardHeroPage(
    artworkUrl: String?,
    motionLookup: MotionLookup?,
    paletteSeed: String,
    fallbackPalette: MeshPalette? = null,
    label: HeroLabel,
    title: String,
    pill: HeroPillKind,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    isPagerMoving: () -> Boolean,
    scrollProgress: () -> Float,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val motionAllowed = LocalArtworkMotion.current
    val imagesAllowed = LocalArtworkImages.current
    var canvasArtwork by remember(motionLookup) { mutableStateOf<CanvasArtwork?>(null) }

    LaunchedEffect(motionLookup, motionAllowed) {
        if (!motionAllowed || motionLookup == null) {
            canvasArtwork = null
            return@LaunchedEffect
        }
        canvasArtwork = when (motionLookup) {
            is MotionLookup.Song -> if (motionLookup.album.isNotBlank() && motionLookup.artist.isNotBlank()) {
                AppUi.host.releaseMotion(motionLookup.album, motionLookup.artist)
            } else null
            is MotionLookup.Artist -> if (motionLookup.artistName.isNotBlank()) {
                AppUi.host.artistMotion(motionLookup.browseId, motionLookup.artistName)
            } else null
        }
    }

    val heroAtRest by remember { derivedStateOf { scrollProgress() < HERO_STILL_FROM } }
    val context = LocalPlatformContext.current
    val imageRequest = remember(artworkUrl, context) {
        artworkUrl?.let {
            ImageRequest.Builder(context)
                .data(it.artworkAt(HEADER_ART_PX))
                .crossfade(300)
                .build()
        }
    }

    PageWipe(pageOffset = pageOffset, curve = wipeCurve) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pageMediaDrift(pageOffset)
                .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
                .contextClick(onLongPress),
        ) {
            if (imageRequest != null && imagesAllowed) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                MeshGradientBackground(
                    palette = fallbackPalette ?: MeshPalette(listOf(Color(0xFF141824), Color(0xFF2B224B), Color(0xFF6A489C))),
                    trackKey = paletteSeed,
                    continuous = false,
                    blurRadius = 36.dp,
                )
            }

            canvasArtwork?.let { canvas ->
                if (motionAllowed) {
                    CanvasArtworkPlayer(
                        canvas = canvas,
                        isPlaying = heroAtRest && !isPagerMoving() && abs(pageOffset()) < 0.2f,
                        modifier = Modifier.fillMaxSize(),
                        pausedForTransition = !motionAllowed || !heroAtRest || isPagerMoving(),
                    )
                }
            }
        }

        HeroScrims()

        Box(
            modifier = Modifier
                .matchParentSize()
                .pageTextDrift(pageOffset),
        ) {
            HeroTextBlock(
                label = label,
                title = title,
                pill = pill,
                onPillClick = onClick,
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    }
}

// ---- Yearly Replay / Rewrap Hero Card ---------------------------------------------------------

private val RewrapHeroPalette = MeshPalette(
    listOf(
        Color(0xFF12191C),
        Color(0xFF2E6168),
        Color(0xFFD69A62),
        Color(0xFF6A4630),
        Color(0xFF9FD6DC),
    ),
)

private val RewrapYearBrush = Brush.linearGradient(
    listOf(Color(0xFFA9E1E6).copy(alpha = 0.92f), Color(0xFFE6B07A).copy(alpha = 0.78f)),
)

private val StairSteps = arrayOf(
    floatArrayOf(0.88f, 0.22f),
    floatArrayOf(0.73f, 0.33f),
    floatArrayOf(0.54f, 0.45f),
    floatArrayOf(0.37f, 0.58f),
)

@Composable
private fun ReplayHeroPage(
    badge: ReplayYearBadge,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
) {
    val motion = LocalArtworkMotion.current
    val clock = rememberHeroClock(running = { motion && abs(pageOffset()) < 0.99f })

    PageWipe(pageOffset = pageOffset, curve = wipeCurve) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(interactionSource = null, indication = null, onClick = badge.onOpen)
                .pageMediaDrift(pageOffset),
        ) {
            ReplayHeroArt(year = badge.year, covers = badge.covers, seconds = clock)
        }

        HeroScrims()

        Box(
            modifier = Modifier
                .matchParentSize()
                .pageTextDrift(pageOffset),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = HOME_CONTENT_INSET, end = HOME_CONTENT_INSET, bottom = 58.dp),
            ) {
                Text(
                    text = stringResource(Res.string.hero_yearly_rewrap),
                    style = HeroTitleStyle,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(11.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    HeroPill(kind = HeroPillKind.View, onClick = badge.onOpen)
                    badge.onShare?.let { onShare ->
                        HeroPill(kind = HeroPillKind.Share, onClick = onShare)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplayHeroArt(
    year: Int,
    covers: List<String>,
    seconds: () -> Float,
) {
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        val yearStyle = remember(w) {
            TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = with(density) { (w * 0.78f).toSp() },
                letterSpacing = (-0.06).em,
                brush = RewrapYearBrush,
            )
        }
        MeshGradientBackground(
            palette = RewrapHeroPalette,
            trackKey = "replay:$year",
            continuous = false,
            blurRadius = 38.dp,
            modifier = Modifier.fillMaxSize(),
        )
        BasicText(
            text = (year % 100).toString().padStart(2, '0'),
            style = yearStyle,
            softWrap = false,
            overflow = TextOverflow.Visible,
            modifier = Modifier
                .offset(x = -w * 0.06f, y = h * 0.25f - w * 0.2f)
                .graphicsLayer {
                    val t = seconds()
                    translationX = sin(t * 0.22f) * 6.dp.toPx()
                },
        )
        if (covers.isNotEmpty()) {
            val stair = w * 0.58f
            val shape = remember(stair) { RoundedCornerShape(stair * 0.12f) }
            val blank = remember { ColorPainter(Color(0xFFD9D9D9)) }
            StairSteps.forEachIndexed { k, step ->
                val url = covers[k % covers.size]
                AsyncImage(
                    model = url.artworkAt(HEADER_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    placeholder = blank,
                    error = blank,
                    fallback = blank,
                    modifier = Modifier
                        .offset(x = w * step[0], y = h * step[1])
                        .requiredSize(stair)
                        .graphicsLayer {
                            val t = seconds()
                            translationY = sin(t * 0.6f + k * 1.1f) * 3.dp.toPx()
                        }
                        .clip(shape),
                )
            }
        }
    }
}

// ---- Gacha Hero Card --------------------------------------------------------------------------

private const val GACHA_CANDIDATES = 10
private const val GACHA_MIN_POOL = 4
private const val GACHA_MIN_ROLL_MILLIS = 3500
private const val GACHA_MAX_ROLL_MILLIS = 7800
private const val GACHA_DESIGN_HEIGHT = 527f
private const val GACHA_ITEM_SIZE = 187f
private const val GACHA_FOCUS_SIZE = 221f
private const val GACHA_PITCH = 207f
private const val GACHA_FOCUS_GAP = 17f
private const val GACHA_CENTER_Y = 230.5f
private const val GACHA_OVERHANG = 28f
private const val GACHA_CORNER_RADIUS = 25f
private const val GACHA_POINTER_X = 120f
private const val GACHA_POINTER_Y = 236f
private const val GACHA_POINTER_SIZE = 54f

private val GachaRollEasing = CubicBezierEasing(0.15f, 0.45f, 0.2f, 1f)
private val GachaPointerColor = Color(0xFFF0908D)
private val GachaPipColor = Color(0xFF3C3C3C)

private enum class GachaPhase { Idle, Rolling, Landed }

@Stable
private class GachaState {
    var candidates by mutableStateOf<List<Song>>(emptyList())
    var phase by mutableStateOf(GachaPhase.Idle)
    var result by mutableStateOf<Song?>(null)
    val reel = Animatable(0f)
    val pointerKick = Animatable(0f)
    val landPop = Animatable(1f)
    val burst = Animatable(0f)
}

private fun refreshHiddenCandidates(state: GachaState, pool: List<Song>): List<Song> {
    val current = state.candidates
    if (current.isEmpty()) return pool.distinctBy { it.videoId }.shuffled().take(GACHA_CANDIDATES)
    val spare = pool
        .distinctBy { it.videoId }
        .filter { song -> current.none { it.videoId == song.videoId } }
        .shuffled()
        .iterator()
    val reel = state.reel.value
    return current.mapIndexed { index, song ->
        if (abs(reelDistance(index, reel, current.size)) > 2.5f && spare.hasNext()) spare.next() else song
    }
}

private fun reelDistance(index: Int, reel: Float, count: Int): Float {
    if (count == 0) return 0f
    var d = (reel - index) % count
    if (d < -count / 2f) d += count
    if (d >= count / 2f) d -= count
    return d
}

@Composable
private fun GachaHeroPage(
    state: GachaState,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    isResultPlaying: Boolean,
    onRoll: () -> Unit,
) {
    val rolling = state.phase == GachaPhase.Rolling
    val result = state.result
    val candidates = state.candidates
    val count = candidates.size

    val centerIndex = if (count > 0) state.reel.value.roundToInt().mod(count) else 0
    val centerUrl = candidates.getOrNull(centerIndex)?.thumbnailUrl
    val artworkColors = rememberArtworkColors(centerUrl)
    val meshPalette = remember(artworkColors.colors) {
        val raw = artworkColors.colors
        if (raw.size >= 2) {
            MeshPalette(raw.take(4))
        } else {
            MeshPalette(listOf(Color(0xFF282040), Color(0xFF7C82B4), Color(0xFFDEA0AC)))
        }
    }

    PageWipe(pageOffset = pageOffset, curve = wipeCurve) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pageMediaDrift(pageOffset),
        ) {
            val unit = maxHeight / GACHA_DESIGN_HEIGHT
            val focus = unit * GACHA_FOCUS_SIZE
            val coverShape = RoundedCornerShape(unit * GACHA_CORNER_RADIUS)
            val blankCover = remember { ColorPainter(Color.White) }

            MeshGradientBackground(
                palette = meshPalette,
                trackKey = centerUrl ?: "gacha",
                continuous = false,
                blurRadius = 40.dp,
                modifier = Modifier.fillMaxSize(),
            )

            candidates.forEachIndexed { index, song ->
                key(song.videoId) {
                    AsyncImage(
                        model = song.thumbnailUrl.artworkAt(HEADER_ART_PX),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        placeholder = blankCover,
                        error = blankCover,
                        fallback = blankCover,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = unit * GACHA_OVERHANG, y = unit * GACHA_CENTER_Y - focus / 2)
                            .size(focus)
                            .graphicsLayer {
                                val d = reelDistance(index, state.reel.value, count)
                                val near = (1f - abs(d)).coerceIn(0f, 1f)
                                val landed = if (near > 0.5f) state.landPop.value else 1f
                                val scale = (GACHA_ITEM_SIZE + (GACHA_FOCUS_SIZE - GACHA_ITEM_SIZE) * near) /
                                    GACHA_FOCUS_SIZE * landed
                                scaleX = scale
                                scaleY = scale
                                transformOrigin = TransformOrigin(1f, 0.5f)
                                val slots = d * GACHA_PITCH + GACHA_FOCUS_GAP * d.coerceIn(-1f, 1f)
                                translationY = slots * unit.toPx()
                                rotationX = (-d * 18f).coerceIn(-50f, 50f)
                                cameraDistance = 14f * density
                                alpha = (2.7f - abs(d)).coerceIn(0f, 1f)
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                                shape = coverShape
                                clip = true
                            },
                    )
                }
            }

            // Win ring burst around the winning cover.
            val burst = state.burst.value
            if (burst in 0.001f..0.999f) {
                Canvas(Modifier.fillMaxSize()) {
                    val overhangPx = (unit * GACHA_OVERHANG).toPx()
                    val focusPx = focus.toPx()
                    val cx = size.width + overhangPx - focusPx / 2f
                    val cy = (unit * GACHA_CENTER_Y).toPx()
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - burst) * 0.85f),
                        radius = focusPx * (0.55f + burst * 1.1f),
                        center = Offset(cx, cy),
                        style = Stroke(width = ((1f - burst) * 10f + 1f).dp.toPx()),
                    )
                }
            }

            HeroScrims()

            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = GachaPointerColor,
                modifier = Modifier
                    .offset(
                        x = unit * (GACHA_POINTER_X - GACHA_POINTER_SIZE / 2f),
                        y = unit * (GACHA_POINTER_Y - GACHA_POINTER_SIZE / 2f),
                    )
                    .size(unit * GACHA_POINTER_SIZE)
                    .graphicsLayer {
                        val kick = state.pointerKick.value
                        translationX = -kick * 7.dp.toPx()
                        rotationZ = -kick * 9f
                        val win = state.burst.value
                        val pop = if (win > 0f) 1f + 0.18f * sin(win * PI.toFloat()) else 1f
                        scaleX = pop
                        scaleY = pop
                    },
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = unit * GACHA_OVERHANG, y = unit * GACHA_CENTER_Y - focus / 2)
                    .size(focus)
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        enabled = !rolling,
                        onClick = onRoll,
                    ),
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .pageTextDrift(pageOffset),
        ) {
            val labelText = stringResource(
                when {
                    result == null || rolling -> Res.string.hero_gacha_here
                    isResultPlaying -> Res.string.now_playing
                    else -> Res.string.hero_you_got
                },
            )
            val titleText = if (result == null || rolling) {
                stringResource(Res.string.hero_random_plays)
            } else if (result.artist.isNotBlank()) {
                "${result.title} - ${result.artist}"
            } else {
                result.title
            }
            HeroTextBlock(
                label = HeroLabel(labelText),
                title = titleText,
                pill = if (rolling) HeroPillKind.Rolling else HeroPillKind.Roll,
                pillEnabled = !rolling,
                onPillClick = onRoll,
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    }
}

// ---- Shared Hero Chrome & Wipe Mechanics ------------------------------------------------------

@Immutable
private data class HeroLabel(
    val text: String,
    val coverUrl: String? = null,
    val subject: String? = null,
)

private val HeroLabelStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 19.sp,
    letterSpacing = (-0.03).em,
)

private val HeroTitleStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 28.sp,
    letterSpacing = (-0.03).em,
)

@Composable
private fun BoxScope.HeroScrims() {
    val bottomColor = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .matchParentSize()
            .drawWithCache {
                val topEnd = 0.463f
                val bottomStart = 0.533f
                val bottomEnd = 0.989f
                val scrim = Brush.verticalGradient(
                    0f to heroScrimBlack(0.84f),
                    0.475f * topEnd to heroScrimBlack(0.55f),
                    topEnd to heroScrimBlack(0f),
                    bottomStart to heroScrimBlack(0f),
                    bottomStart + 0.457f * (bottomEnd - bottomStart) to bottomColor.copy(alpha = 0.72f),
                    bottomEnd to bottomColor,
                    1f to bottomColor,
                    startY = 0f,
                    endY = size.height,
                )
                onDrawBehind { drawRect(scrim) }
            },
    )
}

private fun heroScrimBlack(gradient: Float): Color =
    Color.Black.copy(alpha = 1f - (1f - HeroDim) * (1f - gradient))

@Composable
private fun HeroTextBlock(
    label: HeroLabel?,
    title: String,
    pill: HeroPillKind,
    onPillClick: () -> Unit,
    modifier: Modifier = Modifier,
    pillEnabled: Boolean = true,
) {
    Column(
        modifier = modifier.padding(
            start = HOME_CONTENT_INSET,
            end = HOME_CONTENT_INSET,
            bottom = 58.dp,
        ),
    ) {
        if (label != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label.text,
                    style = HeroLabelStyle,
                    color = HeroLabelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (label.coverUrl != null) {
                    Spacer(Modifier.width(6.dp))
                    AsyncImage(
                        model = label.coverUrl.artworkAt(120),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp)),
                    )
                }
                if (label.subject != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label.subject,
                        style = HeroLabelStyle,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
        }
        AnimatedContent(
            targetState = title,
            transitionSpec = { heroLabelSwap() },
            label = "heroTitle",
        ) { text ->
            Text(
                text = text,
                style = HeroTitleStyle,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(11.dp))
        HeroPill(kind = pill, onClick = onPillClick, enabled = pillEnabled)
    }
}

internal enum class HeroPillKind { Play, Pause, View, Share, Roll, Rolling }

@Composable
internal fun HeroPill(
    kind: HeroPillKind,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "heroPillBounce",
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(33.dp)
            .clip(RoundedCornerShape(50))
            .background(HeroPillFill)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
    ) {
        AnimatedContent(
            targetState = kind,
            transitionSpec = { heroGlyphSwap() },
            label = "heroPill",
        ) { current ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(33.dp)
                    .padding(
                        start = when (current) {
                            HeroPillKind.Play, HeroPillKind.Pause -> 19.dp
                            HeroPillKind.View, HeroPillKind.Share -> 17.dp
                            HeroPillKind.Roll, HeroPillKind.Rolling -> 11.dp
                        },
                        end = if (current == HeroPillKind.Roll || current == HeroPillKind.Rolling) 14.dp else 17.dp,
                    ),
            ) {
                when (current) {
                    HeroPillKind.Play, HeroPillKind.Pause -> {
                        Icon(
                            imageVector = if (current == HeroPillKind.Pause) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = HeroPillContent,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                    }
                    HeroPillKind.Roll, HeroPillKind.Rolling -> {
                        GachaDie(spinning = current == HeroPillKind.Rolling)
                        Spacer(Modifier.width(8.dp))
                    }
                    HeroPillKind.View, HeroPillKind.Share -> Unit
                }
                Text(
                    text = stringResource(
                        when (current) {
                            HeroPillKind.Play -> Res.string.play
                            HeroPillKind.Pause -> Res.string.pause
                            HeroPillKind.View -> Res.string.hero_view
                            HeroPillKind.Share -> Res.string.hero_share
                            HeroPillKind.Roll -> Res.string.hero_roll
                            HeroPillKind.Rolling -> Res.string.hero_rolling
                        },
                    ),
                    style = HeroLabelStyle,
                    color = HeroPillContent,
                )
                if (current == HeroPillKind.View) {
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = HeroPillContent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GachaDie(spinning: Boolean) {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(spinning) {
        if (spinning) {
            while (true) {
                rotation.animateTo(rotation.value + 360f, tween(620, easing = LinearEasing))
            }
        } else {
            val rest = (rotation.value / 90f).roundToInt() * 90f
            rotation.animateTo(rest, spring(dampingRatio = 0.45f, stiffness = 300f))
        }
    }
    Canvas(
        modifier = Modifier
            .size(21.dp)
            .graphicsLayer { rotationZ = rotation.value },
    ) {
        val corner = size.width * 0.24f
        drawRoundRect(
            color = Color.White,
            cornerRadius = CornerRadius(corner, corner),
        )
        val pipR = size.width * 0.085f
        val d = size.width * 0.26f
        val cx = size.width / 2f
        val cy = size.height / 2f
        listOf(
            Offset(cx, cy),
            Offset(cx - d, cy - d),
            Offset(cx + d, cy - d),
            Offset(cx - d, cy + d),
            Offset(cx + d, cy + d),
        ).forEach { center ->
            drawCircle(color = GachaPipColor, radius = pipR, center = center)
        }
    }
}

private fun <S> AnimatedContentTransitionScope<S>.heroGlyphSwap(): ContentTransform =
    (scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 650f)) + fadeIn(tween(130)))
        .togetherWith(scaleOut(targetScale = 0.6f, animationSpec = tween(110)) + fadeOut(tween(90)))
        .using(SizeTransform(clip = false) { _, _ -> spring(dampingRatio = 0.75f, stiffness = 520f) })

private fun <S> AnimatedContentTransitionScope<S>.heroLabelSwap(): ContentTransform =
    (slideInVertically(spring(dampingRatio = 0.8f, stiffness = 420f)) { it / 3 } + fadeIn(tween(220)))
        .togetherWith(slideOutVertically(tween(160)) { -it / 3 } + fadeOut(tween(140)))
        .using(SizeTransform(clip = false))

// ---- Page Wipe & Scroll-Away ------------------------------------------------------------------

@Composable
private fun PageWipe(
    pageOffset: () -> Float,
    curve: () -> Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val pageLayer = rememberGraphicsLayer()
    val sourceEdge = remember { PageWipeEdge() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val d = pageOffset()
                translationX = -d * size.width
                alpha = if (abs(d) >= PAGE_WIPE_HIDDEN) 0f else 1f
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .drawWithContent {
                    if (sourceEdge.update(pageOffset(), size, curve())) {
                        pageLayer.record { this@drawWithContent.drawContent() }
                    } else {
                        drawContent()
                    }
                },
            content = content,
        )
        PageWipeCopy(pageLayer = pageLayer, pageOffset = pageOffset, curve = curve)
    }
}

private class PageWipeEdge {
    var incoming = false
    var centerX = 0f
    var centerY = 0f
    var inner = 0f
    var outer = 0f

    fun update(d: Float, size: Size, curve: Float): Boolean {
        val a = abs(d)
        if (a < PAGE_WIPE_SETTLED || a >= PAGE_WIPE_HIDDEN) return false
        val w = size.width
        val feather = w * PAGE_WIPE_FEATHER
        val progress = if (d > 0f) 1f - d else -d
        val off = w * PAGE_WIPE_CURVE_REACH / curve.coerceIn(PAGE_WIPE_FLAT, 1f)
        centerX = w + off
        centerY = size.height / 2f
        val from = off - feather
        val to = hypot(centerX, centerY)
        val r = from + (to - from) * progress
        incoming = d > 0f
        if (incoming) {
            inner = r
            outer = r + feather
        } else {
            inner = r - feather * PAGE_WIPE_TRAIL
            outer = inner + feather
        }
        return if (incoming) inner < to else outer > off
    }
}

@Composable
private fun PageWipeCopy(
    pageLayer: GraphicsLayer,
    pageOffset: () -> Float,
    curve: () -> Float,
) {
    val edge = remember { PageWipeEdge() }
    val dAbs = abs(pageOffset()).coerceIn(0f, 1f)
    val blurDp = if (dAbs in PAGE_WIPE_SETTLED..PAGE_WIPE_HIDDEN) (dAbs * 10f).dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (blurDp > 0.5.dp) Modifier.blur(blurDp) else Modifier)
            .graphicsLayer {
                compositingStrategy = if (dAbs in PAGE_WIPE_SETTLED..PAGE_WIPE_HIDDEN) {
                    CompositingStrategy.Offscreen
                } else {
                    CompositingStrategy.Auto
                }
            }
            .drawWithContent {
                if (!edge.update(pageOffset(), size, curve())) return@drawWithContent
                val w = size.width
                val h = size.height
                val halfH = h / 2f
                fun fullyInside(radius: Float): Float =
                    if (radius > halfH) min(w, edge.centerX - sqrt(radius * radius - halfH * halfH)) else w
                val left: Float
                val right: Float
                val maskLeft: Float
                val maskRight: Float
                if (edge.incoming) {
                    left = (edge.centerX - edge.outer).coerceAtLeast(0f)
                    right = w
                    maskLeft = left
                    maskRight = fullyInside(edge.inner)
                } else {
                    left = 0f
                    right = fullyInside(edge.inner)
                    maskLeft = (edge.centerX - edge.outer).coerceAtLeast(0f)
                    maskRight = right
                }
                if (right <= left) return@drawWithContent
                clipRect(left, 0f, right, h) { drawLayer(pageLayer) }
                if (maskRight > maskLeft) {
                    val center = Offset(edge.centerX, edge.centerY)
                    val stops = if (edge.incoming) {
                        featherStops(edge.inner / edge.outer, inside = Color.Transparent, outside = Color.Black)
                    } else {
                        featherStops(edge.inner / edge.outer, inside = Color.Black, outside = Color.Transparent)
                    }
                    drawRect(
                        brush = Brush.radialGradient(*stops, center = center, radius = edge.outer),
                        topLeft = Offset(maskLeft, 0f),
                        size = Size(maskRight - maskLeft, h),
                        blendMode = BlendMode.DstOut,
                    )
                }
            },
    )
}

private fun featherStops(start: Float, inside: Color, outside: Color): Array<Pair<Float, Color>> {
    val s = start.coerceIn(0f, 0.999f)
    return Array(FeatherEase.size) { i ->
        val t = i / (FeatherEase.size - 1f)
        (s + (1f - s) * t) to lerp(inside, outside, FeatherEase[i])
    }
}

private fun Modifier.pageMediaDrift(pageOffset: () -> Float): Modifier = graphicsLayer {
    val d = pageOffset().coerceIn(-1f, 1f)
    val scale = 1f + 2f * PAGE_MEDIA_TRAVEL * abs(d)
    scaleX = scale
    scaleY = scale
    translationX = d * size.width * PAGE_MEDIA_TRAVEL
}

private fun Modifier.pageTextDrift(pageOffset: () -> Float): Modifier = graphicsLayer {
    val d = pageOffset()
    translationX = d * size.width * (PAGE_TEXT_TRAVEL + PAGE_MEDIA_TRAVEL)
    alpha = (1f - abs(d) * 1.9f).coerceIn(0f, 1f)
}

@Composable
private fun ScrollAwayCover(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    follow: Float = 0f,
    softFrom: Float = 0f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .graphicsLayer {
                val p = progress().coerceIn(0f, 1f)
                translationY = p * size.height * follow
                val zoom = 1f + p * COVER_ZOOM
                scaleX = zoom
                scaleY = zoom
                transformOrigin = TransformOrigin(0.5f, 0.35f)
                alpha = 1f - smoothstep(COVER_FADE_FROM, COVER_FADE_TO, p)
                compositingStrategy = if (p > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
            }
            .drawWithContent {
                drawContent()
                val p = progress().coerceIn(0f, 1f)
                if (p > 0f) {
                    drawRect(Color.Black.copy(alpha = COVER_DIM * p))
                    val clear = 0.1f + 0.45f * smoothstep(0f, 0.8f, p)
                    val top = size.height * (1f - clear)
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Black,
                            1f to Color.Transparent,
                            startY = top,
                            endY = size.height,
                        ),
                        topLeft = Offset(0f, top),
                        size = Size(size.width, size.height - top),
                        blendMode = BlendMode.DstIn,
                    )
                }
            },
        content = content,
    )
}

private fun smoothstep(from: Float, to: Float, x: Float): Float {
    val t = ((x - from) / (to - from)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun Modifier.heroTuck(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val tuck = HERO_SECTION_TUCK.roundToPx()
    layout(placeable.width, (placeable.height - tuck).coerceAtLeast(0)) {
        placeable.place(0, 0)
    }
}

@Composable
private fun rememberHeroClock(running: () -> Boolean): () -> Float {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = -1L
        while (isActive) {
            if (!running()) {
                snapshotFlow { running() }.first { it }
                last = -1L
            }
            withFrameNanos { now ->
                if (last >= 0L) time.floatValue += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
            }
        }
    }
    return { time.floatValue }
}

@Composable
private fun rememberPickPalette(pick: TopPick): MeshPalette {
    val colors = when (pick.kind) {
        TopPickKind.PERSONAL_STATION -> listOf(0xFF1B1035L, 0xFF6D3BFFL, 0xFFB18CFFL)
        TopPickKind.DISCOVERY_STATION -> listOf(0xFF0B162FL, 0xFF3949ABL, 0xFF8F9EFFL)
        TopPickKind.MOOD -> listOf(0xFF241033L, 0xFF7A2F73L, 0xFFD58AB0L)
        TopPickKind.ARTIST_AND_SIMILAR, TopPickKind.FEATURED_ARTIST ->
            listOf(0xFF101010L, 0xFF3C2A57L, 0xFF8B6FB1L)
        else -> listOf(0xFF0E0E0EL, 0xFF2C2146L, 0xFF7454A8L)
    }
    return remember(pick.kind, pick.title) { MeshPalette(colors.map { Color(it) }) }
}

private class PickCopy(val label: String, val title: String, val subtitle: String)

@Composable
private fun heroTextForPick(pick: TopPick, listenerName: String?): PickCopy {
    val artist = pick.artistName.orEmpty()
    return when (pick.kind) {
        TopPickKind.LATEST_RELEASE -> PickCopy(
            label = stringResource(Res.string.top_pick_new_from, artist),
            title = pick.title,
            subtitle = localizeCardSubtitle(pick.subtitle),
        )
        TopPickKind.PERSONAL_STATION -> PickCopy(
            label = stringResource(Res.string.top_pick_made_for_you),
            title = listenerName?.substringBefore(' ')?.takeIf { it.isNotBlank() }
                ?.let { stringResource(Res.string.top_pick_named_station, it) }
                ?: stringResource(Res.string.top_pick_your_station),
            subtitle = "",
        )
        TopPickKind.MOOD -> {
            val mood = pick.mood ?: TopPickMood.FEEL_GOOD
            PickCopy(
                label = stringResource(Res.string.top_pick_mood_for_you),
                title = stringResource(mood.titleRes()),
                subtitle = stringResource(mood.lineRes()),
            )
        }
        TopPickKind.ARTIST_AND_SIMILAR -> PickCopy(
            label = stringResource(Res.string.top_pick_featuring, artist),
            title = stringResource(Res.string.top_pick_and_similar, artist),
            subtitle = "",
        )
        TopPickKind.FEATURED_ARTIST -> PickCopy(
            label = stringResource(Res.string.top_pick_featuring, artist),
            title = pick.title,
            subtitle = pick.subtitle,
        )
        TopPickKind.NEW_RELEASE_MIX -> PickCopy(
            label = stringResource(Res.string.top_pick_made_for_you),
            title = pick.title,
            subtitle = pick.subtitle,
        )
        TopPickKind.DISCOVERY_STATION -> PickCopy(
            label = stringResource(Res.string.top_pick_made_for_you),
            title = stringResource(Res.string.top_pick_discovery_station),
            subtitle = "",
        )
    }
}

/** Full-bleed loading placeholder matching [HomeHeroCarousel]'s geometry. */
fun LazyListScope.heroPicksSkeleton(heroHeight: Dp = 480.dp) {
    item(key = "skeleton:hero-picks") {
        Box(
            modifier = Modifier
                .heroTuck()
                .fillMaxWidth()
                .height(heroHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                ),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = HOME_CONTENT_INSET, bottom = 58.dp),
            ) {
                ShimmerBox(modifier = Modifier.width(84.dp).height(15.dp), shape = RoundedCornerShape(4.dp))
                Spacer(Modifier.height(10.dp))
                ShimmerBox(modifier = Modifier.width(230.dp).height(26.dp), shape = RoundedCornerShape(6.dp))
                Spacer(Modifier.height(13.dp))
                ShimmerBox(modifier = Modifier.width(94.dp).height(33.dp), shape = RoundedCornerShape(50))
            }
        }
    }
}

/** Quiet full-bleed fallback when no recommendations or history exist yet. */
@Composable
internal fun HomeHeroEmpty(
    heroHeight: Dp,
    onExplore: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heroTuck()
            .fillMaxWidth()
            .height(heroHeight)
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f),
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = HOME_CONTENT_INSET, end = HOME_CONTENT_INSET, bottom = 58.dp),
        ) {
            Text(
                text = stringResource(Res.string.hero_nothing_yet),
                style = HeroLabelStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.hero_play_something),
                style = HeroTitleStyle,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            HeroPill(kind = HeroPillKind.View, onClick = onExplore)
        }
    }
}
