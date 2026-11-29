package com.robin.claudeusage.notify

import com.robin.claudeusage.data.PinnedPick

/**
 * CCRM-124 (Tap to All), wireframe 2026-11-29 §4a (rev C, as decided 2026-11-29): where each part of the always-on
 * notification goes. "Tapping a number opens" is gone — every tap opens Cooldown. Pure, so `PinnedTapsTest` pins which
 * PendingIntent each view gets; [PinnedNotification] turns the plan into intents.
 *
 * - One account shown (How many 1, a group of one, one signed-in account): the whole content opens that account.
 * - Two or three: anywhere opens the All tab with All selected for that visit; a 5h ring opens the account drawn on
 *   it at build time (each ring's PendingIntent carries its own account — nothing resolves "First" when the tap lands).
 * - Group empty: the body keeps the multi-account target (the All tab); a labelled "Choose group" action opens
 *   Settings › Alerts › Always-on notification (Astra delta 2).
 * - "Refresh" is unchanged.
 */
object PinnedTaps {

    /** MainActivity's extras. "profile" opens that account (as since CCRM-2). */
    const val EXTRA_PROFILE = "profile"
    /** Open on the All tab with All selected for this visit; the remembered Summary filter is not rewritten. */
    const val EXTRA_SUMMARY_ALL = "summaryAll"
    /** Open Settings at a section: [SETTINGS_ALWAYS_ON] or [SETTINGS_ACCOUNTS]. */
    const val EXTRA_SETTINGS = "settings"
    const val SETTINGS_ALWAYS_ON = "alwaysOn"
    /** Settings › Accounts: an emptied group's Strip widget (CCRM-123 (Widget Group Filter)). */
    const val SETTINGS_ACCOUNTS = "accounts"

    /** The empty-group notification's action label. */
    const val CHOOSE_GROUP = "Choose group"

    sealed interface Target {
        data class Account(val key: String) : Target
        data object All : Target
        data object GroupSetting : Target
    }

    /**
     * [content] is the notification's content intent (the whole content where no view claims the tap); [rows] the
     * target set on each collapsed row and expanded header, by rank; [rings] each rank's ring box target (a ring that
     * is drawn — a no-5h account has none); [action] the extra notification action, or null.
     */
    data class Plan(
        val content: Target,
        val rows: List<Target>,
        val rings: List<Target>,
        val action: Target?,
    )

    fun plan(shown: PinnedPick.Shown): Plan = when {
        shown.empty -> Plan(Target.All, emptyList(), emptyList(), Target.GroupSetting)
        shown.single -> Plan(Target.Account(shown.keys.first()), emptyList(), emptyList(), null)
        else -> Plan(
            content = Target.All,
            rows = shown.expanded.map { Target.All },
            rings = shown.expanded.map { Target.Account(it) },
            action = null,
        )
    }

    /**
     * The request code of a target's PendingIntent. **`PendingIntent` identity ignores the extras**, so each account
     * slot needs its own code or `FLAG_UPDATE_CURRENT` would rewrite one ring's account with another's. `NOTIF_ID` is
     * the refresh broadcast's; account ranks take `NOTIF_ID + 10 + rank` (as the per-half codes always did), All
     * `+ 30` and the group setting `+ 40`. The old provider-app codes (`+ 20 + slot`) are retired.
     */
    fun requestCode(target: Target, rank: Int = 0): Int = when (target) {
        is Target.Account -> PinnedNotification.NOTIF_ID + 10 + rank
        Target.All -> PinnedNotification.NOTIF_ID + 30
        Target.GroupSetting -> PinnedNotification.NOTIF_ID + 40
    }

    /**
     * The Intent's `data` for a target, `cooldown://account/<key>` for an account, else null. Unlike the extras,
     * `Intent.filterEquals` compares the data, so the account is part of the PendingIntent's identity: after a reorder
     * rank 0's code with the new account's Uri is a different PendingIntent, never the old one rewritten in place
     * (an in-flight tap cannot land on the account newly at that rank). The request codes stay the rank's.
     */
    fun dataUri(target: Target): String? = when (target) {
        is Target.Account -> "cooldown://account/" + java.net.URLEncoder.encode(target.key, "UTF-8")
        Target.All, Target.GroupSetting -> null
    }
}
