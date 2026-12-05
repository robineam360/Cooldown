package com.robin.claudeusage

import android.content.Context
import android.content.Intent
import com.robin.claudeusage.notify.PinnedTaps

/**
 * CCBG-113 (Tap Stack): what a tap from outside the app (the notification, a reset ping, a widget, a shortcut) asks
 * MainActivity to show. A cold launch reads it in onCreate; a tap while the app is open arrives in onNewIntent and
 * re-opens the app body on it, exactly as the cold launch would have shown it. [id] is new per request, so the same
 * target twice in a row still applies the second time.
 *
 * Null from [of] means the intent names no target (the launcher icon, the Strip widget): the app opens as it was.
 */
data class NavRequest(
    val id: Long,
    /** The account named by the "profile" extra (CCRM-2), or null. */
    val profileKey: String?,
    /** CCRM-124 (Tap to All): the All tab with All selected for this visit. */
    val summaryAll: Boolean,
    /** CCRM-122 (Third Account): Settings › Alerts › Always-on notification. */
    val openAlwaysOn: Boolean,
    /** CCRM-123 (Widget Group Filter): Settings › Accounts. */
    val openAccounts: Boolean,
    /** CCRM-33 (App Shortcuts): a manual poll of every account. */
    val refresh: Boolean,
) {
    /** A launch that names an account opens that account, never the All tab (CCRM-98 (Summary Tab)). */
    val explicitProfile: Boolean get() = profileKey != null

    companion object {
        const val EXTRA_REFRESH = "refresh"

        /**
         * CCBG-121 (Recreation Reset): the saved-state key of the request counter. A recreation (dark mode, font scale,
         * locale) must keep the counter, or the app body's key changes and every saved screen, tab and visit is dropped.
         */
        const val STATE_SEQ = "navSeq"

        /** The counter a new activity instance starts from: the saved one after a recreation, else 0 (fresh launch). */
        fun restoredSeq(saved: android.os.Bundle?): Long = saved?.getLong(STATE_SEQ, 0L)?.coerceAtLeast(0L) ?: 0L

        /** The pure mapping from an intent's extras; unit-tested. */
        fun of(id: Long, profile: String?, summaryAll: Boolean, settings: String?, refresh: Boolean): NavRequest? {
            val alwaysOn = settings == PinnedTaps.SETTINGS_ALWAYS_ON
            val accounts = settings == PinnedTaps.SETTINGS_ACCOUNTS
            if (profile == null && !summaryAll && !alwaysOn && !accounts && !refresh) return null
            return NavRequest(id, profile, summaryAll, alwaysOn, accounts, refresh)
        }

        fun of(id: Long, intent: Intent?): NavRequest? = intent?.let {
            of(
                id,
                it.getStringExtra(PinnedTaps.EXTRA_PROFILE),
                it.getBooleanExtra(PinnedTaps.EXTRA_SUMMARY_ALL, false),
                it.getStringExtra(PinnedTaps.EXTRA_SETTINGS),
                it.getBooleanExtra(EXTRA_REFRESH, false),
            )
        }

        /**
         * Every intent from outside into MainActivity: with the manifest's singleTop, CLEAR_TOP + SINGLE_TOP hand the
         * tap to the open MainActivity (onNewIntent) instead of stacking a second one, and close anything above it.
         */
        fun openApp(context: Context): Intent =
            Intent(context, MainActivity::class.java).addFlags(TAP_FLAGS)

        const val TAP_FLAGS =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
}
