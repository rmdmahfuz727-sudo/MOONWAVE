package com.music.bitchord.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.R
import com.music.bitchord.data.settings.MusicBarStyle
import com.music.bitchord.data.settings.NavbarStyle
import com.music.bitchord.data.settings.PlayerBackgroundMode
import com.music.bitchord.data.settings.PlayerLayoutStyle
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import com.music.bitchord.ui.icons.SfIcons
import com.music.bitchord.ui.player.playerLayoutStyleLabel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun musicBarStyleLabel(style: MusicBarStyle): String = when (style) {
    MusicBarStyle.CLASSIC -> "Classic"
    MusicBarStyle.COMPACT -> "Compact"
    MusicBarStyle.FROSTED -> "Frosted"
    MusicBarStyle.FLOATING -> "Floating"
    MusicBarStyle.MINIMAL -> "Minimal"
    MusicBarStyle.CAPSULE -> "Capsule"
    MusicBarStyle.EXPRESSIVE -> "Expressive"
}

fun navbarStyleLabel(style: NavbarStyle): String = when (style) {
    NavbarStyle.CAPSULE -> "Capsule"
    NavbarStyle.CLASSIC -> "Classic"
    NavbarStyle.MINIMAL -> "Minimal"
    NavbarStyle.DOCK -> "Dock"
    NavbarStyle.PREMIUM -> "Premium"
}

fun playerBackgroundModeLabel(mode: PlayerBackgroundMode): String = when (mode) {
    PlayerBackgroundMode.ARTWORK -> "Artwork"
    PlayerBackgroundMode.DARK -> "Dark"
    PlayerBackgroundMode.ACCENT -> "Accent"
    PlayerBackgroundMode.GRADIENT -> "Gradient"
}

