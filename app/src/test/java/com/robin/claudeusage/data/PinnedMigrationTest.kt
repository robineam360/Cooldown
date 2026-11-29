package com.robin.claudeusage.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * CCRM-122 (Third Account), rev C §2a (Q14): an install updated from v2.0. The group reads All; How many reads 2 where
 * v2.0's Second is stored and still exists, else 1; a fresh install reads 1. The old picks and the retired
 * status-ring / tap keys stay stored exactly as they were — nothing is migrated, nothing rewritten — so a downgrade to
 * v2.0 finds its own settings.
 */
@RunWith(RobolectricTestRunner::class)
class PinnedMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val prefs get() = context.getSharedPreferences("usage_cache", Context.MODE_PRIVATE)

    @Test
    fun `a fresh install starts on All and 1`() {
        val cache = UsageCache(context)
        assertEquals(SummaryFilter.ALL, cache.pinnedGroup())
        assertEquals(1, cache.pinnedCount())
        assertFalse(prefs.contains("pinnedGroup"))
        assertFalse(prefs.contains("pinnedCount"))
    }

    @Test
    fun `an install with a Second keeps its Duet - 2 - and nothing is written`() {
        val cache = UsageCache(context)
        val first = cache.registry().first()
        val second = cache.registry().all().first { it != first }
        prefs.edit()
            .putString("pinnedProfile", first.key)
            .putString("pinnedSecondProfile", second.key)
            .putString("statusRingShows", "higher")
            .putString("pinnedTapTarget", "provider")
            .apply()
        val before = prefs.all.toMap()

        assertEquals(SummaryFilter.ALL, cache.pinnedGroup())
        assertEquals(2, cache.pinnedCount())
        // Reading wrote nothing, and the v2.0 keys are untouched.
        assertEquals(before, prefs.all.toMap())
    }

    @Test
    fun `a Second that was removed, or equals First, reads 1`() {
        val cache = UsageCache(context)
        val first = cache.registry().first()
        prefs.edit().putString("pinnedProfile", first.key).putString("pinnedSecondProfile", "gone-key").apply()
        assertEquals(1, cache.pinnedCount())
        prefs.edit().putString("pinnedSecondProfile", first.key).apply()
        assertEquals(1, cache.pinnedCount())
    }

    @Test
    fun `a Second whose account was deleted counts as none - 1, kept as built`() {
        val cache = UsageCache(context)
        val first = cache.registry().first()
        val added = cache.registry().add("Extra")
        prefs.edit().putString("pinnedProfile", first.key).putString("pinnedSecondProfile", added.key).apply()
        assertEquals(2, cache.pinnedCount())
        cache.registry().remove(added.key)
        // The stored key is still there, but it no longer resolves: the default is 1, not the v2.0 Duet's 2.
        assertEquals(added.key, prefs.getString("pinnedSecondProfile", null))
        assertEquals(1, cache.pinnedCount())
    }

    @Test
    fun `a tapped chip wins over the default, and the group is its own key`() {
        val cache = UsageCache(context)
        val first = cache.registry().first()
        val second = cache.registry().all().first { it != first }
        prefs.edit().putString("pinnedSecondProfile", second.key).apply()
        cache.setPinnedCount(3)
        assertEquals(3, cache.pinnedCount())
        cache.setPinnedCount(1)
        assertEquals(1, cache.pinnedCount())

        cache.setSummaryFilter(SummaryFilter.PERSONAL)
        assertEquals(SummaryFilter.ALL, cache.pinnedGroup()) // the Summary's filter never moves the notification's group
        cache.setPinnedGroup(SummaryFilter.WORK)
        assertEquals(SummaryFilter.WORK, cache.pinnedGroup())
        assertEquals("personal", cache.summaryFilterStored()) // and the notification's group never moves the Summary's
    }
}
