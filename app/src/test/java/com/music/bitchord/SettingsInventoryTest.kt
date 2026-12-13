package com.music.bitchord

import android.content.SharedPreferences
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.MusicBarStyle
import com.music.bitchord.data.settings.NavbarStyle
import com.music.bitchord.data.settings.PlayerBackgroundMode
import com.music.bitchord.data.settings.PlayerLayoutStyle
import com.music.bitchord.ui.navigation.AppNavigator
import com.music.bitchord.ui.navigation.AppRoute
import com.music.bitchord.ui.screens.SettingsCategory
import com.music.bitchord.ui.screens.settings.SettingDestination
import com.music.bitchord.ui.screens.settings.SettingsInventory
import com.music.bitchord.ui.screens.settings.SupportPromptScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsInventoryTest {

    @Test
    fun allSettingIdsAreUnique() {
        val ids = SettingsInventory.entries.map { it.id }
        val duplicates = ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        assertTrue("Duplicate setting IDs found: $duplicates", duplicates.isEmpty())
    }

    @Test
    fun allPreferenceKeysAreUnique() {
        val keys = SettingsInventory.entries.mapNotNull { it.preferenceKey }
        val duplicates = keys.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        assertTrue("Duplicate preference keys found: $duplicates", duplicates.isEmpty())
    }

    @Test
    fun everySettingBelongsToSinglePrimaryCategory() {
        val byId = SettingsInventory.entries.groupBy { it.id }
        byId.forEach { (id, items) ->
            assertEquals("Setting '$id' must belong to exactly one category", 1, items.size)
        }
    }

    @Test
    fun canonicalPlacementsMatchArchitecture() {
        assertEquals(
            SettingsCategory.PLAYBACK,
            SettingsInventory.byId("crossfade_seconds")?.category,
        )
        assertEquals(
            SettingsCategory.INTEGRATIONS,
            SettingsInventory.byId("sources_management")?.category,
        )
        assertEquals(
            SettingsCategory.INTEGRATIONS,
            SettingsInventory.byId("spotify_canvas_auth")?.category,
        )
        assertEquals(
            SettingsCategory.DEVICE_INTEGRATION,
            SettingsInventory.byId("system_equalizer")?.category,
        )
        assertEquals(
            SettingsCategory.MODULES,
            SettingsInventory.byId("installed_addons")?.category,
        )
        assertEquals(
            SettingDestination.Route(AppRoute.Sources),
            SettingsInventory.byId("sources_management")?.destination,
        )
    }

    @Test
    fun searchReturnsNoDuplicateResults() {
        val queries = listOf(
            "eq",
            "usb",
            "canvas",
            "spotify",
            "glass",
            "cache",
            "backup",
            "crossfade",
            "modules",
            "sources",
            "music bar",
            "navbar",
            "player ui",
            "scallop",
            "support",
            "gradient",
            "frosted",
            "",
        )
        queries.forEach { q ->
            val results = SettingsInventory.search(q) { resId ->
                // Deterministic placeholder resolution combining resource id and query matching via keywords/titles.
                "res_$resId"
            }
            val uniqueIds = results.map { it.id }.toSet()
            assertEquals(
                "Duplicate search results for query '$q'",
                uniqueIds.size,
                results.size,
            )
        }
        assertTrue(SettingsInventory.search("") { "res_$it" }.isEmpty())
    }

    @Test
    fun appNavigatorDeduplicatesSettingsHubRoutes() {
        val navigator = AppNavigator(detailDepth = { 0 }, popDetail = { false }, clearDetails = {})
        navigator.push(AppRoute.SettingsDashboard)
        navigator.push(AppRoute.Settings)
        navigator.push(AppRoute.SettingsSection(SettingsCategory.PLAYBACK))
        navigator.push(AppRoute.Settings)
        assertEquals(3, navigator.entries.size)
        assertEquals(AppRoute.Settings, navigator.visibleRoute())

        navigator.push(AppRoute.Profile(developerSpace = true))
        navigator.push(AppRoute.SettingsDashboard)
        assertEquals(4, navigator.entries.size)
        assertEquals(AppRoute.SettingsDashboard, navigator.visibleRoute())
    }

    @Test
    fun customizationEnumsParseSafelyWithFallback() {
        assertEquals(MusicBarStyle.EXPRESSIVE, MusicBarStyle.fromSetting("expressive"))
        assertEquals(MusicBarStyle.CLASSIC, MusicBarStyle.fromSetting("unknown_value"))
        assertEquals(NavbarStyle.DOCK, NavbarStyle.fromSetting("DOCK"))
        assertEquals(NavbarStyle.CAPSULE, NavbarStyle.fromSetting(null))
        assertEquals(PlayerLayoutStyle.M3_SCALLOP, PlayerLayoutStyle.fromSetting("m3_scallop"))
        assertEquals(PlayerLayoutStyle.CLASSIC, PlayerLayoutStyle.fromSetting(""))
        assertEquals(PlayerBackgroundMode.GRADIENT, PlayerBackgroundMode.fromSetting("gradient"))
        assertEquals(PlayerBackgroundMode.ARTWORK, PlayerBackgroundMode.fromSetting("invalid"))
    }

    @Test
    fun customizationPreferencesLoadAndClampCorrectly() {
        val backing = mutableMapOf<String, Any?>(
            "music_bar_style" to "FROSTED",
            "music_bar_blur_enabled" to false,
            "music_bar_blur_intensity" to 99f,
            "frosted_music_bar" to true,
            "music_bar_transparency" to 0.05f,
            "music_bar_corner_radius" to 120f,
            "music_bar_accent_tint" to true,
            "navbar_style" to "MINIMAL",
            "player_layout_style" to "ASYMMETRIC",
            "player_background_mode" to "ACCENT",
            "animated_player_gradient" to true,
            "support_prompt_enabled" to true,
            "support_prompt_dismissed" to false,
            "support_prompt_interval_days" to 1,
        )
        AppSettings.loadCustomizationPrefs(InMemorySharedPrefs(backing))
        assertEquals(MusicBarStyle.FROSTED, AppSettings.musicBarStyle.value)
        assertFalse(AppSettings.musicBarBlurEnabled.value)
        assertEquals(32f, AppSettings.musicBarBlurIntensity.value)
        assertTrue(AppSettings.frostedMusicBar.value)
        assertEquals(0.25f, AppSettings.musicBarTransparency.value)
        assertEquals(32f, AppSettings.musicBarCornerRadius.value)
        assertTrue(AppSettings.musicBarAccentTint.value)
        assertEquals(NavbarStyle.MINIMAL, AppSettings.navbarStyle.value)
        assertEquals(PlayerLayoutStyle.ASYMMETRIC, AppSettings.playerLayoutStyle.value)
        assertEquals(PlayerBackgroundMode.ACCENT, AppSettings.playerBackgroundMode.value)
        assertTrue(AppSettings.animatedPlayerGradient.value)
        assertTrue(AppSettings.supportPromptEnabled.value)
        assertEquals(3, AppSettings.supportPromptIntervalDays.value)
    }

    @Test
    fun supportPromptSchedulerRespectsPlaybackAndDismissal() {
        val day = 24L * 60L * 60L * 1000L
        val t0 = 1_000_000_000L
        assertFalse(
            SupportPromptScheduler.shouldShowReminder(
                enabled = false,
                dismissed = false,
                lastShownMs = 0L,
                intervalDays = 14,
                nowMs = t0,
                isPlaying = false,
                playerExpanded = false,
            ),
        )
        assertFalse(
            SupportPromptScheduler.shouldShowReminder(
                enabled = true,
                dismissed = true,
                lastShownMs = 0L,
                intervalDays = 14,
                nowMs = t0,
                isPlaying = false,
                playerExpanded = false,
            ),
        )
        assertFalse(
            SupportPromptScheduler.shouldShowReminder(
                enabled = true,
                dismissed = false,
                lastShownMs = 0L,
                intervalDays = 14,
                nowMs = t0,
                isPlaying = true,
                playerExpanded = false,
            ),
        )
        assertFalse(
            SupportPromptScheduler.shouldShowReminder(
                enabled = true,
                dismissed = false,
                lastShownMs = t0,
                intervalDays = 14,
                nowMs = t0 + 13 * day,
                isPlaying = false,
                playerExpanded = false,
            ),
        )
        assertTrue(
            SupportPromptScheduler.shouldShowReminder(
                enabled = true,
                dismissed = false,
                lastShownMs = t0,
                intervalDays = 14,
                nowMs = t0 + 14 * day,
                isPlaying = false,
                playerExpanded = false,
            ),
        )
    }

    private class InMemorySharedPrefs(
        private val map: MutableMap<String, Any?>,
    ) : SharedPreferences {
        override fun getAll(): MutableMap<String, *> = map
        override fun getString(key: String?, defValue: String?): String? = map[key] as? String ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = defValues
        override fun getInt(key: String?, defValue: Int): Int = map[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = map[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = map[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = map.containsKey(key)
        override fun edit(): SharedPreferences.Editor = throw UnsupportedOperationException()
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    }
}
