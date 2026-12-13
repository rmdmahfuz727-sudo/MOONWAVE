package com.music.bitchord.ui.screens

import androidx.compose.ui.unit.dp
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.ShelfLayout
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.TopPick
import com.music.bitchord.data.model.TopPickKind
import com.music.bitchord.data.model.UserPlaylist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeHeroCarouselTest {

    private fun song(id: String, art: String? = "https://img/$id.jpg") = Song(
        videoId = id,
        title = "Title $id",
        artist = "Artist $id",
        thumbnailUrl = art,
    )

    private fun shelf(title: String, items: List<ShelfItem>) =
        HomeShelf(title = title, items = items, layout = ShelfLayout.CARDS)

    @Test
    fun `hero slides lead with continue, replay, then gacha when available`() {
        val replay = ReplayYearBadge(
            year = 2026,
            artworkUrl = "https://img/top.jpg",
            contentDescription = "Replay",
            onOpen = {},
        )
        val slides = buildHeroSlides(
            continueSong = song("c1"),
            isCurrentSessionSong = true,
            replayYear = replay,
            gachaPool = listOf(song("g1"), song("g2"), song("g3"), song("g4")),
            topPicks = listOf(
                TopPick(
                    kind = TopPickKind.LATEST_RELEASE,
                    title = "Album",
                    artistName = "Artist",
                    images = listOf("https://img/a1.jpg"),
                    browseId = "MPREb_1",
                ),
            ),
            shelves = listOf(
                shelf(
                    "R&B & soul",
                    listOf(
                        ShelfItem("Track 1", "Artist 1", "https://img/t1.jpg", videoId = "v1", browseId = null),
                    ),
                ),
            ),
            userPlaylists = listOf(
                UserPlaylist("PL1", "Late Night", "12 songs", "https://img/p1.jpg"),
            ),
        )

        assertTrue(slides[0] is HeroSlide.Continue)
        assertTrue((slides[0] as HeroSlide.Continue).isActiveSession)
        assertTrue(slides[1] is HeroSlide.Replay)
        assertTrue(slides[2] is HeroSlide.Gacha)
        assertTrue(slides.any { it is HeroSlide.TopPickSlide })
        assertTrue(slides.any { it is HeroSlide.ShelfPick && it.reasonType == HeroSlide.ShelfPick.ReasonType.FROM_PLAYLISTS })
    }

    @Test
    fun `gacha card is omitted when pool has fewer than 4 songs`() {
        val slides = buildHeroSlides(
            continueSong = song("c1"),
            isCurrentSessionSong = false,
            replayYear = null,
            gachaPool = listOf(song("g1"), song("g2"), song("g3")),
            topPicks = emptyList(),
            shelves = emptyList(),
            userPlaylists = emptyList(),
        )

        assertEquals(1, slides.size)
        assertFalse(slides.any { it is HeroSlide.Gacha })
    }

    @Test
    fun `continue song is not duplicated in shelf picks`() {
        val slides = buildHeroSlides(
            continueSong = song("v1"),
            isCurrentSessionSong = true,
            replayYear = null,
            gachaPool = emptyList(),
            topPicks = emptyList(),
            shelves = listOf(
                shelf(
                    "Quick picks",
                    listOf(
                        ShelfItem("Dup", "Artist", "https://img/v1.jpg", videoId = "v1", browseId = null),
                        ShelfItem("Fresh", "Artist 2", "https://img/v2.jpg", videoId = "v2", browseId = null),
                    ),
                ),
            ),
            userPlaylists = emptyList(),
        )

        val shelfPicks = slides.filterIsInstance<HeroSlide.ShelfPick>()
        assertEquals(1, shelfPicks.size)
        assertEquals("v2", shelfPicks.first().item.videoId)
    }

    @Test
    fun `hero height scales proportionally in portrait and landscape`() {
        val portrait = heroHeightFor(viewportWidth = 400.dp, viewportHeight = 874.dp)
        assertEquals(524.4f, portrait.value, 0.5f)

        val landscape = heroHeightFor(viewportWidth = 840.dp, viewportHeight = 420.dp)
        assertEquals(360f, landscape.value, 0.5f)
    }
}
