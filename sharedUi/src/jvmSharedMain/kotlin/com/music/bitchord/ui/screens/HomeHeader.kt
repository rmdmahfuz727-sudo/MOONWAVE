package com.music.bitchord.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.home_greeting_afternoon
import com.music.bitchord.sharedui.resources.home_greeting_evening
import com.music.bitchord.sharedui.resources.home_greeting_morning
import com.music.bitchord.sharedui.resources.home_title
import com.music.bitchord.sharedui.resources.ic_logo
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.components.thumbnailBorder
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import java.time.LocalTime

/** Shared horizontal gutter across Home's floating bar, hero text, and shelves. */
val HOME_CONTENT_INSET: Dp = 24.dp

/**
 * Leading chrome for Home's floating top bar: shows MOONWAVE's mark over the
 * full-bleed hero at rest, then morphs into a bold "Home" title once the
 * hero scrolls under the bar.
 */
@Composable
fun HomeTopBarLeading(
    collapsedFraction: () -> Float,
    onScrollToTop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isScrolled = collapsedFraction() > 0.45f
    val progress by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "homeTopBarMorph",
    )
    val interaction = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier.clickable(
            interactionSource = interaction,
            indication = null,
            enabled = isScrolled,
            onClick = onScrollToTop,
        ),
    ) {
        if (progress < 0.99f) {
            val markBlur = (progress * 8f).dp
            Image(
                painter = painterResource(Res.drawable.ic_logo),
                contentDescription = "MOONWAVE",
                modifier = Modifier
                    .size(34.dp)
                    .graphicsLayer {
                        alpha = 1f - progress
                        val scale = 1f - progress * 0.25f
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .then(if (markBlur > 0.5.dp) Modifier.blur(markBlur) else Modifier),
            )
        }
        if (progress > 0.01f) {
            val titleBlur = ((1f - progress) * 8f).dp
            Text(
                text = stringResource(Res.string.home_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    letterSpacing = (-0.04).em,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = progress
                        val scale = 0.92f + 0.08f * progress
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .then(if (titleBlur > 0.5.dp) Modifier.blur(titleBlur) else Modifier),
            )
        }
    }
}

/**
 * MOONWAVE's compact home header.
 *
 * The wordmark stays; the greeting yields to it as the feed scrolls, so the
 * header loses height without the identity disappearing. The two actions are
 * small glass pills rather than a full blurred bar — artwork stays the thing
 * the eye lands on.
 */
@Composable
fun HomeHeader(
    name: String?,
    avatarUrl: String?,
    collapsed: Float,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    replayYear: ReplayYearBadge? = null,
    headerModifier: Modifier = Modifier,
    actionModifier: Modifier = Modifier,
) {
    val collapse = collapsed.coerceIn(0f, 1f)
    val height = lerpDp(104.dp, 58.dp, collapse)
    val logoSize = lerpDp(42.dp, 30.dp, collapse)
    val greeting = greetingFor(LocalTime.now().hour)
    val firstName = name?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }
    val greetingLine = if (firstName == null) {
        stringResource(greeting)
    } else {
        "${stringResource(greeting)}, $firstName"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .thumbnailBorder(RoundedCornerShape(18.dp))
            .then(headerModifier)
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_logo),
            contentDescription = "MOONWAVE",
            modifier = Modifier.size(logoSize),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f, fill = false)) {
            Text(
                text = "MOONWAVE",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (collapse < 0.92f) {
                Text(
                    text = greetingLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer(alpha = 1f - collapse),
                )
            }
        }
        if (replayYear != null && collapse < 0.6f) {
            ReplayYearButton(
                badge = replayYear,
                height = logoSize * 0.68f,
                modifier = Modifier.graphicsLayer(alpha = 1f - collapse),
            )
        }
        Spacer(Modifier.width(10.dp))
        GlassHeaderAction(
            icon = Icons.Rounded.Person,
            description = "Profile",
            avatarUrl = avatarUrl,
            fallbackText = firstName?.take(1)?.uppercase(),
            onClick = onOpenProfile,
            modifier = actionModifier,
        )
        Spacer(Modifier.width(8.dp))
        GlassHeaderAction(
            icon = Icons.Rounded.Settings,
            description = "Settings",
            avatarUrl = null,
            fallbackText = null,
            onClick = onOpenSettings,
            modifier = actionModifier,
        )
    }
}

@Composable
private fun GlassHeaderAction(
    icon: ImageVector,
    description: String,
    avatarUrl: String?,
    fallbackText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.62f))
            .thumbnailBorder(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (avatarUrl != null) {
            AsyncImage(
                model = avatarUrl.artworkAt(ROW_ART_PX),
                contentDescription = description,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else if (fallbackText != null) {
            Text(
                text = fallbackText,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun greetingFor(hour: Int) = when (hour) {
    in 5..11 -> Res.string.home_greeting_morning
    in 12..17 -> Res.string.home_greeting_afternoon
    else -> Res.string.home_greeting_evening
}

private fun lerpDp(start: Dp, end: Dp, fraction: Float): Dp =
    (start.value + (end.value - start.value) * fraction.coerceIn(0f, 1f)).dp
