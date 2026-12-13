package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.shelf_quick_picks
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.components.RowMoreButton
import com.music.bitchord.ui.components.SearchPlayingBars
import com.music.bitchord.ui.components.SectionHeaderSkeleton
import com.music.bitchord.ui.components.ShimmerBox
import com.music.bitchord.ui.components.contextClick
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.components.thumbnailBorder
import org.jetbrains.compose.resources.stringResource

/**
 * Fast access to the first real Quick picks / Listen again shelf in the feed.
 * It is a compact grid rather than a second carousel: quick picks should be one
 * tap away without pushing the discovery shelves further down.
 */
@Composable
internal fun QuickPicksShelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    currentSong: Song?,
    isPlaying: Boolean,
    onShowAll: (() -> Unit)? = null,
    inset: androidx.compose.ui.unit.Dp = PAGE_GUTTER,
    useHomeStyle: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val items = shelf.items.take(QUICK_PICKS_LIMIT)
    if (items.isEmpty()) return
    Column(modifier.fillMaxWidth().padding(bottom = 26.dp)) {
        if (useHomeStyle) {
            HomeSectionHeader(
                title = stringResource(Res.string.shelf_quick_picks),
                subtitle = shelf.subtitle,
                onClick = onShowAll,
                inset = inset,
            )
        } else {
            SectionHeader(stringResource(Res.string.shelf_quick_picks), shelf.subtitle, onShowAll)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = inset)) {
            val columns = if (maxWidth > 600.dp) 3 else 2
            val matcher = items.playingMatcher(currentSong)
            items.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().height(QUICK_ROW_HEIGHT)) {
                    row.forEachIndexed { index, item ->
                        QuickPickCard(
                            item = item,
                            onClick = { onItemClick(item) },
                            onLongPress = onItemLongPress?.let { { it(item) } },
                            isCurrent = matcher(item),
                            isPlaying = matcher(item) && isPlaying,
                            modifier = Modifier.weight(1f),
                        )
                        if (index != row.lastIndex) Spacer(Modifier.width(12.dp))
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun QuickPickCard(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    isCurrent: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(QUICK_ROW_HEIGHT - 10.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(52.dp)) {
            AsyncImage(
                model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .thumbnailBorder(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f, fill = false)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = localizeCardSubtitle(item.subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onLongPress != null) {
            RowMoreButton(onClick = onLongPress, iconSize = 18.dp)
        }
    }
}

private fun List<ShelfItem>.playingMatcher(song: Song?): (ShelfItem) -> Boolean {
    song ?: return { false }
    if (any { it.videoId == song.videoId }) return { it.videoId == song.videoId }
    val named = firstOrNull { it.videoId != null && it.title == song.title && it.subtitle == song.artist }
        ?: return { false }
    return { it == named }
}

private const val QUICK_PICKS_LIMIT = 6
private val QUICK_ROW_HEIGHT = 68.dp

fun androidx.compose.foundation.lazy.LazyListScope.quickPicksSkeleton() {
    item(key = "skeleton:quick-picks") {
        Column(Modifier.padding(bottom = 22.dp)) {
            SectionHeaderSkeleton()
            repeat(2) {
                Row(Modifier.fillMaxWidth().padding(horizontal = PAGE_GUTTER).height(QUICK_ROW_HEIGHT - 10.dp)) {
                    repeat(2) { index ->
                        ShimmerBox(
                            modifier = Modifier.weight(1f).height(QUICK_ROW_HEIGHT - 10.dp),
                            shape = RoundedCornerShape(14.dp),
                        )
                        if (index == 0) Spacer(Modifier.width(12.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
