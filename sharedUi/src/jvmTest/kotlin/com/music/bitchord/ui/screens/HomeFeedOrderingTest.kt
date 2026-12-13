package com.music.bitchord.ui.screens

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.ShelfLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The redesigned feed reorders nothing it shouldn't and keeps stable, real-data keys. */
class HomeFeedOrderingTest {

    private fun item(title: String, videoId: String? = title) = ShelfItem(
        title = title,
        subtitle = "Artist",
        thumbnailUrl = null,
        videoId = videoId,
        browseId = null,
    )

    private fun shelf(title: String, layout: ShelfLayout = ShelfLayout.CARDS) =
        HomeShelf(title = title, items = listOf(item(title)), layout = layout)

    @Test
    fun `quick picks are lifted without reordering the rest of the feed`() {
        val quick = shelf("Quick picks", ShelfLayout.LIST)
        val recents = shelf("Recents", ShelfLayout.LIST)
        val albums = shelf("Albums")
        val original = listOf(recents, quick, albums)

        assertEquals(quick, findQuickPicksShelf(original))
        // Input order is untouched; callers can skip only the lifted source instance.
        assertEquals(listOf("Recents", "Quick picks", "Albums"), original.map { it.title })
    }

    @Test
    fun `a list-style quick picks shelf wins over a card-style one`() {
        val cardStyle = shelf("Quick picks", ShelfLayout.CARDS)
        val listStyle = shelf("Quick picks", ShelfLayout.LIST)

        assertEquals(listStyle, findQuickPicksShelf(listOf(cardStyle, listStyle)))
    }

    @Test
    fun `recents and listen again are not misclassified as quick picks`() {
        assertFalse(isQuickPicksShelf(shelf("Recents", ShelfLayout.LIST)))
        assertFalse(isQuickPicksShelf(shelf("Recently played", ShelfLayout.LIST)))
        assertFalse(isQuickPicksShelf(shelf("Listen again", ShelfLayout.LIST)))
        assertNull(findQuickPicksShelf(listOf(shelf("Recents", ShelfLayout.LIST))))
    }

    @Test
    fun `shelf keys use the existing title plus original index scheme`() {
        val first = shelf("Same title")
        val second = shelf("Same title")

        assertEquals("Same title0", homeShelfKey(first, 0))
        assertEquals("Same title1", homeShelfKey(second, 1))
        assertTrue(homeShelfKey(first, 0) != homeShelfKey(second, 1))
    }

    @Test
    fun `view all is available for long shelves or linked continuation pages`() {
        assertFalse(homeShelfShowAll(shelf("Short")))
        assertTrue(
            homeShelfShowAll(
                shelf("Long").copy(items = List(7) { item("Song $it", "id-$it") }),
            ),
        )
        assertTrue(homeShelfShowAll(shelf("Linked").copy(moreBrowseId = "browse-id")))
        assertTrue(homeShelfShowAll(shelf("Linked").copy(moreParams = "params")))
    }
}
