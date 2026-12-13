package com.music.bitchord.ui.screens

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfLayout
import java.util.Locale

/** Stable keys for the outer feed item and, inside it, the existing shelf cards. */
internal fun homeShelfKey(shelf: HomeShelf, index: Int): String = shelf.title + index

/** A shelf has more to show when it links onward or is longer than the compact view. */
internal fun homeShelfShowAll(shelf: HomeShelf): Boolean =
    shelf.moreBrowseId != null || shelf.moreParams != null || shelf.items.size > 6

/** Whether this shelf should also become the compact Quick Picks row. */
internal fun isQuickPicksShelf(shelf: HomeShelf): Boolean {
    val title = shelf.title.trim().lowercase(Locale.ROOT)
    return title in QUICK_PICK_TITLES
}

/**
 * Lifts a real quick-picks shelf without reordering anything else.
 *
 * Recents and Listen again are deliberately not treated as Quick Picks: their
 * own shelves still render, and `hideRecents` remains the only thing that can
 * remove Recents.
 */
internal fun findQuickPicksShelf(shelves: List<HomeShelf>): HomeShelf? {
    return shelves.firstOrNull { it.layout == ShelfLayout.LIST && isQuickPicksShelf(it) }
        ?: shelves.firstOrNull { isQuickPicksShelf(it) }
}

private val QUICK_PICK_TITLES = setOf(
    "quick picks",
    "quick mixes",
    "lựa chọn nhanh",
    "chọn nhanh đài phát",
    // The localized English form used by existing Home shelves.
    "quick pick",
)