@Composable
fun MusicBarStylePickerCard(
    current: MusicBarStyle,
    onSelect: (MusicBarStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        PickerHeader(
            title = stringResource(R.string.music_bar_style),
            valueLabel = musicBarStyleLabel(current),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(MusicBarStyle.entries, key = { it.name }) { style ->
                val selected = style == current
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.0f else 0.96f,
                    animationSpec = tween(180),
                    label = "barChipScale",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .width(156.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SettingsTokens.elevatedContainer())
                        .border(
                            width = if (selected) 1.6.dp else 0.7.dp,
                            color = if (selected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable {
                            haptics.play(Haptic.Select)
                            onSelect(style)
                        }
                        .padding(10.dp),
                ) {
                    MusicBarSkeletonPreview(
                        style = style,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = musicBarStyleLabel(style),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onBackground else SettingsTokens.mutedText(),
                            maxLines = 1,
                        )
                        if (selected) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavbarStylePickerCard(
    current: NavbarStyle,
    onSelect: (NavbarStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        PickerHeader(
            title = stringResource(R.string.navbar_style),
            valueLabel = navbarStyleLabel(current),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(NavbarStyle.entries, key = { it.name }) { style ->
                val selected = style == current
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.0f else 0.96f,
                    animationSpec = tween(180),
                    label = "navChipScale",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .width(156.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SettingsTokens.elevatedContainer())
                        .border(
                            width = if (selected) 1.6.dp else 0.7.dp,
                            color = if (selected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable {
                            haptics.play(Haptic.Select)
                            onSelect(style)
                        }
                        .padding(10.dp),
                ) {
                    NavbarSkeletonPreview(
                        style = style,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = navbarStyleLabel(style),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onBackground else SettingsTokens.mutedText(),
                            maxLines = 1,
                        )
                        if (selected) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerStylePickerCard(
    current: PlayerLayoutStyle,
    onSelect: (PlayerLayoutStyle) -> Unit,
    onOpenFullScreenPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenFullScreenPreview)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.player_style),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SettingsTokens.elevatedContainer())
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = playerLayoutStyleLabel(current),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = SfIcons.ChevronRight,
                contentDescription = stringResource(R.string.open_player_style_gallery),
                tint = SettingsTokens.mutedText(),
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(PlayerLayoutStyle.entries, key = { it.name }) { style ->
                val selected = style == current
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(88.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF242428))
                            .border(
                                width = if (selected) 2.dp else 0.7.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(18.dp),
                            )
                            .clickable {
                                haptics.play(Haptic.Select)
                                onSelect(style)
                            },
                    ) {
                        PlayerStyleThumbSkeleton(
                            style = style,
                            modifier = Modifier.fillMaxSize(),
                        )
                        androidx.compose.animation.AnimatedVisibility(
                            visible = selected,
                            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.6f),
                            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.6f),
                            modifier = Modifier.align(Alignment.Center),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = playerLayoutStyleLabel(style),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) MaterialTheme.colorScheme.onBackground else SettingsTokens.mutedText(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerBackgroundPickerCard(
    current: PlayerBackgroundMode,
    onSelect: (PlayerBackgroundMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        PickerHeader(
            title = stringResource(R.string.player_background_mode),
            valueLabel = playerBackgroundModeLabel(current),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(PlayerBackgroundMode.entries, key = { it.name }) { mode ->
                val selected = mode == current
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(86.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (selected) 2.dp else 0.7.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(18.dp),
                            )
                            .clickable {
                                haptics.play(Haptic.Select)
                                onSelect(mode)
                            },
                    ) {
                        PlayerBackgroundThumbPreview(mode = mode, modifier = Modifier.fillMaxSize())
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = playerBackgroundModeLabel(mode),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) MaterialTheme.colorScheme.onBackground else SettingsTokens.mutedText(),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerHeader(title: String, valueLabel: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(SettingsTokens.elevatedContainer())
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun MusicBarSkeletonPreview(
    style: MusicBarStyle,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val hi = Color(0xFFB5B5BD)
        val dim = Color(0xFF56565E)
        val chip = when (style) {
            MusicBarStyle.FROSTED -> Color.White.copy(alpha = 0.22f)
            MusicBarStyle.MINIMAL -> Color(0xFF1A1A1E)
            else -> Color(0xFF2B2B30)
        }

        if (style == MusicBarStyle.CAPSULE) {
            val gap = 4.dp.toPx()
            val btnW = h * 0.85f
            val mainW = w - btnW * 2 - gap * 2
            drawRoundRect(chip, Offset.Zero, Size(mainW, h), CornerRadius(h / 2, h / 2))
            drawRoundRect(accent.copy(alpha = 0.35f), Offset(mainW + gap, 0f), Size(btnW, h), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
            drawRoundRect(chip, Offset(mainW + gap * 2 + btnW, 0f), Size(btnW, h), CornerRadius(h / 2, h / 2))
            drawCircle(hi, radius = h * 0.28f, center = Offset(h * 0.45f, h / 2f))
            drawRoundRect(hi, Offset(h * 0.85f, h * 0.30f), Size(mainW * 0.42f, 5.dp.toPx()), CornerRadius(3f, 3f))
            drawRoundRect(dim, Offset(h * 0.85f, h * 0.56f), Size(mainW * 0.30f, 3.dp.toPx()), CornerRadius(2f, 2f))
            drawRoundRect(hi, Offset(mainW + gap + btnW / 2 - 4.dp.toPx(), h / 2 - 4.dp.toPx()), Size(8.dp.toPx(), 8.dp.toPx()), CornerRadius(3f, 3f))
            drawRoundRect(dim, Offset(mainW + gap * 2 + btnW + btnW / 2 - 4.dp.toPx(), h / 2 - 4.dp.toPx()), Size(8.dp.toPx(), 8.dp.toPx()), CornerRadius(3f, 3f))
            return@Canvas
        }

        val radius = when (style) {
            MusicBarStyle.CLASSIC -> h / 2
            MusicBarStyle.COMPACT -> h * 0.42f
            MusicBarStyle.MINIMAL -> 8.dp.toPx()
            MusicBarStyle.FLOATING, MusicBarStyle.EXPRESSIVE -> 12.dp.toPx()
            else -> h / 2
        }
        val barTop = if (style == MusicBarStyle.COMPACT) h * 0.14f else 0f
        val barH = if (style == MusicBarStyle.COMPACT) h * 0.72f else h

        drawRoundRect(chip, Offset(0f, barTop), Size(w, barH), CornerRadius(radius, radius))
        if (style == MusicBarStyle.EXPRESSIVE) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(accent.copy(alpha = 0.45f), Color.Transparent)),
                topLeft = Offset(0f, barTop),
                size = Size(w, barH),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
        val cy = barTop + barH / 2f
        val artR = barH * 0.28f
        if (style == MusicBarStyle.MINIMAL) {
            drawRoundRect(hi, Offset(8.dp.toPx(), cy - artR), Size(artR * 2, artR * 2), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
        } else {
            drawCircle(hi, radius = artR, center = Offset(8.dp.toPx() + artR, cy))
        }
        val textStart = 12.dp.toPx() + artR * 2
        drawRoundRect(hi, Offset(textStart, cy - 6.dp.toPx()), Size(w * 0.36f, 5.dp.toPx()), CornerRadius(3f, 3f))
        drawRoundRect(dim, Offset(textStart, cy + 2.dp.toPx()), Size(w * 0.24f, 3.dp.toPx()), CornerRadius(2f, 2f))
        drawCircle(hi, radius = 5.dp.toPx(), center = Offset(w - 28.dp.toPx(), cy))
        drawCircle(dim, radius = 4.dp.toPx(), center = Offset(w - 13.dp.toPx(), cy))
        if (style == MusicBarStyle.MINIMAL || style == MusicBarStyle.FLOATING || style == MusicBarStyle.EXPRESSIVE) {
            drawRoundRect(hi, Offset(8.dp.toPx(), barTop + barH - 4.dp.toPx()), Size((w - 16.dp.toPx()) * 0.55f, 2.dp.toPx()), CornerRadius(2f, 2f))
        }
    }
}

@Composable
private fun NavbarSkeletonPreview(
    style: NavbarStyle,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val hi = Color(0xFFD6D6DC)
        val dim = Color(0xFF56565E)

        when (style) {
            NavbarStyle.CAPSULE -> {
                val pillH = h * 0.72f
                val pillY = (h - pillH) / 2f
                drawRoundRect(Color(0xFF1A1A1E), Offset(4f, pillY), Size(w - 8f, pillH), CornerRadius(pillH / 2, pillH / 2))
                val actW = (w - 16f) * 0.28f
                drawRoundRect(Color.White.copy(alpha = 0.16f), Offset(8f, pillY + 4f), Size(actW, pillH - 8f), CornerRadius(pillH / 2, pillH / 2))
                for (i in 0..3) {
                    val cx = 8f + ((w - 16f) / 4f) * (i + 0.5f)
                    drawCircle(if (i == 0) hi else dim, radius = 4.dp.toPx(), center = Offset(cx, h / 2))
                }
            }
            NavbarStyle.CLASSIC -> {
                val gap = 4.dp.toPx()
                val segH = h * 0.74f
                val y = (h - segH) / 2f
                val segW = (w - gap * 3) / 4f
                for (i in 0..3) {
                    val x = i * (segW + gap)
                    drawRoundRect(
                        if (i == 0) Color.White.copy(alpha = 0.22f) else Color(0xFF1F1F24),
                        Offset(x, y),
                        Size(segW, segH),
                        CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                    drawCircle(if (i == 0) hi else dim, radius = 3.5.dp.toPx(), center = Offset(x + segW / 2, h / 2))
                }
            }
            NavbarStyle.MINIMAL -> {
                drawLine(Color.White.copy(alpha = 0.18f), Offset(0f, 6f), Offset(w, 6f), strokeWidth = 1.dp.toPx())
                for (i in 0..3) {
                    val cx = (w / 4f) * (i + 0.5f)
                    drawCircle(if (i == 0) hi else dim, radius = 4.dp.toPx(), center = Offset(cx, h * 0.45f))
                    if (i == 0) {
                        drawRoundRect(hi, Offset(cx - 8.dp.toPx(), h * 0.76f), Size(16.dp.toPx(), 2.5.dp.toPx()), CornerRadius(2f, 2f))
                    }
                }
            }
            NavbarStyle.DOCK -> {
                val pillH = h * 0.76f
                val y = (h - pillH) / 2f
                drawRoundRect(Color(0xFF161618), Offset(4f, y), Size(w - 8f, pillH), CornerRadius(pillH / 2, pillH / 2))
                val slotW = (w - 20f) / 4f
                drawRoundRect(Color.White.copy(alpha = 0.18f), Offset(10f, y + 5f), Size(slotW, pillH - 10f), CornerRadius(pillH / 2, pillH / 2))
                for (i in 0..3) {
                    val cx = 10f + slotW * (i + 0.5f)
                    drawCircle(if (i == 0) hi else dim, radius = 4.dp.toPx(), center = Offset(cx, h / 2))
                }
            }
            NavbarStyle.PREMIUM -> {
                for (i in 0..3) {
                    val cx = (w / 4f) * (i + 0.5f)
                    drawCircle(if (i == 0) hi else dim, radius = 4.dp.toPx(), center = Offset(cx, h * 0.36f))
                    drawRoundRect(if (i == 0) hi else dim, Offset(cx - 8.dp.toPx(), h * 0.66f), Size(16.dp.toPx(), 3.dp.toPx()), CornerRadius(2f, 2f))
                }
            }
        }
    }
}

@Composable
private fun PlayerStyleThumbSkeleton(
    style: PlayerLayoutStyle,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val artPaintColor = Color(0xFF8A4FFF).copy(alpha = 0.55f)
        val barHi = Color.White.copy(alpha = 0.55f)
        val barDim = Color.White.copy(alpha = 0.22f)

        when (style) {
            PlayerLayoutStyle.FULL_BLEED -> {
                drawRect(artPaintColor, Offset.Zero, Size(w, h * 0.62f))
                drawRoundRect(barHi, Offset(10.dp.toPx(), h * 0.68f), Size(w * 0.55f, 5.dp.toPx()), CornerRadius(3f, 3f))
                drawRoundRect(barDim, Offset(10.dp.toPx(), h * 0.76f), Size(w * 0.35f, 4.dp.toPx()), CornerRadius(2f, 2f))
                drawCircle(barHi, radius = 7.dp.toPx(), center = Offset(w / 2f, h * 0.89f))
            }
            PlayerLayoutStyle.ARC, PlayerLayoutStyle.ASYMMETRIC -> {
                val side = w * 0.68f
                val top = 12.dp.toPx()
                val left = (w - side) / 2f
                if (style == PlayerLayoutStyle.ARC) {
                    drawCircle(artPaintColor, radius = side / 2f, center = Offset(w / 2f, top + side / 2f))
                    drawArc(
                        color = barHi,
                        startAngle = 30f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(left - 3f, top - 3f),
                        size = Size(side + 6f, side + 6f),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                } else {
                    drawRoundRect(artPaintColor, Offset(10.dp.toPx(), top), Size(w - 20.dp.toPx(), side), CornerRadius(12.dp.toPx(), 12.dp.toPx()))
                }
                drawRoundRect(barHi, Offset(10.dp.toPx(), h * 0.68f), Size(w * 0.45f, 5.dp.toPx()), CornerRadius(3f, 3f))
                drawRoundRect(barDim, Offset(10.dp.toPx(), h * 0.76f), Size(w * 0.30f, 4.dp.toPx()), CornerRadius(2f, 2f))
                drawCircle(barHi, radius = 5.dp.toPx(), center = Offset(w - 16.dp.toPx(), h * 0.76f))
            }
            PlayerLayoutStyle.DISC -> {
                drawCircle(artPaintColor, radius = w * 0.35f, center = Offset(w / 2f, h * 0.34f))
                drawCircle(Color(0xFF18181A), radius = 6.dp.toPx(), center = Offset(w / 2f, h * 0.34f))
                drawRoundRect(barHi, Offset(12.dp.toPx(), h * 0.66f), Size(w - 24.dp.toPx(), 4.dp.toPx()), CornerRadius(2f, 2f))
                drawCircle(barHi, radius = 7.dp.toPx(), center = Offset(w / 2f, h * 0.84f))
            }
            PlayerLayoutStyle.M3_SCALLOP, PlayerLayoutStyle.M3_CLOVER, PlayerLayoutStyle.M3_BURST, PlayerLayoutStyle.M3_WAVY -> {
                val lobes = when (style) {
                    PlayerLayoutStyle.M3_CLOVER -> 4
                    PlayerLayoutStyle.M3_BURST -> 16
                    else -> 10
                }
                val cx = w / 2f
                val cy = h * 0.34f
                val baseR = min(w, h) * 0.28f
                val p = Path()
                for (i in 0..90) {
                    val th = (i / 90f) * (2f * PI.toFloat())
                    val r = baseR * (1f + 0.1f * cos(lobes * th))
                    val x = cx + r * cos(th)
                    val y = cy + r * sin(th)
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, artPaintColor)
                drawRoundRect(barHi, Offset(12.dp.toPx(), h * 0.66f), Size(w * 0.5f, 4.dp.toPx()), CornerRadius(2f, 2f))
                drawRoundRect(barHi, Offset(w / 2 - 12.dp.toPx(), h * 0.80f), Size(24.dp.toPx(), 12.dp.toPx()), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
            }
            else -> {
                val artSide = w * 0.72f
                val artLeft = (w - artSide) / 2f
                val corner = if (style == PlayerLayoutStyle.CAPSULE) 16.dp.toPx() else 10.dp.toPx()
                drawRoundRect(artPaintColor, Offset(artLeft, 12.dp.toPx()), Size(artSide, artSide), CornerRadius(corner, corner))
                drawRoundRect(barHi, Offset(artLeft, h * 0.66f), Size(artSide * 0.75f, 5.dp.toPx()), CornerRadius(3f, 3f))
                drawRoundRect(barDim, Offset(artLeft, h * 0.74f), Size(artSide * 0.5f, 4.dp.toPx()), CornerRadius(2f, 2f))
                drawCircle(barHi, radius = 7.dp.toPx(), center = Offset(w / 2f, h * 0.87f))
            }
        }
    }
}

@Composable
private fun PlayerBackgroundThumbPreview(
    mode: PlayerBackgroundMode,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        when (mode) {
            PlayerBackgroundMode.DARK -> drawRect(Color(0xFF09090B))
            PlayerBackgroundMode.ARTWORK -> drawRect(
                Brush.verticalGradient(listOf(Color(0xFF3E2934), Color(0xFF18181B))),
            )
            PlayerBackgroundMode.ACCENT -> drawRect(
                Brush.verticalGradient(listOf(Color(0xFF6B2CB8), Color(0xFF1C1329))),
            )
            PlayerBackgroundMode.GRADIENT -> drawRect(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF9C3AA8), Color(0xFF2858A8), Color(0xFF0E0E12)),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
            )
        }
        val side = w * 0.68f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.24f),
            topLeft = Offset((w - side) / 2f, 12.dp.toPx()),
            size = Size(side, side),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        )
        drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(12.dp.toPx(), h * 0.70f), Size(w - 24.dp.toPx(), 4.dp.toPx()), CornerRadius(2f, 2f))
        drawRoundRect(Color.White.copy(alpha = 0.25f), Offset(12.dp.toPx(), h * 0.79f), Size((w - 24.dp.toPx()) * 0.5f, 3.dp.toPx()), CornerRadius(2f, 2f))
    }
}
