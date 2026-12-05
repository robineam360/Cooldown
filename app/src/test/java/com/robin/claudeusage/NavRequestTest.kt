package com.robin.claudeusage

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.robin.claudeusage.notify.PinnedTaps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** CCBG-113 (Tap Stack): the intent → navigation request mapping cold launch and onNewIntent share. */
@RunWith(RobolectricTestRunner::class)
class NavRequestTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private fun intent() = Intent(context, MainActivity::class.java)

    @Test fun noExtrasIsNoRequest() {
        assertNull(NavRequest.of(1L, intent()))
        assertNull(NavRequest.of(1L, null))
        assertNull(NavRequest.of(1L, null, false, null, false))
        // An unknown settings value names no target either.
        assertNull(NavRequest.of(1L, null, false, "elsewhere", false))
    }

    @Test fun profileOpensThatAccount() {
        val r = NavRequest.of(1L, intent().putExtra(PinnedTaps.EXTRA_PROFILE, "work"))!!
        assertEquals("work", r.profileKey)
        assertTrue(r.explicitProfile)
        assertFalse(r.summaryAll || r.openAlwaysOn || r.openAccounts || r.refresh)
    }

    @Test fun summaryAllOpensAll() {
        val r = NavRequest.of(1L, intent().putExtra(PinnedTaps.EXTRA_SUMMARY_ALL, true))!!
        assertTrue(r.summaryAll)
        assertFalse(r.explicitProfile)
        assertNull(NavRequest.of(1L, intent().putExtra(PinnedTaps.EXTRA_SUMMARY_ALL, false)))
    }

    @Test fun settingsAlwaysOn() {
        val r = NavRequest.of(1L, intent().putExtra(PinnedTaps.EXTRA_SETTINGS, PinnedTaps.SETTINGS_ALWAYS_ON))!!
        assertTrue(r.openAlwaysOn)
        assertFalse(r.openAccounts)
    }

    @Test fun settingsAccounts() {
        val r = NavRequest.of(1L, intent().putExtra(PinnedTaps.EXTRA_SETTINGS, PinnedTaps.SETTINGS_ACCOUNTS))!!
        assertTrue(r.openAccounts)
        assertFalse(r.openAlwaysOn)
    }

    @Test fun refreshIsARequest() {
        val r = NavRequest.of(1L, intent().putExtra(NavRequest.EXTRA_REFRESH, true))!!
        assertTrue(r.refresh)
        assertNull(r.profileKey)
    }

    @Test fun twoIdenticalRequestsInARowAreDistinct() {
        val first = NavRequest.of(1L, intent().putExtra(PinnedTaps.EXTRA_PROFILE, "work"))!!
        val second = NavRequest.of(2L, intent().putExtra(PinnedTaps.EXTRA_PROFILE, "work"))!!
        // Same target, new id: the second tap still re-applies it.
        assertEquals(first.copy(id = 0L), second.copy(id = 0L))
        assertNotEquals(first, second)
    }

    /** CCBG-121 (Recreation Reset): the counter survives a recreation, so the app body's key doesn't change. */
    @Test fun theRequestCounterSurvivesRecreation() {
        assertEquals(0L, NavRequest.restoredSeq(null))
        assertEquals(0L, NavRequest.restoredSeq(android.os.Bundle()))
        val saved = android.os.Bundle().apply { putLong(NavRequest.STATE_SEQ, 3L) }
        assertEquals(3L, NavRequest.restoredSeq(saved))
        assertEquals(0L, NavRequest.restoredSeq(android.os.Bundle().apply { putLong(NavRequest.STATE_SEQ, -5L) }))
    }

    @Test fun tapIntentsReuseTheOpenScreen() {
        val flags = NavRequest.openApp(context).flags
        assertEquals(NavRequest.TAP_FLAGS, flags and NavRequest.TAP_FLAGS)
        assertTrue(flags and Intent.FLAG_ACTIVITY_SINGLE_TOP != 0)
        assertTrue(flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0)
    }
}
