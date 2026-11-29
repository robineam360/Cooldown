package com.robin.claudeusage

import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.navigationBars
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.robin.claudeusage.ui.appDark
import com.robin.claudeusage.ui.GrammarRingBox
import com.robin.claudeusage.ui.LocalUsageEndMark
import com.robin.claudeusage.ui.UsageEndMark
import com.robin.claudeusage.data.StatusIconChoice
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import com.robin.claudeusage.data.SyntheticSeries
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import com.robin.claudeusage.data.Headline
import com.robin.claudeusage.data.SummaryRank
import com.robin.claudeusage.ui.PaceText
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.TextButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.browser.customtabs.CustomTabsIntent
import com.robin.claudeusage.channel.Channel
import com.robin.claudeusage.data.ApiClient
import com.robin.claudeusage.data.AuthState
import com.robin.claudeusage.data.CodexDeviceSignIn
import com.robin.claudeusage.data.CredentialStoreOpener
import com.robin.claudeusage.data.OAuthSignIn
import com.robin.claudeusage.data.Profile
import com.robin.claudeusage.data.AccountEmail
import com.robin.claudeusage.data.ProfileRegistry
import com.robin.claudeusage.data.Projection
import com.robin.claudeusage.data.ErrorKind
import com.robin.claudeusage.data.Provider
import com.robin.claudeusage.data.QuickLinks
import com.robin.claudeusage.data.SignInExpiry
import com.robin.claudeusage.data.UsageCache
import com.robin.claudeusage.data.UsageRepository
import com.robin.claudeusage.data.source.AntigravitySource
import com.robin.claudeusage.diag.AppLog
import com.robin.claudeusage.ui.AccountStatusLine
import com.robin.claudeusage.ui.ChartOrientation
import com.robin.claudeusage.ui.ChartSize
import com.robin.claudeusage.ui.ContentColumn
import com.robin.claudeusage.ui.Density
import com.robin.claudeusage.ui.ContentMaxWidth
import com.robin.claudeusage.ui.DeviceCodeCopy
import com.robin.claudeusage.ui.DeviceCodeStage
import com.robin.claudeusage.ui.DragHandle
import com.robin.claudeusage.ui.Fmt
import com.robin.claudeusage.ui.Motion
import com.robin.claudeusage.ui.Palette
import com.robin.claudeusage.ui.ProvenanceNote
import com.robin.claudeusage.ui.ProviderMark
import com.robin.claudeusage.ui.WideMaxWidth
import com.robin.claudeusage.ui.hasTwoColumns
import com.robin.claudeusage.ui.reorderAccessibility
import com.robin.claudeusage.ui.reorderRowTransform
import com.robin.claudeusage.ui.rememberReorderDragState
import com.robin.claudeusage.work.Polling
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val FEEDBACK_EMAIL = "robin@eam360.com"

/** CCRM-89 (Privacy Policy): the policy on main, which Step 6 writes. */
internal const val PRIVACY_POLICY_URL = "https://github.com/robineam360/Cooldown/blob/main/docs/privacy.md"

private const val DEBUG_UNLOCK_TAPS = 7

// CCRM-26 (Quick Links) destinations now live in the per-provider table
// com.robin.claudeusage.data.QuickLinks (CCRM-57 (Provider Plumbing)) — the main
// screen's error notice reads the same table for its "is it them?" button, and
// CCRM-65 (Accounts Redesign)'s Dashboard/Settings action cell reads
// QuickLinks.accountUrl directly. The status link no longer lives on the card at
// all: it only ever surfaces from MainActivity's error notice now.

/**
 * CCRM-61 (Settings Diet), built to `design/settings-diet-wireframe.html` section 1:
 * four swipeable tabs — Accounts, Alerts, Appearance, More — over a
 * [HorizontalPager], replacing the old thirteen-section single scroll. Copies the
 * tab/pager wiring [MainActivity]'s `ProfileTabs` already uses: [rememberPagerState],
 * a coroutine-driven `animateScrollToPage` on tab tap, the indicator following the
 * pager. Unlike that strip, the four tab labels don't carry a per-account accent
 * colour, so there's no cross-fade to guard against and the default [TabRow]
 * indicator is used as-is.
 */
@Composable
fun SettingsScreen(
    repo: UsageRepository,
    /** The resolved 24-hour flag, for rendering examples — the mode is [timeFormat]. */
    use24h: Boolean,
    /** CCRM-29 (Display Mode): "system" / "light" / "dark", hoisted to the App root. */
    themeMode: String,
    onThemeMode: (String) -> Unit,
    /** CCRM-29 (Display Mode): "system" / "12" / "24", hoisted likewise. */
    timeFormat: String,
    onTimeFormat: (String) -> Unit,
    /**
     * CCRM-22 (Used or Left), grown by CCRM-100 (Vs Pace Display) to three values —
     * hoisted like use24h so the main screen recomposes.
     */
    usageMode: PaceText.Mode,
    onUsageMode: (PaceText.Mode) -> Unit,
    /** CCRM-103 (Hybrid Notification): Appearance › Usage end mark, hoisted like [usageMode]. */
    usageEndMark: UsageEndMark,
    onUsageEndMark: (UsageEndMark) -> Unit,
    /** CCRM-23 (Reset Display) — same hoisting for which reset form leads. */
    resetClock: Boolean,
    onResetClock: (Boolean) -> Unit,
    /**
     * CCRM-43 (Bar Pace Marks): one toggle since CCRM-61 (Settings Diet) merged the
     * in-app and notification switches. Hoisted so flipping it recomposes the usage
     * screen's bars behind this one.
     */
    showOverPace: Boolean,
    onShowOverPace: (Boolean) -> Unit,
    /**
     * CCRM-72 (Main Screen Redesign): *Comfortable* / *Compact*, global and hoisted to
     * the App root like [showOverPace] — the main screen's cards redraw behind this one.
     */
    density: Density,
    onDensity: (Density) -> Unit,
    /** CCRM-75 (Chart Height): *Small* / *Medium* / *Large*, hoisted the same way. */
    chartSize: ChartSize,
    onChartSize: (ChartSize) -> Unit,
    /** CCRM-77 (Transposed Chart): *Time across* / *Time down*, hoisted the same way. */
    chartOrientation: ChartOrientation,
    onChartOrientation: (ChartOrientation) -> Unit,
    themeName: String,
    onTheme: (String) -> Unit,
    debugUnlocked: Boolean,
    onDebugUnlock: () -> Unit,
    /** CCRM-113 (Sample Port): the sample's three accounts are showing — [repo] is its in-memory twin. */
    sample: Boolean = false,
    onEnterSample: () -> Unit = {},
    onExitSample: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val cacheSettings = repo.cacheSettings()
    // Bumped when an account is added, renamed or removed, so the list and every label
    // elsewhere on this screen refresh. CCRM-6 (Multi-Account) made the account list itself
    // mutable, so this now gates the list too, not only the labels.
    var namesTick by remember { mutableIntStateOf(0) }
    val profiles = remember(namesTick) { repo.profiles() }
    val labels = remember(namesTick) { profiles.associateWith { cacheSettings.profileLabel(it) } }
    // Which account's ⋮ sheet or dialog is open, and which kind.
    var renaming by remember { mutableStateOf<Profile?>(null) }
    var removing by remember { mutableStateOf<Profile?>(null) }
    // CCRM-65 (Accounts Redesign): Details… lives here too, for the same reason —
    // it should survive the card recomposing under it.
    var detailing by remember { mutableStateOf<Profile?>(null) }
    // CCRM-14 (Clear History): the ⋮ menu's "Clear usage history…" confirm, hoisted with
    // the other two for the same reason.
    var clearingHistory by remember { mutableStateOf<Profile?>(null) }
    val accountScope = rememberCoroutineScope()
    // The Add-sheet rule (Robin 2026-11-11, both platforms): a cancelled or ended sign-in on an account the sheet just
    // minted removes it — no card, no tag. A re-sign-in of an account that already signed in is never touched.
    val abandon: (Profile) -> Unit = { p ->
        accountScope.launch {
            if (repo.abandonProfile(p)) {
                namesTick++
                Shortcuts.publish(context)
            }
        }
    }

    var showAddSheet by remember { mutableStateOf(false) }
    // CCRM-56 (Provider Identity): the account the sheet just minted, so its
    // card starts sign-in itself the moment it mounts.
    var autoStartProfileKey by remember { mutableStateOf<String?>(null) }
    // CCRM-71 (Account Order): the reorder sheet, entered from the button beside
    // "+ Add account" — see the accountsTab block below.
    var showReorderSheet by remember { mutableStateOf(false) }

    // --- Accounts tab ---
    val accountsTab: @Composable () -> Unit = {
        SectionLabel("Accounts")
        // CCBG-50 (Degraded Store Notice), wireframe rev B §3: above the first card, full
        // width, since this is where you would sign in.
        DegradedStoreNotice(use24h, Modifier.fillMaxWidth().padding(bottom = 12.dp))
        if (hasTwoColumns()) {
            // At the inner screen's width the cards alternate left/right (1st left,
            // 2nd right, …) rather than splitting into two independent lists — with
            // only two or three accounts a subject split would leave one column empty.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    for ((index, profile) in profiles.withIndex()) {
                        if (index % 2 != 0) continue
                        key(profile.key) {
                            TokenCard(
                                repo, profile, use24h,
                                label = labels.getValue(profile),
                                canRemove = profiles.size > 1,
                                onRename = { renaming = profile },
                                onRemove = { removing = profile },
                                onDetails = { detailing = profile },
                                onClearHistory = { clearingHistory = profile },
                                autoStartSignIn = profile.key == autoStartProfileKey,
                                onAbandon = { abandon(profile) },
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    for ((index, profile) in profiles.withIndex()) {
                        if (index % 2 != 1) continue
                        key(profile.key) {
                            TokenCard(
                                repo, profile, use24h,
                                label = labels.getValue(profile),
                                canRemove = profiles.size > 1,
                                onRename = { renaming = profile },
                                onRemove = { removing = profile },
                                onDetails = { detailing = profile },
                                onClearHistory = { clearingHistory = profile },
                                autoStartSignIn = profile.key == autoStartProfileKey,
                                onAbandon = { abandon(profile) },
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        } else {
            for (profile in profiles) {
                // Keyed on the account, not on its position: removing a card from the
                // middle would otherwise shift every card below it onto the state of
                // its neighbour — a signed-in card showing the next account's sign-in
                // step.
                key(profile.key) {
                    TokenCard(
                        repo, profile, use24h,
                        label = labels.getValue(profile),
                        canRemove = profiles.size > 1,
                        onRename = { renaming = profile },
                        onRemove = { removing = profile },
                        onDetails = { detailing = profile },
                        onClearHistory = { clearingHistory = profile },
                        autoStartSignIn = profile.key == autoStartProfileKey,
                                onAbandon = { abandon(profile) },
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        // CCRM-6 (Multi-Account): the card appears immediately with a positional default
        // label, in its familiar not-signed-in state — no name-first dialog, because the
        // next tap the user wants is "Sign in on this phone". Renaming is a later thought.
        // CCRM-56 (Provider Identity), decision 5: the sheet picks the provider now too.
        // CCRM-71 (Account Order): "Reorder" rides beside it, list-level actions kept
        // together — hidden outright with one account, since there's nothing to order.
        if (sample) {
            // CCRM-113 (Sample Port): "+ Add account" and "Reorder" give way to an outlined "Exit sample data".
            OutlinedButton(
                onClick = onExitSample,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Exit sample data") }
        } else if (profiles.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { showAddSheet = true },
                    modifier = Modifier.weight(1f),
                ) { Text("+ Add account") }
                TextButton(onClick = { showReorderSheet = true }) { Text("Reorder") }
            }
        } else {
            OutlinedButton(
                onClick = { showAddSheet = true },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("+ Add account") }
        }
        if (showAddSheet) {
            AddAccountSheet(
                onDismiss = { showAddSheet = false },
                onSample = {
                    showAddSheet = false
                    onEnterSample()
                },
                onPick = { provider, tag ->
                    // CCRM-110 (Account Tags): the account is created with the tag the sheet's control showed — and
                    // is provisional until its sign-in succeeds (a cancelled sign-in leaves no account and no tag).
                    val newProfile = repo.addProvisionalProfile(provider, tag)
                    namesTick++
                    Shortcuts.publish(context)
                    autoStartProfileKey = newProfile.key
                    showAddSheet = false
                },
            )
        }
        if (showReorderSheet) {
            ReorderAccountsSheet(
                repo = repo,
                profiles = profiles,
                labels = labels,
                onMoved = {
                    namesTick++
                    // CCRM-71 (Account Order): the same fan-out as a rename — the
                    // account order shows up in the shortcuts and the pinned
                    // notification too, not only the tab strips.
                    Shortcuts.publish(context)
                    com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
                },
                onDismiss = { showReorderSheet = false },
            )
        }
        // The old "Profile names" section lived here. Names are registry-owned now and each
        // card renames itself through ⋮ → Rename, so a second editor for the same field
        // would only raise the question of which one is authoritative.
    }

    // --- Alerts tab ---
    // CCRM-113 (Sample Port): one card in place of both sections — the real notification, status-bar icon, reset pings and
    // widgets are not the sample's to set.
    val sampleAlertsCard: @Composable () -> Unit = {
        SectionCard {
            Text("Off while the sample is open", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(2.dp))
            Text(
                "The always-on notification, the status-bar icon, reset pings and widgets show real accounts only. " +
                    "Exit the sample to set them up.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    val alwaysOnCard: @Composable () -> Unit = {
        SectionLabel("Always-on notification")
        SectionCard {
            var pinned by remember { mutableStateOf(cacheSettings.pinnedEnabled()) }
            var first by remember { mutableStateOf(cacheSettings.pinnedProfile()) }
            var second by remember { mutableStateOf(cacheSettings.pinnedSecondProfile()) }
            var tapTarget by remember { mutableStateOf(cacheSettings.pinnedTapTarget()) }
            var ringShows by remember { mutableStateOf(cacheSettings.statusRingShows()) }
            fun refreshPinned() {
                com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
            }
            ToggleRow(
                title = "Always-on usage notification",
                // CCBG-63 (Status Ring Wording), Robin 2026-11-02: "icon", since rev D's can be the Weekly bar.
                subtitle = "Silent and ongoing, with a status-bar icon. Nothing else " +
                    "posts on its own except the reset pings below.",
                checked = pinned,
            ) {
                pinned = it
                cacheSettings.setPinnedEnabled(it)
                refreshPinned()
            }
            if (pinned) {
                RowDivider()
                Text("Show accounts", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                // FlowRow, not Row: labels do not fit one line at any phone width, and
                // a plain Row would clip the last chip out of reach entirely. Lists
                // every registered account, signed in or not — this is Settings,
                // where accounts live, so the setting stays visible while an account
                // is signed out.
                val pinnedPickerDark = appDark()
                Text(
                    "First",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (p in profiles) {
                        FilterChip(
                            selected = first == p,
                            onClick = {
                                first = p
                                cacheSettings.setPinnedProfile(p)
                                // CCRM-62 (Duet Notification): the same account can't
                                // be both halves — if First just became what Second
                                // already was, Second collapses back to None.
                                if (second == p) {
                                    second = null
                                    cacheSettings.setPinnedSecondProfile(null)
                                }
                                refreshPinned()
                            },
                            label = { Text(labels.getValue(p)) },
                            leadingIcon = {
                                ProviderMark(
                                    p.provider,
                                    size = 14.dp,
                                    tint = Palette.color(Palette.accentName(cacheSettings, p), pinnedPickerDark),
                                )
                            },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Second · optional",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = second == null,
                        onClick = {
                            second = null
                            cacheSettings.setPinnedSecondProfile(null)
                            refreshPinned()
                        },
                        label = { Text("None") },
                    )
                    for (p in profiles) {
                        FilterChip(
                            selected = second == p,
                            // Picking the same account as First is refused outright —
                            // a Duet of one account said twice would say nothing.
                            enabled = p != first,
                            onClick = {
                                second = p
                                cacheSettings.setPinnedSecondProfile(p)
                                refreshPinned()
                            },
                            label = { Text(labels.getValue(p)) },
                            leadingIcon = {
                                ProviderMark(
                                    p.provider,
                                    size = 14.dp,
                                    tint = Palette.color(Palette.accentName(cacheSettings, p), pinnedPickerDark),
                                )
                            },
                        )
                    }
                }
                RowDivider()
                Text("Tapping a number opens", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                val firstProviderApp = first.provider
                val providerAppInstalled = remember(firstProviderApp) {
                    com.robin.claudeusage.notify.PinnedNotification.providerLaunchIntent(context, firstProviderApp) != null
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // The stored value "claude" from pre-multi-provider installs is
                    // read as "provider" (PinnedNotification.tapIntent).
                    for ((value, text) in listOf("app" to "Cooldown", "provider" to "That service's app")) {
                        FilterChip(
                            selected = tapTarget == value || (value == "provider" && tapTarget == "claude"),
                            onClick = {
                                tapTarget = value
                                cacheSettings.setPinnedTapTarget(value)
                                refreshPinned()
                            },
                            label = { Text(text) },
                        )
                    }
                }
                if ((tapTarget == "provider" || tapTarget == "claude") && !providerAppInstalled) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "The ${firstProviderApp.displayName} app isn't installed — taps " +
                            "open Cooldown instead.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                RowDivider()
                Text("Status-bar icon shows", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(4.dp))
                if (second == null) {
                    Text(
                        "One account, so there is nothing to choose",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    FilterChip(
                        selected = true,
                        enabled = false,
                        onClick = {},
                        label = { Text("First") },
                    )
                } else {
                    Spacer(Modifier.height(4.dp))
                    // FlowRow: three chips wrap rather than clip, and nothing inside a
                    // page may scroll horizontally against the pager.
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for ((value, text) in listOf(
                            UsageCache.RING_FIRST to "First",
                            UsageCache.RING_SECOND to "Second",
                            UsageCache.RING_HIGHER to "Whichever is higher",
                        )) {
                            FilterChip(
                                selected = ringShows == value,
                                onClick = {
                                    ringShows = value
                                    cacheSettings.setStatusRingShows(value)
                                    refreshPinned()
                                },
                                label = { Text(text) },
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "The 5h ring, or the Weekly bar where the account has no 5h or picks it, " +
                            "in that account's own colour.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            RowDivider()
            // Always shown, not gated on the toggle above: two channels are left —
            // pinned_usage_v2 and reset_alerts — and this is still the only way to
            // silence or hide either at the OS level.
            LinkRow("System notification settings", subtitle = "The two channels left") {
                context.startActivity(
                    Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                )
            }
        }
    }

    val resetPingsCard: @Composable () -> Unit = {
        SectionLabel("Reset pings")
        SectionCard {
            Text(
                "The one notification that still posts on its own. \"If busy\" pings " +
                    "only when that window had reached 80% before it reset.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            // Per account since CCRM-61 (Settings Diet): the reset ping is the only
            // standalone notification left, so this *is* the "which accounts may
            // interrupt me" control — there is no separate per-profile alerts toggle
            // above it any more to mean that.
            for ((index, profile) in profiles.withIndex()) {
                if (index > 0) RowDivider()
                Text(labels.getValue(profile), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(6.dp))
                // CCRM-121 (No 5h Hidden), §1e: no "5h reset" row on a plan with no 5h. Its stored mode
                // is kept (it could never fire) and the row returns if the plan gains a 5h.
                val pingData = repo.snapshot(profile).data
                if (fiveHourResetRowShown(pingData != null, pingData?.session != null)) {
                    ResetModeRow("5h reset", profile, "Session", cacheSettings)
                    Spacer(Modifier.height(8.dp))
                }
                ResetModeRow("Weekly reset", profile, "Weekly", cacheSettings)
            }
        }
    }

    // --- Appearance tab ---
    val themeTimeUsageRows: @Composable () -> Unit = {
        // CCRM-29 (Display Mode): a forced theme drives the Material scheme, the
        // chart's per-mode opacities and the status-bar icons together (via
        // LocalAppDark). The notification keeps following the system — its
        // backdrop is the shade's, not ours.
        Text(
            "Theme",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf(
                "system" to "System", "light" to "Light", "dark" to "Dark",
            )) {
                FilterChip(
                    selected = themeMode == value,
                    onClick = {
                        onThemeMode(value)
                        cacheSettings.setThemeMode(value)
                    },
                    label = { Text(text) },
                )
            }
        }
        RowDivider()
        // CCRM-29 (Display Mode): grown from the old 24-hour switch. An install
        // that ever touched that switch keeps its explicit choice (see
        // UsageCache.timeFormat); only fresh installs land on System.
        Text(
            "Time format",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            if (use24h) "Times shown like Thu 23:45" else "Times shown like Thu 11:45 PM",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf(
                "system" to "System", "12" to "12-hour", "24" to "24-hour",
            )) {
                FilterChip(
                    selected = timeFormat == value,
                    onClick = {
                        onTimeFormat(value)
                        cacheSettings.setTimeFormat(value)
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
                    },
                    label = { Text(text) },
                )
            }
        }
        RowDivider()
        // CCRM-22 (Used or Left): one global token; every numeric readout follows
        // it (rev B). Bars, ring fills and the warning colours always show the
        // spend, so a red bar can't sit beside "8% left" and read as backwards.
        Text(
            "Usage display",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "How percentages read on every surface. Bars and colours always show " +
                "what's spent.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf(
                PaceText.Mode.USED to "Used", PaceText.Mode.LEFT to "Left", PaceText.Mode.VS_PACE to "Vs pace",
            )) {
                FilterChip(
                    selected = usageMode == value,
                    onClick = {
                        onUsageMode(value)
                        cacheSettings.setUsageDisplay(value.key)
                        // Re-post so the change lands without waiting for a poll.
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
                    },
                    label = { Text(text) },
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            when (usageMode) {
                PaceText.Mode.LEFT -> "Shows \"53% left\" — what remains of each window."
                // CCRM-100 (Vs Pace Display), wireframe §1 A1.
                // Unsigned since the shape grammar (rev D §7b): the colour says the side.
                PaceText.Mode.VS_PACE ->
                    "Shows \"10%\" — how far from the pace mark you are: green under it, red over it."
                PaceText.Mode.USED -> "Shows \"47% used\" — what each window has consumed."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RowDivider()
        UsageEndMarkGroup(usageEndMark) {
            onUsageEndMark(it)
            cacheSettings.setUsageEndMark(it)
            com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
        }
        RowDivider()
        // CCRM-98 (Summary Tab), wireframe P2: shown only with two or more accounts, on by
        // default. The All tab is always there with 2+ accounts; this decides where the
        // app opens.
        if (SummaryRank.tabShown(repo.configuredProfiles().size)) {
            var openOnSummary by remember { mutableStateOf(cacheSettings.openOnSummary()) }
            ToggleRow(
                title = "Open on the summary",
                subtitle = "With two or more accounts, start on the All tab. Off: start on " +
                    "the last account you looked at.",
                checked = openOnSummary,
            ) {
                openOnSummary = it
                cacheSettings.setOpenOnSummary(it)
            }
            RowDivider()
            // Robin, 2026-11-02: the All tab's order, beside Open on the summary and shown with it.
            SummaryOrderGroup(cacheSettings)
            RowDivider()
            // CCRM-118 (Header Glyphs): per tag, beside Summary order and behind the same gate.
            TagMarksGroup(cacheSettings) {
                com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
            }
            RowDivider()
        }
        // CCRM-72 (Main Screen Redesign), wireframe §10: global, not per-account, and
        // Comfortable stays the default — Compact is opt-in, so nobody's screen changes
        // under them. No Surfaces.refresh: these three are in-app only.
        Text(
            "Density",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "How much each card shows at once.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf(
                Density.COMFORTABLE to "Comfortable", Density.COMPACT to "Compact",
            )) {
                FilterChip(
                    selected = density == value,
                    onClick = {
                        onDensity(value)
                        cacheSettings.setDensity(value)
                    },
                    label = { Text(text) },
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        // The line below the chips, in Usage display's voice — wireframe §10 draws both:
        // the short "what this setting is" above, the longer "what each chip does" below.
        Text(
            "Comfortable keeps every chart open, exactly as today. Compact folds each " +
                "card to a title, bar and one line — tap it to open the chart in place.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RowDivider()
        // CCRM-75 (Chart Height): orthogonal to Density — that folds the chart away,
        // this sizes it once it's showing. Default Medium (Robin's call, 2026-09-17).
        Text(
            "Chart height",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "How tall an open chart draws.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf(
                ChartSize.SMALL to "Small", ChartSize.MEDIUM to "Medium",
                ChartSize.LARGE to "Large",
            )) {
                FilterChip(
                    selected = chartSize == value,
                    onClick = {
                        onChartSize(value)
                        cacheSettings.setChartSize(value)
                    },
                    label = { Text(text) },
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Large draws everything. Small keeps just the lines — guides, pace, curve — " +
                "and drops every label; the pace and estimate text below the chart still " +
                "say the numbers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RowDivider()
        // CCRM-77 (Transposed Chart): ships as a toggle, not the default — Time across
        // is today's geometry.
        Text(
            "Chart orientation",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "Time down puts usage on the same axis as the bar above it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf(
                ChartOrientation.ACROSS to "Time across", ChartOrientation.DOWN to "Time down",
            )) {
                FilterChip(
                    selected = chartOrientation == value,
                    onClick = {
                        onChartOrientation(value)
                        cacheSettings.setChartOrientation(value)
                    },
                    label = { Text(text) },
                )
            }
        }
    }

    val resetPaceColorRows: @Composable () -> Unit = {
        // CCRM-23 (Reset Display), Option A: the token decides which reset form
        // *leads*; surfaces with a second slot keep the other form there. Grown
        // from the old tile-only countdown/clock choice (CCRM-11), which this
        // replaced.
        Text(
            "Reset time",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "Which form leads wherever a reset is shown. Where there's room, " +
                "the other form keeps the second slot.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf("countdown" to "Countdown", "clock" to "Clock time")) {
                FilterChip(
                    selected = if (value == "clock") resetClock else !resetClock,
                    onClick = {
                        onResetClock(value == "clock")
                        cacheSettings.setResetDisplay(value)
                        // Re-post so the change lands without waiting for a poll.
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
                    },
                    label = { Text(text) },
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            if (resetClock)
                "Leads with \"resets 4:12 PM\". A clock time can't go stale on " +
                    "surfaces that refresh every 15 minutes."
            else
                "Leads with \"resets in 2h 14m\", collapsing to \"resets soon\" " +
                    "inside five minutes.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RowDivider()
        // CCRM-61 (Settings Diet): the old three-way split (in-app / notification /
        // widgets) collapses to this one toggle — the widgets it also used to gate
        // are gone, and the two remaining surfaces are both read up close, so one
        // switch covers both. It gates only the red past the mark; the neutral
        // even-pace tick always draws (CCRM-43, Bar Pace Marks).
        ToggleRow(
            title = "Show red past the pace mark",
            subtitle = "Colours the bar past the even-pace tick, in the app and in the " +
                "notification. Off keeps the tick without the colour.",
            checked = showOverPace,
        ) {
            onShowOverPace(it)
            cacheSettings.setShowOverPace(it)
            // Re-post so the change lands without waiting for the next refresh.
            com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
        }
        RowDivider()
        Text("Theme color", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
        ThemeColorPicker(themeName) {
            onTheme(it)
            repo.cacheSettings().setThemeColorName(it)
            // CCBG-14 (Stale Notification Theme): the pinned notification's gauge
            // and status-bar glyph wear the theme too — redraw now, not next poll.
            com.robin.claudeusage.notify.Surfaces.refresh(context, repo.cacheSettings())
        }
    }

    // --- More tab ---
    // CCRM-61 (Settings Diet): the whole Usage credits section is conditional —
    // it renders only once some registered account's cached snapshot actually
    // reports a credit budget, so an all-Claude-plan install never sees a header
    // for a feature that applies to nobody signed in.
    // CCBG-22 (Credits Rows For All): one list drives both the section and its rows.
    // The section was gated on "some account reports credits" and then looped over
    // every registered account regardless, so a ChatGPT Plus account — which has no
    // credit budget at all — got a toggle under an explainer promising the opposite.
    val creditProfiles = remember(namesTick) {
        profiles.filter { cacheSettings.snapshot(it).data?.credits?.isReportable == true }
    }
    val pollingUpdatesCredits: @Composable () -> Unit = {
        // Polling and the Usage credits switches act on real accounts, so the sample hides them; Updates and About stay.
        if (!sample) SectionLabel("Polling")
        if (!sample) PollingSection(repo)
        if (!sample && creditProfiles.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            SectionLabel("Usage credits")
            SectionCard {
                Text(
                    "Pay-as-you-go credits that cover you once a plan window runs out. " +
                        "The section only appears for accounts that actually have a " +
                        "credit budget.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                // The label stays even at one account: two Claude plans can both
                // report credits, so "Show for Pro" is not redundant with the header.
                for (profile in creditProfiles) {
                    RowDivider()
                    var visible by remember(profile) {
                        mutableStateOf(cacheSettings.creditsVisible(profile))
                    }
                    ToggleRow(
                        title = "Show for ${labels.getValue(profile)}",
                        subtitle = "Credits card on this profile's screen",
                        checked = visible,
                    ) {
                        visible = it
                        cacheSettings.setCreditsVisible(profile, it)
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
                    }
                }
            }
        }
        // CCRM-87 (Update Channel): the github build's Updates section; nothing on Play,
        // where Polling and Usage credits run straight into About.
        Channel.SettingsSection(cacheSettings)
    }

    val diagnosticsAboutDebug: @Composable () -> Unit = {
        // About leads now. CCRM-34 (Diagnostics Log) originally kept the log visible
        // without the debug unlock, reasoning that for a sideload-only app "share your
        // log" is the diagnosis path and shouldn't hide behind a 7-tap ritual. Reversed
        // by Robin 2026-09-16: the More tab opens on the app's own identity rather than
        // on a wall of log lines, and everything diagnostic now sits behind the same
        // unlock. The cost is real and accepted — helping someone debug starts with
        // "tap the version seven times".
        SectionLabel("About")
        AboutCard(debugUnlocked, onDebugUnlock)

        if (debugUnlocked && !sample) {
            Spacer(Modifier.height(24.dp))
            SectionLabel("Diagnostics")
            AppLogCard(cacheSettings)
            // CCRM-85 (Crash Capture): hidden, gap and all, while no report is on file.
            CrashReportsCard(use24h)
            Spacer(Modifier.height(24.dp))

            SectionLabel("Debug")
            SyntheticSeriesCard(cacheSettings)
            Spacer(Modifier.height(10.dp))
            TrendDiagnostics(repo, use24h)
            Spacer(Modifier.height(10.dp))
            DebugSection(repo) { namesTick++; Shortcuts.publish(context) }
            Spacer(Modifier.height(10.dp))
            // CCBG-50 wireframe rev B §4: just above Crash test.
            SimulateDegradedCard(use24h)
            Spacer(Modifier.height(10.dp))
            CrashNowCard()
        }
    }

    // --- tabs + pager ---
    // Plain `remember`, not `rememberSaveable`: Settings always reopens on the
    // Accounts tab, including the Settings → Guide → back trip — that trip leaves
    // this composable's branch of MainActivity's screen `when` entirely, so its
    // remembered state (this pager included) is gone by the time it's rebuilt.
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val tabScope = rememberCoroutineScope()
    // Read inside the click, never captured at composition — see ProfileTabs'
    // own motionContext for why.
    val motionContext = LocalContext.current
    val tabTitles = listOf("Accounts", "Alerts", "Appearance", "More")

    Column(modifier = modifier.fillMaxSize()) {
        // CCRM-113 (Sample Port): the first item of the page, so there is always a way out.
        if (sample) com.robin.claudeusage.ui.SampleBannerSlot(onExitSample)
        // CCBG-35 (Tab Clip), wireframe rev B §5: the fixed row (10 dp a side) whenever every
        // title fits its equal share at this width and font scale, which leaves the cover and
        // inner screens as they were; otherwise a scrolling row (16 dp a side, 90 dp minimum)
        // that keeps the selected tab in view. Titles are never shortened.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val measurer = rememberTextMeasurer()
            val style = MaterialTheme.typography.bodyMedium
            val density = LocalDensity.current
            val fixed = remember(maxWidth, style, density) {
                with(density) {
                    SettingsTabs.fit(
                        tabTitles.map { measurer.measure(it, style, maxLines = 1).size.width.toFloat() },
                        (maxWidth / tabTitles.size).toPx(),
                        (SettingsTabs.FIXED_PADDING * 2).toPx(),
                    )
                }
            }
            val tabs: @Composable () -> Unit = {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            tabScope.launch {
                                if (Motion.reduced(Motion.scale(motionContext))) {
                                    pagerState.scrollToPage(index)
                                } else {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                        },
                    ) {
                        Text(
                            title,
                            modifier = Modifier.padding(
                                horizontal = if (fixed) SettingsTabs.FIXED_PADDING else SettingsTabs.SCROLL_PADDING,
                                vertical = 12.dp,
                            ),
                            style = style,
                            maxLines = 1,
                        )
                    }
                }
            }
            if (fixed) {
                TabRow(selectedTabIndex = pagerState.currentPage) { tabs() }
            } else {
                ScrollableTabRow(selectedTabIndex = pagerState.currentPage, edgePadding = 0.dp) { tabs() }
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            ContentColumn(maxWidth = if (hasTwoColumns()) WideMaxWidth else ContentMaxWidth) {
                Spacer(Modifier.height(8.dp))
                when (page) {
                    0 -> accountsTab()
                    1 -> if (sample) sampleAlertsCard() else if (hasTwoColumns()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            Column(Modifier.weight(1f)) { alwaysOnCard() }
                            Column(Modifier.weight(1f)) { resetPingsCard() }
                        }
                    } else {
                        alwaysOnCard()
                        Spacer(Modifier.height(24.dp))
                        resetPingsCard()
                    }
                    2 -> {
                        SectionLabel("Appearance")
                        if (sample) {
                            Text(
                                "Changes here apply to the sample and are dropped when you exit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        if (hasTwoColumns()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                Column(Modifier.weight(1f)) { SectionCard { themeTimeUsageRows() } }
                                Column(Modifier.weight(1f)) { SectionCard { resetPaceColorRows() } }
                            }
                        } else {
                            SectionCard {
                                themeTimeUsageRows()
                                RowDivider()
                                resetPaceColorRows()
                            }
                        }
                    }
                    else -> if (hasTwoColumns()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            Column(Modifier.weight(1f)) { pollingUpdatesCredits() }
                            Column(Modifier.weight(1f)) { diagnosticsAboutDebug() }
                        }
                    } else {
                        pollingUpdatesCredits()
                        Spacer(Modifier.height(24.dp))
                        diagnosticsAboutDebug()
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // CCRM-6 (Multi-Account): both live here rather than inside TokenCard so they survive
    // the card recomposing under them, and so the remove path can bump namesTick once.
    renaming?.let { profile ->
        val current = labels[profile] ?: cacheSettings.profileLabel(profile)
        val email = cacheSettings.email(profile)
        RenameAccountDialog(
            current = current,
            fallback = repo.registry().defaultLabelFor(profile.key),
            email = email,
            // CCBG-34 (Account Display Name), Q4: never a name another login would share.
            suggestion = AccountEmail.suggestion(
                email,
                repo.registry().all().filter { it != profile }.mapNotNull { cacheSettings.email(it) },
                current, ProfileRegistry.MAX_LABEL,
            ),
            onDismiss = { renaming = null },
            onSave = { name ->
                repo.renameProfile(profile, name)
                renaming = null
                namesTick++
                // CCRM-33 (App Shortcuts): shortcut labels follow renames (the real ones, never the sample's).
                if (!sample) Shortcuts.publish(context)
                com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
            },
        )
    }
    removing?.let { profile ->
        // CCBG-50 wireframe rev B §3: nothing is deleted while the store is degraded.
        if (repo.storeDegraded()) {
            CantRemoveDialog(labels[profile] ?: cacheSettings.profileLabel(profile)) { removing = null }
            return@let
        }
        RemoveAccountDialog(
            label = labels[profile] ?: cacheSettings.profileLabel(profile),
            replacement = repo.profiles().firstOrNull { it != profile }
                ?.let { cacheSettings.profileLabel(it) } ?: "",
            onDismiss = { removing = null },
            onConfirm = {
                accountScope.launch {
                    repo.removeProfile(profile)
                    removing = null
                    namesTick++
                    com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
                }
            },
        )
    }
    clearingHistory?.let { profile ->
        ClearHistoryDialog(
            label = labels[profile] ?: cacheSettings.profileLabel(profile),
            onDismiss = { clearingHistory = null },
            onConfirm = {
                repo.clearHistory(profile)
                clearingHistory = null
                namesTick++
                com.robin.claudeusage.notify.Surfaces.refresh(context, cacheSettings)
            },
        )
    }
    // CCRM-65 (Accounts Redesign): the ⋮ menu's first item, opening what the card
    // used to say all the time as a dialog instead.
    detailing?.let { profile ->
        AccountDetailsDialog(
            repo = repo,
            profile = profile,
            label = labels[profile] ?: cacheSettings.profileLabel(profile),
            use24h = use24h,
            onDismiss = { detailing = null },
        )
    }
}

/**
 * CCBG-34 (Account Display Name), wireframe Q1: the email in bodySmall, the local part
 * ellipsizing in the middle so the `@domain` — what tells two logins apart — stays whole.
 */
@Composable
private fun AccountEmailLine(email: String, modifier: Modifier = Modifier) {
    val (local, domain) = AccountEmail.split(email)
    val style = MaterialTheme.typography.bodySmall
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(modifier.semantics(mergeDescendants = true) {}) {
        Text(
            local, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (domain.isNotEmpty()) Text(domain, style = style, color = color, maxLines = 1)
    }
}

/**
 * CCRM-6 (Multi-Account): rename lives behind the card's ⋮ rather than in a standing text
 * field, so a card at rest looks exactly as it did before three accounts were possible.
 */
@Composable
private fun RenameAccountDialog(
    current: String,
    fallback: String,
    email: String? = null,
    suggestion: String? = null,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename account") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(ProfileRegistry.MAX_LABEL) },
                    label = { Text("Name") },
                    singleLine = true,
                    supportingText = { Text("${name.length}/${ProfileRegistry.MAX_LABEL}") },
                    modifier = Modifier.fillMaxWidth(),
                )
                // CCBG-34 (Account Display Name), Q4: a tap fills the field.
                if (suggestion != null && email != null && name != suggestion) {
                    Spacer(Modifier.height(4.dp))
                    SuggestionChip(
                        onClick = { name = suggestion },
                        label = {
                            Text(
                                "Use \"$suggestion\" (from $email)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Used everywhere — tabs, notifications and shortcuts. " +
                        "Clear the field to go back to \"$fallback\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/**
 * CCRM-14 (Clear History): starting an account's trend line over without removing the
 * account. Both stores go together — the 8-day sample history feeds the chart and the
 * projections, the year-long session log feeds the History bars and the sparkline, and
 * clearing one alone makes the two disagree. Same shape as [RemoveAccountDialog]; the
 * wording is wireframe rev D §9b's.
 */
@Composable
private fun ClearHistoryDialog(
    label: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear usage history?") },
        text = {
            Column {
                Text(
                    "This clears, for \"$label\" only:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                for (line in listOf(
                    "8 days of trend history",
                    "a year of session and weekly history",
                )) {
                    Text("•  $line", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "The account itself, its sign-in and its settings are untouched — it stays.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Clear history", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/**
 * The one destructive confirmation in the app, so it names what goes rather than asking
 * "are you sure" — including the year-long session log, which is the part that is genuinely
 * unrecoverable, and the fact that **Clear** is the non-destructive alternative (CCBG-1
 * (History Retention) is why the two are different actions at all).
 */
@Composable
private fun RemoveAccountDialog(
    label: String,
    replacement: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Remove \"$label\"?") },
        text = {
            Column {
                Text(
                    "This deletes, permanently and only for this account:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                for (line in listOf(
                    "the saved sign-in",
                    "its cached usage and settings — alerts, credits, reset pings",
                    "8 days of trend history",
                    "a year of session and weekly history",
                )) {
                    Text("•  $line", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Its launcher shortcut disappears." +
                        if (replacement.isNotEmpty()) {
                            " The pinned notification switches to $replacement, if it was " +
                                "showing this account."
                        } else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "To keep the history and just sign out, use Clear instead.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Remove account", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/**
 * CCRM-65 (Accounts Redesign): the ⋮ menu's "Details…" — every line the card body
 * used to show all the time, gathered behind one tap instead. Reads the repo the
 * same way [TokenCard] does; there is no stateKey here because the dialog only
 * exists while it's open, so a stale read isn't a concern the way it is on a card
 * that stays mounted.
 */
@Composable
private fun AccountDetailsDialog(
    repo: UsageRepository,
    profile: Profile,
    label: String,
    use24h: Boolean,
    onDismiss: () -> Unit,
) {
    val snapshot = repo.snapshot(profile)
    val addedAt = repo.tokenAddedAt(profile)
    val tail = repo.tokenTail(profile)
    val now = System.currentTimeMillis()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // CCBG-34 (Account Display Name): the login, first.
                repo.cacheSettings().email(profile)?.let {
                    Text("Email: $it", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    if (snapshot.lastAttemptAt > 0) {
                        "Last checked: ${Fmt.dayTimeWithAgo(snapshot.lastAttemptAt, use24h)}"
                    } else {
                        "Last checked: never"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (profile.provider == Provider.CLAUDE) {
                    val lastRenewedAt = repo.lastRenewedAt(profile)
                    if (lastRenewedAt > 0) {
                        Text(
                            "Last auto-renewed: ${Fmt.dayTimeWithAgo(lastRenewedAt, use24h)}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    val refreshExpiresAt = repo.refreshExpiresAt(profile)
                    val refreshEstimated = repo.refreshExpiryEstimated(profile)
                    val firstRefreshFailAt = repo.cacheSettings().firstRefreshFailAt(profile)
                    // CCRM-16: same fallback TokenCard uses — the fail-streak start is
                    // the best fix on when renewal died.
                    val deadAt = when {
                        firstRefreshFailAt > 0 -> firstRefreshFailAt
                        snapshot.lastAttemptAt > 0 -> snapshot.lastAttemptAt
                        else -> now
                    }
                    when (
                        val expiry = SignInExpiry.line(
                            snapshot.authState, refreshEstimated, refreshExpiresAt, addedAt, deadAt, now,
                        )
                    ) {
                        is SignInExpiry.Line.Estimated -> {
                            Text(
                                "Sign-in expires around ${Fmt.dateTime(expiry.expiresAt, use24h)} · " +
                                    "~${Fmt.dhm(expiry.expiresAt)} left",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            ProvenanceNote(
                                "Anthropic doesn't report the real expiry — this is " +
                                    "a flat ~30-day estimate from sign-in, corrected if renewal " +
                                    "stops working earlier.",
                            )
                        }
                        is SignInExpiry.Line.Exact -> Text(
                            "Sign-in valid until ${Fmt.dateTime(expiry.expiresAt, use24h)} · ${Fmt.dhm(expiry.expiresAt)} to go",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        is SignInExpiry.Line.RenewalDead -> Text(
                            renewalDeadText(expiry),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        SignInExpiry.Line.None -> {}
                    }
                }
                Text(
                    "Added: " + if (profile.provider == Provider.CLAUDE) {
                        if (addedAt > 0) Fmt.date(addedAt) else "before v0.7"
                    } else {
                        if (addedAt > 0) Fmt.date(addedAt) else "—"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (tail != null) {
                    Text(
                        "Token …$tail",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

/**
 * CCRM-16 (Sign-in Expiry Accuracy): the four-branch "renewal stopped working"
 * message, shared between the card's own status line and [AccountDetailsDialog]
 * so both say the same thing about the same failure.
 */
private fun renewalDeadText(expiry: SignInExpiry.Line.RenewalDead): String {
    val estDays = OAuthSignIn.ESTIMATED_FAMILY_MS / SignInExpiry.DAY_MS
    val days = expiry.daysObserved
    return when {
        days == null ->
            "Renewal has stopped working — re-sign in below."
        expiry.earlierThanEstimate && days == 0L ->
            "Renewal stopped working within a day of sign-in — " +
                "earlier than the ~$estDays-day estimate. Re-sign in below."
        expiry.earlierThanEstimate ->
            "Renewal stopped working $days day${if (days == 1L) "" else "s"} after sign-in — " +
                "earlier than the ~$estDays-day estimate. Re-sign in below."
        else ->
            "Renewal stopped working ~$days days after sign-in — " +
                "the sign-in likely reached its age limit. Re-sign in below."
    }
}

private data class BrowserChoice(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap?,
)

/**
 * Launcher icons are adaptive drawables, not bitmaps, so render into one by hand
 * (core-ktx's toBitmap() isn't a declared dependency). Null on any failure — the
 * picker row then keeps its leading space so labels stay aligned.
 */
private fun Drawable.asIconBitmap(): ImageBitmap? = try {
    val w = intrinsicWidth.coerceAtLeast(1)
    val h = intrinsicHeight.coerceAtLeast(1)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, w, h)
    draw(Canvas(bmp))
    bmp.asImageBitmap()
} catch (_: Exception) {
    null
}

/**
 * Installed browsers, for the sign-in "open with" picker. Signing a given account in
 * the browser where that account is logged in is the whole point — e.g. Work in
 * Samsung Internet, Personal in Brave. Since CCRM-88 (Scoped Queries) this sees only
 * what the manifest's <queries> names, so the probe must match it exactly: VIEW,
 * BROWSABLE, https.
 */
private fun installedBrowsers(context: android.content.Context): List<BrowserChoice> {
    val pm = context.packageManager
    val probe = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
        .addCategory(Intent.CATEGORY_BROWSABLE)
    return pm.queryIntentActivities(probe, android.content.pm.PackageManager.MATCH_ALL)
        .mapNotNull { ri ->
            val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
            val icon = try {
                ri.loadIcon(pm)?.asIconBitmap()
            } catch (_: Exception) {
                null
            }
            BrowserChoice(ri.loadLabel(pm).toString(), pkg, icon)
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

/**
 * Whether a URL is one the app will hand to a browser: plain web links only.
 * Every launch site uses a compile-time https constant today; this is the guard
 * that keeps a future refactor from sending an `intent://` or `javascript:`
 * payload through the same path.
 */
internal fun allowedLinkUrl(url: String): Boolean {
    val scheme = url.trim().substringBefore(':', missingDelimiterValue = "")
    return scheme.equals("https", ignoreCase = true) || scheme.equals("http", ignoreCase = true)
}

/**
 * Opens a URL in a specific browser (full external app, not an in-app tab).
 * The single launch path for sign-in and the CCRM-26 (Quick Links) buttons —
 * shared with MainActivity so the [allowedLinkUrl] check guards every launch
 * through this path. (The release-notes dialog and the mailto feedback intent
 * build their own intents and are guarded at their own call sites.)
 */
internal fun openInBrowser(context: android.content.Context, url: String, pkg: String?) {
    if (!allowedLinkUrl(url)) return
    val uri = Uri.parse(url)
    if (pkg != null) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri)
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .setPackage(pkg)
            )
            return
        } catch (_: Exception) {
            // Fall through to a generic open.
        }
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: Exception) {
        try {
            CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, uri)
        } catch (_: Exception) {
            // Nothing on the device can open a web link.
        }
    }
}

@Composable
private fun TokenCard(
    repo: UsageRepository,
    profile: Profile,
    use24h: Boolean,
    label: String,
    canRemove: Boolean,
    onRename: () -> Unit,
    onRemove: () -> Unit,
    /** CCRM-65 (Accounts Redesign): the ⋮ menu's "Details…", first item, Claude-or-not. */
    onDetails: () -> Unit,
    /** CCRM-14 (Clear History): the ⋮ menu's "Clear usage history…". */
    onClearHistory: () -> Unit,
    /** CCRM-56 (Provider Identity): the Add-account sheet starts sign-in at once. */
    autoStartSignIn: Boolean = false,
    /** The Add-sheet rule: the sign-in was cancelled or ended — remove the account if it is still provisional. */
    onAbandon: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var stateKey by remember { mutableIntStateOf(0) }

    // Sign-in completion state. awaitingCode survives config changes; if the
    // process was killed during the browser trip, a persisted pending sign-in
    // for this profile re-opens the completion step on its own.
    var awaitingCode by remember { mutableStateOf(!repo.isSample && repo.hasPendingSignIn(profile)) }
    var codeInput by remember { mutableStateOf("") }
    var authUrl by remember { mutableStateOf<String?>(null) }

    // CCBG-50 (Degraded Store Notice): the store degrading or recovering changes the answer.
    val storeHealthy = CredentialStoreOpener.state.collectAsState().value.healthy
    LaunchedEffect(storeHealthy) { stateKey++ }
    val hasToken = remember(stateKey) { repo.hasCredentials(profile) }
    val snapshot = remember(stateKey) { repo.snapshot(profile) }
    val addedAt = remember(stateKey) { repo.tokenAddedAt(profile) }
    val plan = remember(stateKey) { repo.plan(profile) }
    val tier = remember(stateKey) { repo.tier(profile) }
    val tokenExpiresAt = remember(stateKey) { repo.tokenExpiresAt(profile) }
    val refreshExpiresAt = remember(stateKey) { repo.refreshExpiresAt(profile) }
    val refreshEstimated = remember(stateKey) { repo.refreshExpiryEstimated(profile) }
    val backoffUntil = remember(stateKey) { repo.cacheSettings().backoffUntil(profile) }
    val firstRefreshFailAt = remember(stateKey) { repo.cacheSettings().firstRefreshFailAt(profile) }

    val openWithPicker = rememberBrowserOpener(label, profile.provider)

    // CCRM-110 (Account Tags): every account is Personal or Work; read by key from the registry.
    var tagTick by remember { mutableIntStateOf(0) }
    val tag = remember(stateKey, tagTick) { repo.profileTag(profile) }
    var showTagDialog by remember { mutableStateOf(false) }

    fun beginSignIn() {
        message = null
        codeInput = ""
        awaitingCode = true
        val url = repo.startSignIn(profile)
        authUrl = url
        openWithPicker(url)
    }

    fun finishSignIn() {
        scope.launch {
            busy = true
            message = null
            val result = repo.completeSignIn(profile, codeInput)
            if (result.message == "OK") {
                Polling.schedulePeriodic(context, repo.cacheSettings().pollIntervalMinutes())
                message = "$label signed in — usage fetched, polling started."
                awaitingCode = false
                codeInput = ""
            } else {
                message = result.message
            }
            busy = false
            stateKey++
        }
    }

    Card {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // CCRM-56 (Provider Identity), decision 4: the mark, not a dot,
                // identifies the service — 20dp before the label on account cards.
                val cardDark = appDark()
                val cardAccent = remember(stateKey, cardDark) {
                    Palette.color(Palette.accentName(repo.cacheSettings(), profile), cardDark)
                }
                ProviderMark(profile.provider, size = 20.dp, tint = cardAccent)
                Spacer(Modifier.width(6.dp))
                // CCBG-42 (Kebab Drift): the label, dot and chip share one weighted Row,
                // so the kebab is pinned to the card's right edge above ↻. Two weighted
                // siblings (the label and a Spacer) split the free width between them,
                // which parked the kebab at a label-dependent x.
                // CCRM-110 (Account Tags): the chip sits after the plan chip on every card; the name gives first, down
                // to 64 dp at its own text scale, and then the chip drops its word and keeps its glyph.
                val tagMeasurer = rememberTextMeasurer()
                val tagDensity = LocalDensity.current
                BoxWithConstraints(Modifier.weight(1f)) {
                    val chipWord = tag.label
                    val showTagWord = with(tagDensity) {
                        fun dp(text: String, style: androidx.compose.ui.text.TextStyle) =
                            tagMeasurer.measure(text, style).size.width.toDp().value
                        val nameDp = dp(label, MaterialTheme.typography.titleMedium)
                        val scale = 15.sp.toDp().value / 15f
                        var others = 6f
                        if (hasToken) others += 8f + 8f
                        if (hasToken && plan != null) {
                            others += 6f + dp(Fmt.planLabel(profile.provider, plan, tier), MaterialTheme.typography.labelSmall) + 16f
                        }
                        com.robin.claudeusage.ui.TagChipFit.showsWord(
                            maxWidth.value, nameDp, scale, others, dp(chipWord, MaterialTheme.typography.labelSmall),
                        )
                    }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // CCRM-65 (Accounts Redesign): the label shrinks only when it must —
                    // weight(fill = false) rather than a plain weight(1f), so a short
                    // label like "Free" doesn't push the dot/chip to the far edge.
                    Text(
                        label,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (repo.isSample) {
                        // CCRM-113 (Sample Port): the word "Sample" in place of the status dot.
                        Spacer(Modifier.width(8.dp))
                        Text(
                            com.robin.claudeusage.data.SampleMode.ACCOUNT_WORD,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    } else if (hasToken) {
                        Spacer(Modifier.width(8.dp))
                        StatusDot(snapshot.authState)
                    }
                    if (hasToken && plan != null) {
                        Spacer(Modifier.width(6.dp))
                        // API-CONTRACT §11 (2026-11-02): no multipliers; a 20x Claude tier names the plan "Ultra".
                        PlanChip(profile.provider, plan, tier)
                    }
                    Spacer(Modifier.width(6.dp))
                    com.robin.claudeusage.ui.TagChip(tag, showTagWord, onClick = { showTagDialog = true })
                }
                }
                if (busy) {
                    Spacer(Modifier.width(8.dp))
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                }
                // CCRM-6 (Multi-Account): rename and remove live here, deliberately away
                // from "Clear" in the button row below. Clear signs out and keeps the
                // history; Remove destroys it. Side by side, that is a fat-finger disaster.
                var menuOpen by remember { mutableStateOf(false) }
                var showAccentPicker by remember { mutableStateOf(false) }
                var showHeadlineSheet by remember { mutableStateOf(false) }
                if (showHeadlineSheet) {
                    AccountHeadlineSheet(
                        repo = repo,
                        profile = profile,
                        label = label,
                        onDismiss = { showHeadlineSheet = false },
                    )
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "Account options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        // CCRM-65 (Accounts Redesign): first item, and only when there's
                        // something to show — an unsigned-in card has no history yet.
                        // CCRM-113 (Sample Port): Details…, Clear usage history… and Remove account are hidden —
                        // they act on real accounts or real storage.
                        if (hasToken && !repo.isSample) {
                            DropdownMenuItem(
                                text = { Text("Details…") },
                                onClick = { menuOpen = false; onDetails() },
                            )
                        }
                        // CCRM-14 (Clear History): beside Details…, ahead of the identity
                        // items. Shown signed-out too — Clear keeps the history (CCBG-1).
                        if (!repo.isSample) {
                            DropdownMenuItem(
                                text = { Text("Clear usage history…") },
                                onClick = { menuOpen = false; onClearHistory() },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Rename…") },
                            onClick = { menuOpen = false; onRename() },
                        )
                        // CCRM-110 (Account Tags): after Rename…, the Personal / Work dialog.
                        DropdownMenuItem(
                            text = { Text("Tag…") },
                            onClick = { menuOpen = false; showTagDialog = true },
                        )
                        // CCRM-56 (Provider Identity), decision 1: the per-account override.
                        DropdownMenuItem(
                            text = { Text("Accent colour…") },
                            onClick = { menuOpen = false; showAccentPicker = true },
                        )
                        // CCRM-96 (Weekly First) and CCRM-99 (Model Limits Toggle): the
                        // account's Headline and model-limits groups. Android has no
                        // per-account page, so they open as a sheet from here.
                        val menuData = snapshot.data
                        if (headlineMenuShown(hasToken, menuData != null, menuData?.session != null, !menuData?.modelCaps.isNullOrEmpty())) {
                            DropdownMenuItem(
                                text = { Text("Headline…") },
                                onClick = { menuOpen = false; showHeadlineSheet = true },
                            )
                        }
                        // Hidden on the last remaining card: the registry always keeps one
                        // account, which is what makes the zero-configured fallback work.
                        if (canRemove && !repo.isSample) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Remove account",
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                onClick = { menuOpen = false; onRemove() },
                            )
                        }
                    }
                }
                if (showTagDialog) {
                    com.robin.claudeusage.ui.TagDialog(
                        label = label,
                        current = tag,
                        onPick = { picked ->
                            repo.setProfileTag(profile, picked)
                            tagTick++
                        },
                        onDismiss = { showTagDialog = false },
                    )
                }
                if (showAccentPicker) {
                    AccentColorDialog(
                        profile = profile,
                        cache = repo.cacheSettings(),
                        onDismiss = { showAccentPicker = false },
                        onPicked = { showAccentPicker = false; stateKey++ },
                    )
                }
            }

            // CCRM-113 (Sample Port): a sample card is the header alone — no e-mail line, no check line, no action row.
            if (repo.isSample) return@Column

            // CCBG-34 (Account Display Name): the login under the name, in the app only.
            val email = remember(stateKey) { repo.cacheSettings().email(profile) }
            // The Gemini paste step has no email line either (rev B F4; judge b).
            val geminiPending = remember(stateKey) {
                profile.provider == Provider.ANTIGRAVITY && repo.hasPendingAntigravitySignIn(profile)
            }
            if (!awaitingCode && !geminiPending && hasToken && AccountEmail.shownUnder(label, email)) {
                AccountEmailLine(email!!, Modifier.padding(start = 26.dp))
            }

            // CCRM-55 (Antigravity Account): Gemini's card body, own paste sign-in.
            if (profile.provider == Provider.ANTIGRAVITY) {
                GeminiAccountBody(
                    repo, profile, label,
                    autoStart = autoStartSignIn,
                    onAbandon = onAbandon,
                ) { stateKey++ }
                return@Column
            }

            // The sign-in completion step takes over the card while active, for
            // either a brand-new sign-in or a re-sign-in of an existing account.
            if (awaitingCode) {
                SignInCompletion(
                    busy = busy,
                    codeInput = codeInput,
                    onCodeChange = { codeInput = it },
                    onPaste = { clipboard.getText()?.text?.let { codeInput = it.trim() } },
                    onFinish = { finishSignIn() },
                    onReopen = { authUrl?.let { openWithPicker(it) } ?: beginSignIn() },
                    onCancel = {
                        repo.cancelSignIn()
                        awaitingCode = false
                        codeInput = ""
                        message = null
                        onAbandon()
                    },
                )
                message?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
                return@Column
            }

            // CCRM-54 (ChatGPT Account) part 2: everything below the shared header —
            // the label, chip, ⋮ menu — is the provider's own. See ChatGptAccountBody
            // for what a non-Claude account deliberately does not have.
            if (profile.provider != Provider.CLAUDE) {
                ChatGptAccountBody(
                    repo, profile, label, use24h,
                    autoStart = autoStartSignIn,
                    onAbandon = onAbandon,
                ) { stateKey++ }
                return@Column
            }

            // CCRM-56 (Provider Identity): the Add-account sheet's Claude row lands
            // here and starts sign-in immediately, matching ChatGPT's autoStart.
            LaunchedEffect(Unit) {
                if (autoStartSignIn && !hasToken && !awaitingCode) beginSignIn()
            }

            if (!hasToken) {
                Spacer(Modifier.height(2.dp))
                Text(
                    "Not signed in",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                com.robin.claudeusage.ui.UnofficialNote(Provider.CLAUDE)
                Spacer(Modifier.height(12.dp))
                Button(enabled = !busy, onClick = { beginSignIn() }) {
                    Text("Sign in on this phone")
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "Opens Claude's sign-in in your browser — no computer needed. " +
                        "Needs a paid plan: Claude reports no usage for Free accounts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Spacer(Modifier.height(8.dp))
                val now = System.currentTimeMillis()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        AccountStatusLine.claude(snapshot.lastAttemptAt, tokenExpiresAt, snapshot.authState, busy, now),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    RefreshIconButton(
                        enabled = !busy,
                        onClick = {
                            scope.launch {
                                busy = true
                                message = null
                                val result = repo.refreshNow(profile, manual = true)
                                message = if (result.message == "OK") "Token checked — working." else result.message
                                busy = false
                                stateKey++
                            }
                        },
                    )
                }
                // CCRM-16: once renewal is dead the ~30-day estimate must stop
                // rendering as a date — the fail-streak start is the best fix on
                // when it died, falling back to the failure's own timestamp.
                val deadAt = when {
                    firstRefreshFailAt > 0 -> firstRefreshFailAt
                    snapshot.lastAttemptAt > 0 -> snapshot.lastAttemptAt
                    else -> now
                }
                val expiry = SignInExpiry.line(
                    snapshot.authState, refreshEstimated, refreshExpiresAt, addedAt, deadAt, now,
                )
                // CCBG-27 (Free Plan 403): the sign-in works, the plan does not — said
                // on the card, under a plan chip that now reads "Free".
                if (snapshot.lastStatusKind == ErrorKind.PLAN.key) {
                    Text(
                        AccountStatusLine.freePlan(plan),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (expiry is SignInExpiry.Line.RenewalDead) {
                    Text(
                        renewalDeadText(expiry),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                // CCRM-65 (Accounts Redesign): now fires at ≤3 days, not ≤7.
                AccountStatusLine.expirySoon(expiry, now)?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = Palette.warn(appDark()))
                }
                if (backoffUntil > now) {
                    Text(
                        "Rate-limited — next try in ${Fmt.dhm(backoffUntil)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                RowDivider()
                val reauthNeeded = snapshot.authState == AuthState.REAUTH_NEEDED
                Row(Modifier.fillMaxWidth()) {
                    ActionCell(
                        icon = R.drawable.ic_action_key,
                        label = "Re-sign in",
                        tint = if (reauthNeeded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        enabled = !busy,
                        emphasized = reauthNeeded,
                        onClick = { beginSignIn() },
                    )
                    ActionCell(
                        icon = R.drawable.ic_action_sign_out,
                        label = "Clear",
                        tint = MaterialTheme.colorScheme.error,
                        enabled = !busy,
                        onClick = {
                            repo.clearCredentials(profile)
                            message = StoreCopy.clearedMessage(label, repo.storeDegraded())
                            stateKey++
                        },
                    )
                    ActionCell(
                        icon = R.drawable.ic_action_open_new,
                        label = "Dashboard",
                        tint = MaterialTheme.colorScheme.primary,
                        enabled = !busy,
                        onClick = { openWithPicker(QuickLinks.accountUrl(profile.provider)) },
                    )
                }
            }

            message?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * CCRM-65 (Accounts Redesign): the header's active-indicator, replacing the old
 * "Active" [PlanChip]-style pill — an 8dp dot carries the same two states with far
 * less width. Decorative to a sighted user, not to TalkBack: since the word
 * "Active" is no longer painted anywhere, the dot's own contentDescription says it,
 * read out with the account name and plan the same way the pill's text used to be.
 */
@Composable
private fun StatusDot(authState: AuthState) {
    val dark = appDark()
    val (color, description) = when (authState) {
        AuthState.REAUTH_NEEDED -> MaterialTheme.colorScheme.error to "Needs re-auth"
        else -> (if (dark) Color(0xFF81C995) else Color(0xFF188038)) to "Active"
    }
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
            .semantics { contentDescription = description },
    )
}

/**
 * The status line's ⟳, shared between [TokenCard] and [ChatGptAccountBody]
 * (CCRM-65 (Accounts Redesign)) — ChatGPT used to have its own "Refresh" button
 * down in the button row; now it's the same control Claude uses, in the same spot.
 */
@Composable
private fun RefreshIconButton(enabled: Boolean, onClick: () -> Unit) {
    IconButton(enabled = enabled, onClick = onClick, modifier = Modifier.size(28.dp)) {
        Icon(
            Icons.Filled.Refresh,
            contentDescription = "Check token now",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * One of the account card's three icon-over-label actions (CCRM-65 (Accounts
 * Redesign)), built to `design/accounts-redesign-wireframe.html` section 1/3 — icon
 * + label beneath, evenly split across the row (rev A's shape; the icon-only and
 * outlined-pill variants were dropped in review). [emphasized] draws the 1dp
 * primary border rev D's state *c* puts around "Re-sign in" when the account needs
 * re-auth — not in the wireframe's listed [ActionCell] signature, but there's no
 * other way to carry that border without one.
 */
@Composable
private fun RowScope.ActionCell(
    @DrawableRes icon: Int,
    label: String,
    tint: Color,
    enabled: Boolean,
    emphasized: Boolean = false,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (emphasized) {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                },
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.38f)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(painterResource(icon), null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

/**
 * "Open this URL in a browser, asking which one when there's more than one" — so a
 * Work and a Personal account can route through different browsers, which is the
 * whole reason the choice exists. Always a real external browser, never an in-app
 * tab. Returns the opener and hosts the dialog itself, so every caller gets the
 * same behaviour by asking for it once.
 *
 * Shared by both sign-ins and by the CCRM-26 (Quick Links) account link: *which
 * browser holds this profile's session* is the same question on all three.
 */
@Composable
private fun rememberBrowserOpener(label: String, provider: Provider): (String) -> Unit {
    val context = LocalContext.current
    var pendingUrl by remember { mutableStateOf<String?>(null) }

    pendingUrl?.let { url ->
        val browsers = remember { installedBrowsers(context) }
        AlertDialog(
            onDismissRequest = { pendingUrl = null },
            title = { Text("Open with") },
            text = {
                Column {
                    Text(
                        "Pick the browser where you're signed in to the $label " +
                            "${provider.displayName} account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    for (b in browsers) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    pendingUrl = null
                                    openInBrowser(context, url, b.packageName)
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (b.icon != null) {
                                Image(b.icon, contentDescription = null, Modifier.size(32.dp))
                            } else {
                                Spacer(Modifier.size(32.dp))
                            }
                            Spacer(Modifier.width(16.dp))
                            Text(b.label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingUrl = null }) { Text("Cancel") }
            },
        )
    }

    return { url ->
        val browsers = installedBrowsers(context)
        if (browsers.size >= 2) pendingUrl = url
        else openInBrowser(context, url, browsers.firstOrNull()?.packageName)
    }
}

/**
 * A ChatGPT account's card body (CCRM-54 (ChatGPT Account) part 2), built to
 * `design/provider-identity-wireframe.html` section 4 and, for the status line and
 * action row, `design/accounts-redesign-wireframe.html` rev D (CCRM-65 (Accounts
 * Redesign)). It shares the card header above it — mark, label, [StatusDot],
 * [PlanChip] — and replaces everything else, because a non-Claude account has none
 * of that machinery: no authorize URL, no pasted `code#state`, no QR or
 * desktop-JSON backup, and no ~30-day family estimate to draw an "expires around"
 * line from (CCRM-16 (Sign-in Expiry Accuracy)'s rule that no estimate beats a
 * wrong one — `refreshExpiresAt` stays 0 here).
 *
 * Sign-in opens the [DeviceCodeSheet]; the poll runs while the sheet is open and
 * resumes from [UsageRepository.pendingDeviceSignIn] after process death — fifteen
 * minutes does not justify WorkManager.
 */
@Composable
private fun ChatGptAccountBody(
    repo: UsageRepository,
    profile: Profile,
    label: String,
    use24h: Boolean,
    /** CCRM-56 (Provider Identity): the Add-account sheet starts sign-in at once. */
    autoStart: Boolean = false,
    /** The Add-sheet rule: the sheet was dismissed — remove the account if it is still provisional. */
    onAbandon: () -> Unit = {},
    onStateChanged: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val openWithPicker = rememberBrowserOpener(label, profile.provider)
    var tick by remember { mutableIntStateOf(0) }
    val storeHealthy = CredentialStoreOpener.state.collectAsState().value.healthy
    LaunchedEffect(storeHealthy) { tick++ }
    val hasToken = remember(tick) { repo.hasCredentials(profile) }
    val snapshot = remember(tick) { repo.snapshot(profile) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    // A flow interrupted by process death reopens the sheet where it left off.
    var started by remember { mutableStateOf(repo.pendingDeviceSignIn(profile)) }
    var stage by remember {
        mutableStateOf(if (started != null) DeviceCodeStage.WAITING else null)
    }
    var detail by remember { mutableStateOf<String?>(null) }

    fun bump() {
        tick++
        onStateChanged()
    }

    fun beginDeviceSignIn() {
        scope.launch {
            message = null
            detail = null
            stage = DeviceCodeStage.STARTING
            stage = try {
                started = repo.startDeviceSignIn(profile)
                DeviceCodeStage.WAITING
            } catch (_: CodexDeviceSignIn.Unavailable) {
                // The one failure with its own remedy, and the only 404 that means the
                // flow is off rather than "keep polling" — see CodexDeviceSignIn.
                started = null
                DeviceCodeStage.UNAVAILABLE
            } catch (e: Exception) {
                started = null
                detail = e.message ?: e.javaClass.simpleName
                DeviceCodeStage.FAILED
            }
        }
    }

    // CCRM-56 (Provider Identity): the Add-account sheet's ChatGPT row lands here
    // and starts sign-in immediately, matching Claude's beginSignIn() on its own
    // freshly minted card.
    LaunchedEffect(Unit) {
        if (autoStart && !hasToken && started == null) beginDeviceSignIn()
    }

    // The poll. Keyed on the flow's own id so a "Get a new code" restarts it and a
    // recomposition does not; it stops by clearing `started`.
    LaunchedEffect(started?.deviceAuthId) {
        val flow = started ?: return@LaunchedEffect
        while (true) {
            delay(flow.intervalSec * 1000L)
            val poll = try {
                repo.pollDeviceSignIn(flow)
            } catch (_: Exception) {
                // A dropped connection mid-wait is not a dead flow: the 15-minute cap
                // bounds it, so keep polling rather than throwing the code away.
                continue
            }
            when (poll) {
                CodexDeviceSignIn.Poll.Pending -> Unit
                CodexDeviceSignIn.Poll.Expired -> {
                    repo.cancelDeviceSignIn()
                    started = null
                    stage = DeviceCodeStage.EXPIRED
                    break
                }
                is CodexDeviceSignIn.Poll.Denied -> {
                    repo.cancelDeviceSignIn()
                    started = null
                    detail = "HTTP ${poll.status}"
                    stage = DeviceCodeStage.DENIED
                    break
                }
                is CodexDeviceSignIn.Poll.Granted -> {
                    busy = true
                    val result = repo.completeDeviceSignIn(profile, poll)
                    busy = false
                    started = null
                    if (result.message == "OK") {
                        Polling.schedulePeriodic(context, repo.cacheSettings().pollIntervalMinutes())
                        // Done: the sheet closes and the account's own tab takes over.
                        stage = null
                        message = "$label signed in — usage fetched, polling started."
                    } else {
                        detail = result.message
                        stage = DeviceCodeStage.FAILED
                    }
                    bump()
                    break
                }
            }
        }
    }

    Spacer(Modifier.height(8.dp))
    if (!hasToken) {
        Text(
            "Not signed in",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Button(enabled = !busy, onClick = { beginDeviceSignIn() }) {
            Text("Sign in with a code")
        }
        Spacer(Modifier.height(2.dp))
        Text(
            "Shows a short code to type at auth.openai.com — on this phone or any " +
                "other device. ${DeviceCodeCopy.PREREQUISITE}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        val now = System.currentTimeMillis()
        val backoffUntil = remember(tick) { repo.cacheSettings().backoffUntil(profile) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                AccountStatusLine.chatGpt(snapshot.lastAttemptAt, busy, now),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            RefreshIconButton(
                enabled = !busy,
                onClick = {
                    scope.launch {
                        busy = true
                        val result = repo.refreshNow(profile, manual = true)
                        message = if (result.message == "OK") "Checked — working." else result.message
                        busy = false
                        bump()
                    }
                },
            )
        }
        if (snapshot.authState == AuthState.REAUTH_NEEDED) {
            Text(
                "Sign-in stopped working — sign in with a code below.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (backoffUntil > now) {
            Text(
                "Rate-limited — next try in ${Fmt.dhm(backoffUntil)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        // No "expires around" line, deliberately (CCRM-57 (Provider Plumbing)): the
        // ~30-day family estimate is Anthropic's, and OpenAI's token family has no
        // fixed life we know of. `refreshExpiresAt` stays 0, which is what every
        // expiry surface — this line, the panel strip, the alert — is gated on.
        // "Added" moved into the ⋮ menu's Details… dialog (CCRM-65 (Accounts Redesign)).
        RowDivider()
        Row(Modifier.fillMaxWidth()) {
            ActionCell(
                icon = R.drawable.ic_action_key,
                label = "Sign in with a code",
                tint = MaterialTheme.colorScheme.onSurface,
                enabled = !busy,
                onClick = { beginDeviceSignIn() },
            )
            ActionCell(
                icon = R.drawable.ic_action_sign_out,
                label = "Clear",
                tint = MaterialTheme.colorScheme.error,
                enabled = !busy,
                onClick = {
                    repo.clearCredentials(profile)
                    message = StoreCopy.clearedMessage(label, repo.storeDegraded())
                    bump()
                },
            )
            ActionCell(
                icon = R.drawable.ic_action_open_new,
                label = "Settings",
                tint = MaterialTheme.colorScheme.primary,
                enabled = !busy,
                onClick = { openWithPicker(QuickLinks.accountUrl(profile.provider)) },
            )
        }
        // No Backup method, paste or QR: those move a *desktop* Claude Code token onto
        // the phone. OpenAI's refresh tokens rotate, and redeeming an imported one
        // invalidates the whole family (`refresh_token_reused`) — the phone mints its
        // own, and there is deliberately no other way in.
    }

    message?.let {
        Spacer(Modifier.height(6.dp))
        Text(it, style = MaterialTheme.typography.bodySmall)
    }

    stage?.let { current ->
        DeviceCodeSheet(
            stage = current,
            started = started,
            detail = detail,
            busy = busy,
            onOpenPage = openWithPicker,
            onRetry = { beginDeviceSignIn() },
            onDismiss = {
                repo.cancelDeviceSignIn()
                started = null
                stage = null
                onAbandon()
            },
        )
    }
}

/**
 * CCRM-55 (Antigravity Account): a Gemini account's body under the shared header.
 * Sign-in is the Claude-style paste flow with Google's copy: a Custom Tab (never a
 * WebView — Google refuses them), then the `4/…` code pasted back. design
 * 2026-11-02-antigravity-account.html rev B §2 F2–F7. Nothing here logs a code.
 */
@Composable
private fun GeminiAccountBody(
    repo: UsageRepository,
    profile: Profile,
    label: String,
    autoStart: Boolean = false,
    /** The Add-sheet rule: the sign-in was cancelled — remove the account if it is still provisional. */
    onAbandon: () -> Unit = {},
    onStateChanged: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val openWithPicker = rememberBrowserOpener(label, profile.provider)
    var tick by remember { mutableIntStateOf(0) }
    val storeHealthy = CredentialStoreOpener.state.collectAsState().value.healthy
    LaunchedEffect(storeHealthy) { tick++ }
    val hasToken = remember(tick) { repo.hasCredentials(profile) }
    val snapshot = remember(tick) { repo.snapshot(profile) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var awaiting by remember { mutableStateOf(repo.hasPendingAntigravitySignIn(profile)) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var authUrl by remember { mutableStateOf<String?>(null) }

    fun bump() {
        tick++
        onStateChanged()
    }

    fun begin() {
        message = null
        error = null
        input = ""
        // No secret in this build: Google would accept the sign-in but the exchange can't
        // succeed, so never start one (judge e).
        if (!AntigravitySource.available) return
        awaiting = true
        val url = repo.startAntigravitySignIn(profile)
        authUrl = url
        onStateChanged() // the card hides its email line while the paste step shows
        openWithPicker(url)
    }

    fun finish() {
        scope.launch {
            busy = true
            message = null
            error = null
            val result = repo.completeAntigravitySignIn(profile, input)
            if (result.message == "OK") {
                Polling.schedulePeriodic(context, repo.cacheSettings().pollIntervalMinutes())
                message = GeminiSignIn.successLine(label)
                awaiting = false
                input = ""
            } else {
                error = result.message
            }
            busy = false
            bump()
        }
    }

    LaunchedEffect(Unit) {
        if (autoStart && !hasToken && !awaiting) begin()
    }

    if (awaiting) {
        Spacer(Modifier.height(10.dp))
        com.robin.claudeusage.ui.UnofficialNote(Provider.ANTIGRAVITY)
        Spacer(Modifier.height(12.dp))
        Text(GeminiSignIn.PASTE_TITLE, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(6.dp))
        Text(
            GeminiSignIn.PASTE_BODY,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it; error = null },
            label = { Text(GeminiSignIn.PASTE_LABEL) },
            isError = error != null,
            supportingText = { Text(error ?: GeminiSignIn.PASTE_HELPER) },
            singleLine = true,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                TextButton(
                    onClick = { clipboard.getText()?.text?.let { input = it.trim(); error = null } },
                    enabled = !busy,
                ) { Text("Paste") }
            },
        )
        Spacer(Modifier.height(8.dp))
        SignInActionRow {
            Button(
                enabled = GeminiSignIn.continueEnabled(input, busy, error != null),
                onClick = { finish() },
            ) { Text("Continue") }
            // Rev B F5/F6: under an error the second button is "Start again" in place of "Reopen page".
            if (error != null) {
                TextButton(enabled = !busy, onClick = { begin() }) { Text(GeminiSignIn.START_AGAIN) }
            } else {
                TextButton(enabled = !busy, onClick = { authUrl?.let { openWithPicker(it) } ?: begin() }) {
                    Text("Reopen page")
                }
            }
            TextButton(enabled = !busy, onClick = {
                repo.cancelAntigravitySignIn()
                awaiting = false
                input = ""
                error = null
                message = null
                onStateChanged()
                onAbandon()
            }) { Text("Cancel") }
        }
        return
    }

    Spacer(Modifier.height(8.dp))
    if (!hasToken) {
        Text(
            "Not signed in",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        if (AntigravitySource.available) {
            com.robin.claudeusage.ui.UnofficialNote(Provider.ANTIGRAVITY)
            Spacer(Modifier.height(12.dp))
            Button(enabled = !busy, onClick = { begin() }) { Text(GeminiSignIn.NOT_SIGNED_IN_BUTTON) }
            Spacer(Modifier.height(2.dp))
            Text(
                GeminiSignIn.NOT_SIGNED_IN_HELP,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        val now = System.currentTimeMillis()
        val backoffUntil = remember(tick) { repo.cacheSettings().backoffUntil(profile) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                AccountStatusLine.chatGpt(snapshot.lastAttemptAt, busy, now),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            RefreshIconButton(
                enabled = !busy,
                onClick = {
                    scope.launch {
                        busy = true
                        val result = repo.refreshNow(profile, manual = true)
                        message = if (result.message == "OK") "Checked — working." else result.message
                        busy = false
                        bump()
                    }
                },
            )
        }
        // G1 (rev B): exactly the Claude/ChatGPT re-auth state.
        if (snapshot.authState == AuthState.REAUTH_NEEDED) {
            Text(
                "Sign-in stopped working — re-sign in below.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (backoffUntil > now) {
            Text(
                "Rate-limited — next try in ${Fmt.dhm(backoffUntil)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        RowDivider()
        Row(Modifier.fillMaxWidth()) {
            if (AntigravitySource.available) ActionCell(
                icon = R.drawable.ic_action_key,
                label = "Re-sign in",
                tint = if (snapshot.authState == AuthState.REAUTH_NEEDED) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                enabled = !busy,
                emphasized = snapshot.authState == AuthState.REAUTH_NEEDED,
                onClick = { begin() },
            )
            ActionCell(
                icon = R.drawable.ic_action_sign_out,
                label = "Clear",
                tint = MaterialTheme.colorScheme.error,
                enabled = !busy,
                onClick = {
                    repo.clearCredentials(profile)
                    message = StoreCopy.clearedMessage(label, repo.storeDegraded())
                    bump()
                },
            )
            ActionCell(
                icon = R.drawable.ic_action_open_new,
                label = "Dashboard",
                tint = MaterialTheme.colorScheme.primary,
                enabled = !busy,
                onClick = { openWithPicker(QuickLinks.accountUrl(profile.provider)) },
            )
        }
    }

    message?.let {
        Spacer(Modifier.height(6.dp))
        Text(it, style = MaterialTheme.typography.bodySmall)
    }
}

/**
 * The device-code sheet (CCRM-54 (ChatGPT Account) part 2), built to
 * `design/provider-identity-wireframe.html` section 5. One bottom sheet, five
 * states, all of them the same three parts: the sentence, the code (when there is
 * one), and the buttons. Copy and the state table live in [DeviceCodeCopy] so both
 * are pinned by a test rather than only by eye.
 *
 * The *done* state is the absence of this sheet — the caller drops it the moment the
 * token lands, and the account's own tab takes over behind it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceCodeSheet(
    stage: DeviceCodeStage,
    started: CodexDeviceSignIn.Started?,
    detail: String?,
    busy: Boolean,
    /** The same browser picker Claude's sign-in uses — see [rememberBrowserOpener]. */
    onOpenPage: (String) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val showsCode = DeviceCodeCopy.showsCode(stage) && started != null

    // The code's own clock, ticking in seconds because the user is watching it —
    // Fmt.dhm would sit on "14m" for a minute at a time (noted in CCRM-54 part 1).
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(showsCode, started?.deviceAuthId) {
        while (showsCode) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        // Scrollable because the 30 sp code plus the buttons can outgrow a short
        // sheet at large font scales, and a clipped "Copy code" is a dead end.
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(DeviceCodeCopy.TITLE, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            // CCRM-120 (Unofficial Note): Starting and Waiting only; the error stages keep their own boxes.
            if (com.robin.claudeusage.ui.UnofficialNoteCopy.showsOn(stage)) {
                com.robin.claudeusage.ui.UnofficialNote(Provider.CHATGPT)
                Spacer(Modifier.height(12.dp))
            }
            Text(
                DeviceCodeCopy.body(stage, detail),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (showsCode) {
                val flow = started
                DeviceCodeCopy.hint(stage)?.let { PrerequisiteBox(it, onOpenPage) }
                Spacer(Modifier.height(16.dp))
                Text(
                    DeviceCodeCopy.INSTRUCTION_PREFIX,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SelectionContainer {
                    Text(
                        flow.verifyUrl.removePrefix("https://"),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    DeviceCodeCopy.INSTRUCTION_SUFFIX,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                SelectionContainer {
                    Text(
                        flow.userCode,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 30.sp,
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Code expires in ${Fmt.mmss(flow.expiresAtMs, now)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        DeviceCodeCopy.WAITING_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(16.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onOpenPage(flow.verifyUrl) }) {
                        Text("Open in browser")
                    }
                    OutlinedButton(onClick = {
                        clipboard.setText(androidx.compose.ui.text.AnnotatedString(flow.userCode))
                    }) { Text("Copy code") }
                }
            }

            if (stage == DeviceCodeStage.STARTING || busy) {
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }

            // EXPIRED and DENIED: the same box, below the body and above "Get a new code".
            if (!showsCode) DeviceCodeCopy.hint(stage)?.let { PrerequisiteBox(it, onOpenPage) }

            DeviceCodeCopy.primaryLabel(stage)?.let { primary ->
                Spacer(Modifier.height(16.dp))
                Button(enabled = !busy, onClick = onRetry) { Text(primary) }
            }

            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onDismiss) {
                Text(if (showsCode) "Cancel" else "Close")
            }
        }
    }
}

/**
 * CCBG-33 (Device-Code Prerequisite): the tonal box naming the ChatGPT setting the code
 * depends on, with the one tap that reaches it (design/2026-09-25-tester-fixes-wireframe.md).
 */
@Composable
private fun PrerequisiteBox(text: String, onOpenPage: (String) -> Unit) {
    Spacer(Modifier.height(16.dp))
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Icon(
            Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 1.dp).size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = { onOpenPage(DeviceCodeCopy.SECURITY_SETTINGS_URL) },
                contentPadding = PaddingValues(start = 0.dp, end = 8.dp),
            ) { Text(DeviceCodeCopy.SECURITY_LINK) }
        }
    }
}

/** Inline "paste the code from the sign-in page" step shown after the browser trip. */
@Composable
private fun SignInCompletion(
    busy: Boolean,
    codeInput: String,
    onCodeChange: (String) -> Unit,
    onPaste: () -> Unit,
    onFinish: () -> Unit,
    onReopen: () -> Unit,
    onCancel: () -> Unit,
) {
    Spacer(Modifier.height(10.dp))
    // CCRM-120 (Unofficial Note): the paste step keeps the note above its field (sign in again included).
    com.robin.claudeusage.ui.UnofficialNote(Provider.CLAUDE)
    Spacer(Modifier.height(12.dp))
    Text("Finish signing in", style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(6.dp))
    Text(
        "Sign in on the page that opened, then copy the code it shows and paste it here.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
        value = codeInput,
        onValueChange = onCodeChange,
        label = { Text("Paste the sign-in code") },
        singleLine = true,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
            TextButton(onClick = onPaste, enabled = !busy) { Text("Paste") }
        },
    )
    Spacer(Modifier.height(8.dp))
    SignInActionRow {
        Button(enabled = !busy && codeInput.isNotBlank(), onClick = onFinish) {
            Text("Finish sign-in")
        }
        TextButton(enabled = !busy, onClick = onReopen) { Text("Reopen page") }
        TextButton(enabled = !busy, onClick = onCancel) { Text("Cancel") }
    }
}

/**
 * CCBG-32 (Accounts Button Wrap): the Finish / Reopen / Cancel row. When all three fit, it
 * is the approved one-line row with Cancel at the far end. When they don't — a 360 dp
 * phone, the Fold 7 cover, the inner screen's two-column Accounts, a large font — the
 * buttons wrap in order and Cancel sits at the end of its own line, instead of a plain
 * `Row` squeezing the last child into a one-letter column. A label wider than a whole
 * line wraps inside its button rather than clipping.
 */
@Composable
private fun SignInActionRow(content: @Composable () -> Unit) {
    Layout(content) { measurables, constraints ->
        val gap = 8.dp.roundToPx()
        val width = constraints.maxWidth
        val placeables = measurables.map { it.measure(Constraints(maxWidth = width)) }
        // Lines of (placeable, x). The leading buttons flow left to right; the last one
        // goes to the end of the current line if it fits there, else to its own line.
        val lines = mutableListOf(mutableListOf<Pair<Placeable, Int>>())
        var x = 0
        for ((i, p) in placeables.withIndex()) {
            val last = i == placeables.lastIndex
            val start = if (lines.last().isEmpty()) 0 else x + gap
            if (start + p.width > width && lines.last().isNotEmpty()) {
                lines.add(mutableListOf())
                x = 0
            }
            val px = if (last) width - p.width else if (lines.last().isEmpty()) 0 else x + gap
            lines.last().add(p to px)
            x = px + p.width
        }
        val heights = lines.map { line -> line.maxOf { it.first.height } }
        val total = heights.sum() + gap * (lines.size - 1)
        layout(width, total) {
            var y = 0
            for ((line, h) in lines.zip(heights)) {
                for ((p, px) in line) p.placeRelative(px, y + (h - p.height) / 2)
                y += h + gap
            }
        }
    }
}

@Composable
private fun PlanChip(provider: Provider, plan: String, tier: String?) {
    val color = MaterialTheme.colorScheme.primary
    // API-CONTRACT §11: the provider's own plan name ("Pro 100", "Ultra"), never a multiplier. A tier with
    // no plan renders no chip at all — the caller's gate is on the plan.
    Text(
        Fmt.planLabel(provider, plan, tier),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun PollingSection(repo: UsageRepository) {
    val context = LocalContext.current
    val presets = listOf(5L, 15L, 30L, 60L)
    var interval by remember { mutableLongStateOf(repo.cacheSettings().pollIntervalMinutes()) }
    SectionCard {
        Text("Check usage every", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(10.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            presets.forEachIndexed { index, minutes ->
                SegmentedButton(
                    selected = interval == minutes,
                    onClick = {
                        interval = minutes
                        repo.cacheSettings().setPollIntervalMinutes(minutes)
                        Polling.schedulePeriodic(context, minutes)
                        if (minutes < 15) Polling.chainNext(context, minutes)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = presets.size),
                ) { Text("${minutes}m") }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (interval < 15) "Short intervals use chained jobs; Android may delay them to save battery."
            else "Applies to all configured profiles.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val lastAttempt = repo.profiles().maxOfOrNull { repo.snapshot(it).lastAttemptAt } ?: 0L
        if (lastAttempt > 0) {
            val next = lastAttempt + interval * 60_000
            Text(
                "Next automatic check: " +
                    if (next > System.currentTimeMillis()) "in ~${Fmt.dhm(next)}" else "due now",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * CCRM-56 (Provider Identity), decision 1: the global picker, plus a leading
 * "Per provider" tri-colour swatch — where an install that never touched this
 * picker lands, and a Claude-only account then renders pixel-identical to before
 * this existed. [providerOnlySwatch] draws it; ordinary swatches are otherwise
 * unchanged, minus the two provider-only [Palette] entries (see
 * [Palette.selectableOptions]).
 */
@Composable
private fun ThemeColorPicker(themeName: String, onTheme: (String) -> Unit) {
    val context = LocalContext.current
    val dark = appDark()
    val allOptions = listOf(Palette.PER_PROVIDER, Palette.DYNAMIC) + Palette.selectableOptions.map { it.name }
    for (rowNames in allOptions.chunked(6)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            for (name in rowNames) {
                val selected = name == themeName
                // The amber/yellow dots need a dark check for contrast.
                val checkTint = if (name == "Amber") Color(0xFF412402) else Color.White
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .then(
                            when (name) {
                                Palette.PER_PROVIDER -> Modifier.background(providerOnlySwatch(dark))
                                Palette.DYNAMIC -> Modifier.background(
                                    if (dark) dynamicDarkColorScheme(context).primary
                                    else dynamicLightColorScheme(context).primary
                                )
                                else -> Modifier.background(Palette.color(name, dark))
                            }
                        )
                        .then(
                            if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            else Modifier
                        )
                        .clickable { onTheme(name) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "$name selected",
                            tint = checkTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
    Text(
        "Selected: $themeName" + if (themeName == Palette.DYNAMIC) " (follows your wallpaper)" else "",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * The "Per provider" dot: a sweep of the tracked providers' own colours. Two-way as of
 * 2026-09-08 — CCRM-55 (Antigravity Account) dropped Google, so Antigravity's blue no
 * longer belongs in this sweep.
 */
private fun providerOnlySwatch(dark: Boolean): Brush = Brush.sweepGradient(
    listOf(
        Palette.color(Provider.CLAUDE.themeName, dark),
        Palette.color(Provider.CHATGPT.themeName, dark),
        Palette.color(Provider.CLAUDE.themeName, dark),
    )
)

/**
 * CCRM-56 (Provider Identity), decision 5: "+ Add account" opens this sheet
 * instead of minting a Claude profile directly. Only Claude and ChatGPT are
 * listed — CCRM-55 (Antigravity Account) was dropped 2026-09-08 and reopened
 * 2026-11-02: Gemini's row is the third, shown only when [AntigravitySource.available].
 * Cursor, Copilot and any other out-of-scope provider get no row.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAccountSheet(
    onDismiss: () -> Unit,
    onSample: () -> Unit,
    onPick: (Provider, com.robin.claudeusage.data.AccountTag) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        // CCRM-110 (Account Tags), addendum "Adding and tagging": the Personal | Work control sits above the provider
        // rows (a row tap is the commit), Personal selected every time the sheet opens. The sheet scrolls once it
        // outgrows the screen (font 2.0 on a 360 dp phone).
        var tag by remember { mutableStateOf(com.robin.claudeusage.data.AccountTag.PERSONAL) }
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text("Add account", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            com.robin.claudeusage.ui.AddSheetTagControl(tag) { tag = it }
            Spacer(Modifier.height(16.dp))
            AddAccountRow(
                Provider.CLAUDE,
                "Signs in through your browser, then paste the code back — as before.",
                onClick = { onPick(Provider.CLAUDE, tag) },
            )
            Spacer(Modifier.height(14.dp))
            AddAccountRow(
                Provider.CHATGPT,
                "Shows a short code to type at auth.openai.com — on this phone or any other " +
                    "device. ${DeviceCodeCopy.PREREQUISITE}",
                onClick = { onPick(Provider.CHATGPT, tag) },
            )
            // CCRM-55 (Antigravity Account): the third row, only in a build that carries
            // the client secret — without it today's two rows.
            if (Provider.ANTIGRAVITY in GeminiSignIn.addRowProviders(AntigravitySource.available)) {
                Spacer(Modifier.height(14.dp))
                AddAccountRow(
                    Provider.ANTIGRAVITY,
                    GeminiSignIn.ROW_SUBTITLE,
                    onClick = { onPick(Provider.ANTIGRAVITY, tag) },
                )
            }
            // CCRM-113 (Sample Port): the last row, under a divider; it ignores the Personal | Work control above.
            com.robin.claudeusage.ui.SampleAddRow(onSample, footnote = com.robin.claudeusage.ui.UnofficialNoteCopy.ADD_FOOTNOTE)
        }
    }
}

@Composable
private fun AddAccountRow(provider: Provider, subtitle: String, onClick: () -> Unit) {
    val dark = appDark()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        ProviderMark(provider, size = 28.dp, tint = Palette.color(provider.themeName, dark))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(provider.displayName, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * CCRM-71 (Account Order): the `Reorder` sheet — one column, live drag, no confirm.
 * `profiles` is the caller's own registry-order list (already `remember(namesTick)`-
 * gated there), so a move made in here recomposes the caller, which hands a freshly
 * ordered list straight back down — that's what makes the cards behind the scrim
 * reorder as their own confirmation, per the roadmap entry's design.
 *
 * The drag mechanics — the offset state, the row-height quantisation, the 48dp
 * handle, the dragging-row visuals, the TalkBack actions — live in
 * `ui/ReorderList.kt`, shared with CCRM-72 (Main Screen Redesign)'s `LayoutSheet`
 * rather than copied a second time. What stays here is what's specific to
 * reordering *accounts*: a boundary crossing means `ProfileRegistry.move`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReorderAccountsSheet(
    repo: UsageRepository,
    profiles: List<Profile>,
    labels: Map<Profile, String>,
    onMoved: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()) {
                Text(
                    "Account order",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Sets the tab order everywhere.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(8.dp))

                val rowHeightPx = with(LocalDensity.current) { 56.dp.toPx() }
                val dragState = rememberReorderDragState()
                // Read fresh inside the drag callback without restarting it: profiles
                // gets a new List instance every time a mid-drag move recomposes the
                // caller, and keying pointerInput on it would cancel the gesture
                // mid-drag the very first time a row crossed a boundary.
                val liveProfiles by rememberUpdatedState(profiles)
                val dark = appDark()

                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(profiles, key = { it.key }) { profile ->
                        val idx = profiles.indexOfFirst { it.key == profile.key }
                        val signedIn = repo.hasCredentials(profile)
                        val plan = repo.plan(profile)
                        val tier = repo.tier(profile)
                        val accent = Palette.color(Palette.accentName(repo.cacheSettings(), profile), dark)
                        ReorderRow(
                            modifier = Modifier.animateItem(),
                            profile = profile,
                            label = labels[profile] ?: profile.label,
                            signedIn = signedIn,
                            plan = plan,
                            tier = tier,
                            accent = accent,
                            isDragging = dragState.isDragging(profile.key),
                            dragOffsetPx = dragState.offsetFor(profile.key),
                            canMoveUp = idx > 0,
                            canMoveDown = idx in 0 until profiles.lastIndex,
                            onMoveUp = {
                                repo.registry().move(profile.key, idx - 1)
                                onMoved()
                            },
                            onMoveDown = {
                                repo.registry().move(profile.key, idx + 1)
                                onMoved()
                            },
                            onDragStart = { dragState.start(profile.key) },
                            onDragBy = { deltaY ->
                                dragState.dragBy(deltaY, rowHeightPx) { shift ->
                                    val from = liveProfiles.indexOfFirst { it.key == profile.key }
                                    if (from < 0) {
                                        false
                                    } else {
                                        val to = (from + shift).coerceIn(0, liveProfiles.lastIndex)
                                        if (to != from) {
                                            repo.registry().move(profile.key, to)
                                            onMoved()
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                }
                            },
                            onDragEnd = { dragState.end() },
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(end = 12.dp, top = 4.dp, bottom = 6.dp),
                ) { Text("Done") }
            }
        }
    }
}

@Composable
private fun ReorderRow(
    profile: Profile,
    label: String,
    signedIn: Boolean,
    plan: String?,
    tier: String?,
    accent: Color,
    isDragging: Boolean,
    dragOffsetPx: Float,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragStart: () -> Unit,
    onDragBy: (Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = appDark()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .reorderRowTransform(isDragging, dragOffsetPx)
            .height(56.dp)
            .padding(horizontal = 16.dp)
            // The whole row is one TalkBack stop with `Move up`/`Move down` custom
            // actions — correct here, per the roadmap entry, because the sheet is
            // genuinely a single column, not a 2D grid like the alternating cards
            // behind it.
            .reorderAccessibility(canMoveUp, canMoveDown, onMoveUp, onMoveDown),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .then(
                    if (signedIn) {
                        Modifier.background(if (dark) Color(0xFF81C995) else Color(0xFF188038))
                    } else {
                        Modifier.border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                    }
                ),
        )
        Spacer(Modifier.width(10.dp))
        ProviderMark(profile.provider, size = 24.dp, tint = accent)
        Spacer(Modifier.width(10.dp))
        Text(
            label,
            fontSize = 16.sp,
            color = if (signedIn) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        // Absent when not signed in — nothing to show a plan for yet.
        if (signedIn && plan != null) {
            Spacer(Modifier.width(8.dp))
            PlanChip(profile.provider, plan, tier)
        }
        DragHandle(
            dragKey = profile.key,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            onDragStart = onDragStart,
            onDragBy = onDragBy,
            onDragEnd = onDragEnd,
        )
    }
}

/**
 * CCRM-56 (Provider Identity), decision 1: the ⋮ → "Accent colour…" sheet. Same
 * grid as [ThemeColorPicker] minus "Per provider"/"Material You" — Material You
 * is global-only — plus a leading "Provider colour (default)" swatch, drawn in
 * the provider's own colour, that clears the override.
 */
@Composable
private fun AccentColorDialog(
    profile: Profile,
    cache: UsageCache,
    onDismiss: () -> Unit,
    onPicked: () -> Unit,
) {
    val dark = appDark()
    val current = cache.accountAccent(profile)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("Accent colour · ${profile.provider.displayName}") },
        text = {
            Column {
                val allNames = listOf<String?>(null) + Palette.selectableOptions.map { it.name }
                for (rowNames in allNames.chunked(6)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        for (name in rowNames) {
                            val selected = name == current
                            val dotColor = name?.let { Palette.color(it, dark) }
                                ?: Palette.color(profile.provider.themeName, dark)
                            val checkTint = if (name == "Amber") Color(0xFF412402) else Color.White
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .then(
                                        if (selected) {
                                            Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else Modifier
                                    )
                                    .clickable {
                                        cache.setAccountAccent(profile, name)
                                        onPicked()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = (name ?: "Provider colour (default)") + " selected",
                                        tint = checkTint,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                Text(
                    "Selected: " + (current ?: "Provider colour (default)"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun AboutCard(debugUnlocked: Boolean, onDebugUnlock: () -> Unit) {
    val context = LocalContext.current
    var taps by remember { mutableIntStateOf(0) }
    // Fallback message when no email app is configured to take the feedback intent.
    var emailFallback by remember { mutableStateOf<String?>(null) }
    val versionName = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
        } catch (_: Exception) {
            "?"
        }
    }
    Card {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painterResource(R.drawable.ic_launcher),
                contentDescription = null,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text("Cooldown", style = MaterialTheme.typography.titleMedium)
            Text(
                "Version $versionName",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        if (!debugUnlocked && ++taps >= DEBUG_UNLOCK_TAPS) onDebugUnlock()
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
            if (debugUnlocked) {
                Text(
                    "Debug tools unlocked until the app is closed",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("Made by Robin Richard Rajan", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Built with Claude Code",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            // Only button left here — "Check for updates" moved to the UPDATES
            // section above (CCRM-28), so a single Row fits every width class.
            OutlinedButton(onClick = {
                val email = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$FEEDBACK_EMAIL")
                    putExtra(Intent.EXTRA_SUBJECT, "Cooldown feedback (v$versionName)")
                }
                try {
                    context.startActivity(
                        Intent.createChooser(email, "Share feedback")
                    )
                } catch (_: Exception) {
                    // No email app configured — surface the address instead.
                    emailFallback = "Email me at $FEEDBACK_EMAIL"
                }
            }) { Text("Share feedback") }
            // CCRM-89 (Privacy Policy), wireframe rev B §2: a centred TextButton 8 dp below
            // "Share feedback", the same in both flavors; its 48 dp touch target moves the
            // disclaimer down, 4 dp below it.
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { openInBrowser(context, PRIVACY_POLICY_URL, null) }) {
                Text("Privacy policy")
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Unofficial. Not affiliated with, endorsed by, or supported by Anthropic, OpenAI or Google. " +
                    "\"Claude\" is a trademark of Anthropic, PBC. \"ChatGPT\" is a trademark of OpenAI. " +
                    "\"Gemini\" and \"Antigravity\" are trademarks of Google LLC.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }

    emailFallback?.let { message ->
        AlertDialog(
            onDismissRequest = { emailFallback = null },
            confirmButton = {
                TextButton(onClick = { emailFallback = null }) { Text("OK") }
            },
            text = { Text(message) },
        )
    }
}

/**
 * Why the trend chart is or isn't showing. `Projection` binds history points to a
 * window by exact `resets_at` equality, so if the server's `resets_at` drifts
 * mid-window every earlier point orphans and the chart goes quiet. The distinct
 * counts below are the test for that: more than one value for a live window means
 * drift, not missing data.
 */
@Composable
private fun TrendDiagnostics(repo: UsageRepository, use24h: Boolean) {
    SectionCard {
        Text("Trend samples", style = MaterialTheme.typography.bodyLarge)
        for (profile in repo.profiles()) {
            val points = remember(profile) { repo.history().points(profile) }
            val data = repo.snapshot(profile).data
            Spacer(Modifier.height(8.dp))
            Text(
                repo.cacheSettings().profileLabel(profile),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            if (points.isEmpty()) {
                Text(
                    "no history points recorded",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                continue
            }
            val lines = buildList {
                add("history points: ${points.size} · oldest ${Fmt.ago(points.first().at)}")
                val session = data?.session?.resetsAt?.toEpochMilli()
                val weekly = data?.weekly?.resetsAt?.toEpochMilli()
                if (session != null) {
                    val bound = Projection.sessionSamples(points, session, Projection.SESSION_MS).size
                    val distinct = points.map { it.sessionResetAt }.filter { it > 0 }.distinct().size
                    add("5-hour resets_at ${Fmt.dayTime(java.time.Instant.ofEpochMilli(session), use24h)}")
                    add("  bound to it: $bound · distinct in history: $distinct")
                } else add("5-hour: no resets_at in the payload")
                if (weekly != null) {
                    val bound = Projection.weeklySamples(points, weekly, Projection.WEEKLY_MS).size
                    val distinct = points.map { it.weeklyResetAt }.filter { it > 0 }.distinct().size
                    add("7-day resets_at ${Fmt.dayTime(java.time.Instant.ofEpochMilli(weekly), use24h)}")
                    add("  bound to it: $bound · distinct in history: $distinct")
                } else add("7-day: no resets_at in the payload")
            }
            for (line in lines) {
                Text(
                    line,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "A chart needs 2+ bound samples, 20 min of span, and 1% of movement. " +
                "\"distinct in history\" above 1 for a live window means resets_at moved " +
                "and older points no longer match.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * R8 (CCRM-15 (Above-Pace Verification)): the synthetic-series switch, in the release
 * build behind the 7-tap unlock. The mode is in memory only; Main's banner is its other
 * off switch, and process death turns it off too. Wireframe rev D §9c.
 */
@Composable
private fun SyntheticSeriesCard(cache: UsageCache) {
    val context = LocalContext.current
    val mode by SyntheticSeries.mode.collectAsState()
    SectionCard {
        Text(
            "Synthetic series",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (m in SyntheticSeries.Mode.entries) {
                FilterChip(
                    selected = mode == m,
                    onClick = {
                        SyntheticSeries.set(m)
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                    },
                    label = { Text(m.label) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = {
            context.startActivity(com.robin.claudeusage.widgets.FacesGalleryActivity.intent(context))
        }) { Text("Faces gallery") }
    }
}

@Composable
private fun DebugSection(repo: UsageRepository, onAccountsChanged: () -> Unit) {
    var showDebug by remember { mutableStateOf(false) }
    var accountsTick by remember { mutableIntStateOf(0) }
    val profiles = remember(accountsTick) { repo.profiles() }
    var debugProfile by remember { mutableStateOf(profiles.first()) }
    SectionCard {
        // CCRM-54 (ChatGPT Account) part 1: the only way to make a ChatGPT account
        // until CCRM-56 (Provider Identity) builds the real "+ Add account" sheet with
        // its three rows. Debug-gated precisely because it is not the approved design.
        OutlinedButton(onClick = {
            repo.addProfile(provider = Provider.CHATGPT)
            accountsTick++
            onAccountsChanged()
        }) { Text("+ Add ChatGPT account") }
        Spacer(Modifier.height(4.dp))
        Text(
            "Scaffolding for the payload capture. The real Add-account sheet lands in " +
                "CCRM-56; sign in from the new card above with \"Sign in with a code\".",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        // CCRM-16: the ~30-day family estimate has never been verified against a
        // real expiry — this age readout is how we learn the true number the first
        // time a family dies of old age rather than revocation.
        val signInAges = remember {
            val now = System.currentTimeMillis()
            profiles.joinToString(" · ") { p ->
                val label = repo.cacheSettings().profileLabel(p)
                val added = repo.tokenAddedAt(p)
                when {
                    !repo.hasCredentials(p) || added <= 0 -> "$label —"
                    repo.refreshExpiryEstimated(p) ->
                        "$label ${(now - added) / SignInExpiry.DAY_MS}d " +
                            "(est. ~${OAuthSignIn.ESTIMATED_FAMILY_MS / SignInExpiry.DAY_MS}d)"
                    else -> "$label ${(now - added) / SignInExpiry.DAY_MS}d (exact)"
                }
            }
        }
        Text(
            "Sign-in age: $signInAges",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { showDebug = !showDebug }) {
                Text(if (showDebug) "Hide raw response" else "Show last raw response")
            }
            Spacer(Modifier.width(8.dp))
            if (showDebug) {
                // Cycles every account rather than flip-flopping two, or a third account
                // would be unreachable from the dev tools (CCRM-6 (Multi-Account)).
                OutlinedButton(onClick = {
                    val i = profiles.indexOf(debugProfile)
                    debugProfile = profiles[(i + 1).mod(profiles.size)]
                }) { Text(repo.cacheSettings().profileLabel(debugProfile)) }
            }
        }
        if (showDebug) {
            Spacer(Modifier.height(8.dp))
            // Redacted for the same reason the capture button's output is: this box
            // exists to be copied out, and a ChatGPT payload names the account holder
            // (CCRM-54 (ChatGPT Account)). Keys and structure survive, which is all a
            // shape check needs.
            val raw = repo.snapshot(debugProfile).rawJson?.let { AppLog.redactPayload(it) }
                ?: "(nothing cached yet for ${repo.cacheSettings().profileLabel(debugProfile)})"
            SelectionContainer {
                Text(
                    raw,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(8.dp),
                        )
                        .padding(12.dp),
                )
            }
            // Key names (never values) of the last sign-in's token response —
            // settles whether `rate_limit_tier` is in ours (CCRM-38 verify-first).
            Spacer(Modifier.height(8.dp))
            Text(
                "Sign-in token keys: " +
                    (repo.signInTokenKeys(debugProfile) ?: "(no native sign-in recorded yet)"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    // The probe sends a live token to a typed path and shows the raw body, so it stays in
    // debug builds only: no build published on GitHub or Play carries it (Robin, 2026-10-01,
    // CCRM-89 (Privacy Policy)).
    if (BuildConfig.DEBUG) EndpointProbe(repo)
}

/**
 * Paths worth trying first, in order. The first is a control: it is the endpoint we
 * already read successfully, so a non-200 there means the probe itself is broken and
 * nothing below it can be trusted. `bootstrap` is included because the org uuid the
 * balance path needs appears nowhere in our own payload.
 */
private val PROBE_PRESETS = listOf(
    "/api/oauth/usage",
    "/api/bootstrap",
    "/api/organizations",
    "/api/account",
)

/**
 * Endpoint probe (CCBG-6). GETs a path on an allowlisted host with a profile's token and
 * shows status + body.
 *
 * It exists because the credit **balance** the Claude app displays is not in the payload
 * we read: its APK fetches `organizations/{uuid}/usage` on `api.claude.ai`, while we read
 * `/api/oauth/usage` on `api.anthropic.com`, where `spend.balance` is permanently null.
 * The open question is whether our subscription OAuth token authenticates there at all.
 *
 * Deliberately GET-only, host-allowlisted, and non-caching — see `ApiClient.probe` and
 * `UsageRepository.probeEndpoint`. Request headers are never rendered, because the output
 * is meant to be copied out and the bearer token must not ride along with it.
 */
@Composable
private fun EndpointProbe(repo: UsageRepository) {
    val scope = rememberCoroutineScope()
    val profiles = remember { repo.profiles() }
    var profile by remember { mutableStateOf(profiles.first()) }
    // ANTHROPIC, not CLAUDE_AI: every preset path below lives on api.anthropic.com, so the
    // default pairing used to 404 on the first Probe tap until you noticed the host button.
    var host by remember { mutableStateOf(ApiClient.ProbeHost.ANTHROPIC) }
    var path by remember { mutableStateOf(PROBE_PRESETS.first()) }
    var running by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    SectionCard {
        Text("Endpoint probe", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            "GET only, on an allowlisted host, with this profile's token. Nothing is " +
                "parsed or cached. Skim the body for an org id or email before sharing it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = {
                profile = profiles[(profiles.indexOf(profile) + 1).mod(profiles.size)]
            }) { Text(repo.cacheSettings().profileLabel(profile)) }
            Spacer(Modifier.width(8.dp))
            // Cycles the whole allowlist: with CCRM-54 (ChatGPT Account) it has three
            // entries, and a flip-flop would leave the third unreachable.
            OutlinedButton(onClick = {
                val hosts = ApiClient.ProbeHost.entries
                host = hosts[(hosts.indexOf(host) + 1).mod(hosts.size)]
            }) { Text(host.origin.removePrefix("https://")) }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = path,
            onValueChange = { path = it },
            label = { Text("Path") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))
        FlowRow {
            PROBE_PRESETS.forEach { preset ->
                FilterChip(
                    selected = path == preset,
                    onClick = { path = preset },
                    label = { Text(preset, style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            enabled = !running,
            onClick = {
                scope.launch {
                    running = true
                    result = "Probing ${host.origin}$path …"
                    val resp = repo.probeEndpoint(profile, host, path)
                    result = when (resp) {
                        null -> "No credentials for ${profile.label}"
                        else -> "GET ${host.origin}$path\nHTTP ${resp.code}\n\n${resp.body}"
                    }
                    running = false
                }
            },
        ) { Text(if (running) "Probing…" else "Probe") }
        result?.let { text ->
            Spacer(Modifier.height(8.dp))
            SelectionContainer {
                Text(
                    text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(8.dp),
                        )
                        .padding(12.dp),
                )
            }
        }
    }
}

@Composable
private fun NoteCard(text: String, positive: Boolean) {
    val dark = appDark()
    val tint = if (positive) {
        if (dark) Color(0xFF81C995) else Color(0xFF188038)
    } else {
        Palette.warn(dark)
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = tint,
            modifier = Modifier.padding(12.dp),
        )
    }
}

// --- shared bits ---

@Composable
private fun ResetModeRow(label: String, profile: Profile, window: String, cache: UsageCache) {
    val context = LocalContext.current
    var mode by remember(profile) { mutableStateOf(cache.resetPingMode(profile, window)) }
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        val options = listOf(
            UsageCache.RESET_OFF to "Off",
            UsageCache.RESET_SMART to "If busy",
            UsageCache.RESET_ALWAYS to "Always",
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (value, text) ->
                SegmentedButton(
                    selected = mode == value,
                    onClick = {
                        mode = value
                        cache.setResetPingMode(profile, window, value)
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                ) { Text(text) }
            }
        }
    }
}

/**
 * The app log (CCRM-34 (Diagnostics Log)), grown from the window-ping trace:
 * polls, reset pings and token renewals, levelled and categorised.
 * Shows the tail in-app; Share hands the recent lines to any mail/chat app,
 * which is the whole point — "paste your log" is the only realistic way to
 * diagnose someone else's phone. Never contains tokens, headers, or the
 * code_verifier (hard rule in `AppLog`).
 */
@Composable
private fun AppLogCard(cache: UsageCache) {
    val context = LocalContext.current
    var tail by remember { mutableStateOf<List<String>>(emptyList()) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var level by remember { mutableStateOf(cache.logLevel()) }

    LaunchedEffect(refreshTick) {
        tail = withContext(Dispatchers.IO) {
            try {
                val f = AppLog.file(context)
                if (f.exists()) f.readLines().takeLast(12) else emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    SectionCard {
        Text("App log", style = MaterialTheme.typography.bodyLarge)
        Text(
            "What the app does in the background — polls, alerts, sign-in renewals. " +
                "Share it when reporting a problem; it never contains " +
                "tokens. Pull the full file with:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "adb pull ${AppLog.file(context).absolutePath}",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, text) in listOf("info" to "Info", "debug" to "Debug")) {
                FilterChip(
                    selected = level == value,
                    onClick = {
                        level = value
                        cache.setLogLevel(value)
                    },
                    label = { Text(text) },
                )
            }
        }
        Text(
            if (level == "debug")
                "Debug adds routine successes — turn it on only while chasing something."
            else "Info records failures, alerts and decisions; routine successes stay out.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        if (tail.isEmpty()) {
            Text(
                "Nothing logged yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            for (line in tail) {
                Text(
                    line,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { refreshTick++ }) { Text("Reload") }
            OutlinedButton(onClick = {
                // Recent lines as plain text — no FileProvider, nothing the
                // receiving app has to know how to open.
                val body = try {
                    AppLog.file(context).readLines().takeLast(400).joinToString("\n")
                } catch (_: Exception) {
                    ""
                }
                val send = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_SUBJECT, "Cooldown app log")
                    .putExtra(Intent.EXTRA_TEXT, body.ifEmpty { "(log is empty)" })
                context.startActivity(Intent.createChooser(send, "Share app log"))
            }) { Text("Share") }
            OutlinedButton(onClick = {
                AppLog.clear(context)
                refreshTick++
            }) { Text("Clear") }
        }
    }
}

/**
 * CCRM-96 (Weekly First), CCRM-99 (Model Limits Toggle): the account's Headline group
 * (`design/2026-11-02-weekly-first-pace.html` §6 G1/G2, caption per `-vs-pace-display.html`
 * F2) and its Model limits group (`-model-limits-toggle.html` G1–G3), in a sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountHeadlineSheet(
    repo: UsageRepository,
    profile: Profile,
    label: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val cache = repo.cacheSettings()
    val data = remember(profile) { repo.snapshot(profile).data }
    var headline by remember(profile) { mutableStateOf(cache.headline(profile)) }
    var showLimits by remember(profile) { mutableStateOf(cache.showModelLimits(profile)) }
    var statusIcon by remember(profile) { mutableStateOf(cache.statusIcon(profile)) }
    // CCBG-65 (Sheet Under Taskbar): the sheet opens fully (a half-open sheet hid its last
    // rows), scrolls, and pads for the navigation bar and a large screen's taskbar; the padding
    // takes only what the sheet's own insets have not consumed, so a phone is not padded twice.
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets.tappableElement).only(WindowInsetsSides.Bottom),
                )
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(profile.provider, size = 20.dp, tint = Palette.color(Palette.accentName(cache, profile), appDark()))
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.titleMedium)
            }
            // CCRM-121 (No 5h Hidden), wireframe 2026-11-29 §1e: a plan with no 5h has no Headline and no
            // Status-bar icon group (they were greyed at 45%); the sheet is its Model limits group.
            val fiveHourGroups = headlineGroupsShown(hasReading = data != null, hasSession = data?.session != null)
            if (fiveHourGroups) {
                Spacer(Modifier.height(16.dp))
                HeadlineGroup(
                    headline = headline,
                    hasSession = data?.session != null,
                    onChange = {
                        headline = it
                        cache.setHeadline(profile, it)
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                    },
                )
                // CCRM-103 (Hybrid Notification), shape grammar rev D §4b: between Headline and Model limits.
                Spacer(Modifier.height(18.dp))
                StatusIconGroup(
                    choice = statusIcon,
                    hasSession = data?.session != null,
                    accent = Palette.color(Palette.accentName(cache, profile), appDark()),
                    onChange = {
                        statusIcon = it
                        cache.setStatusIcon(profile, it)
                        com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                    },
                )
            }
            val caps = data?.modelCaps.orEmpty()
            // G3: no Model limits group while the plan reports none.
            if (caps.isNotEmpty()) {
                Spacer(Modifier.height(if (fiveHourGroups) 18.dp else 16.dp))
                SectionLabel("Model limits")
                ToggleRow(
                    title = "Show model limits",
                    subtitle = modelLimitsSubtitle(caps.map { it.modelName to it.window.percent }, showLimits),
                    checked = showLimits,
                ) {
                    showLimits = it
                    cache.setShowModelLimits(profile, it)
                    com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                }
            }
        }
    }
}

/** The segmented Weekly · 5-hour · Auto row, greyed with its reason on an account with no 5h (G2). */
@Composable
internal fun HeadlineGroup(headline: Headline, hasSession: Boolean, onChange: (Headline) -> Unit) {
    SectionLabel("Headline")
    val dim = if (hasSession) 1f else 0.45f
    Column(Modifier.alpha(dim)) {
        Text(
            // Since the shape grammar (rev D §4b) the Headline no longer picks the status-bar window.
            "What the notification, new widgets and the card order lead with",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(8.dp))
        val options = listOf(Headline.WEEKLY to "Weekly", Headline.FIVE_HOUR to "5-hour", Headline.AUTO to "Auto")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { i, (value, text) ->
                SegmentedButton(
                    selected = headline == value,
                    onClick = { onChange(value) },
                    enabled = hasSession,
                    shape = SegmentedButtonDefaults.itemShape(i, options.size),
                    label = { Text(text) },
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            headlineCaption(hasSession),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * CCRM-103 (Hybrid Notification), rev D §4b: the account's Status-bar icon, "5h ring" (the
 * default) or "Weekly bar", each option carrying its glyph at 16 dp. A plan with no 5h
 * shows it greyed at "Weekly bar" with its reason, as the Headline group is greyed.
 */
@Composable
internal fun StatusIconGroup(
    choice: StatusIconChoice,
    hasSession: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onChange: (StatusIconChoice) -> Unit,
) {
    SectionLabel("Status-bar icon")
    val dim = if (hasSession) 1f else 0.45f
    val shown = if (hasSession) choice else StatusIconChoice.WEEKLY_BAR
    val context = LocalContext.current
    val dark = appDark()
    Column(Modifier.alpha(dim)) {
        Text("What the status bar shows for this account", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))
        val options = listOf(
            Triple(StatusIconChoice.RING, "5h ring", com.robin.claudeusage.data.StatusGlyph.RING),
            Triple(StatusIconChoice.WEEKLY_BAR, "Weekly bar", com.robin.claudeusage.data.StatusGlyph.WEEKLY_BAR),
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { i, (value, text, glyph) ->
                // The page's sample: Teams' 5h at 34% against 53%, or its Weekly at 52% against 39%.
                val bmp = remember(glyph, dark, accent) {
                    val pct = if (glyph == com.robin.claudeusage.data.StatusGlyph.RING) 34.0 else 52.0
                    val gone = if (glyph == com.robin.claudeusage.data.StatusGlyph.RING) 53.3 else 38.9
                    com.robin.claudeusage.ui.UsageIcon.drawGlyph(
                        context, glyph, pct, false, gone,
                        com.robin.claudeusage.ui.Palette.barColor(pct, accent, dark).toArgb(), dark, true,
                    ).asImageBitmap()
                }
                SegmentedButton(
                    selected = shown == value,
                    onClick = { onChange(value) },
                    enabled = hasSession,
                    shape = SegmentedButtonDefaults.itemShape(i, options.size),
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.foundation.Image(bmp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(text)
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            if (hasSession) "Either turns to a red cross while you are out."
            else "This plan has no 5-hour window, so the status bar always shows the Weekly bar.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * CCRM-121 (No 5h Hidden), §1e: the sheet's Headline and Status-bar icon groups are absent on a
 * plan known to have no 5-hour window; an account not read yet keeps them (greyed, as before).
 */
internal fun headlineGroupsShown(hasReading: Boolean, hasSession: Boolean): Boolean = !hasReading || hasSession

/**
 * CCRM-121 (No 5h Hidden), §1e: the ⋮ menu's "Headline…" item — only for a signed-in account, and
 * on a plan with no 5h only while the reading has a model cap (the sheet is then its Model limits).
 */
internal fun headlineMenuShown(hasToken: Boolean, hasReading: Boolean, hasSession: Boolean, hasCaps: Boolean): Boolean =
    hasToken && (headlineGroupsShown(hasReading, hasSession) || hasCaps)

/**
 * CCRM-121 (No 5h Hidden), §1e: Reset pings' "5h reset" row, absent on a plan known to have no
 * 5-hour window (an account not read yet keeps it). Only the row goes; the stored mode stays.
 */
internal fun fiveHourResetRowShown(hasReading: Boolean, hasSession: Boolean): Boolean = !hasReading || hasSession

/** G1's Auto explanation, or G2's reason the row is greyed (now only on an account not read yet). */
internal fun headlineCaption(hasSession: Boolean): String =
    if (hasSession) "Auto shows Weekly, and switches to 5h while 5h is past 90% or on course to run out before it resets."
    else "This plan has no 5-hour window, so Weekly is always the headline."

/**
 * The switch's subtitle: shown, the limits with their reading ("Fable · 30% this week");
 * hidden, what is hidden and that the limit still applies.
 */
internal fun modelLimitsSubtitle(caps: List<Pair<String, Double?>>, shown: Boolean): String {
    val names = caps.joinToString(", ") { it.first }
    return if (shown) {
        caps.joinToString(", ") { (name, pct) -> "$name · ${(pct ?: 0.0).toInt()}% this week" }
    } else if (caps.size == 1) {
        "Hidden: $names. The limit still applies to that model; Cooldown just stops drawing it."
    } else {
        "Hidden: $names. The limits still apply to those models; Cooldown just stops drawing them."
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

@Composable
internal fun SectionCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card { Column(Modifier.fillMaxWidth().padding(16.dp), content = content) }
}

@Composable
internal fun RowDivider() {
    HorizontalDivider(Modifier.padding(vertical = 10.dp))
}

@Composable
internal fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    val dim = if (enabled) 1f else 0.38f
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = dim),
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = dim),
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun LinkRow(title: String, subtitle: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * CCBG-35 (Tab Clip): when the Settings tabs can stay a fixed row. 10 dp a side rather than
 * Material's 16, so "Appearance" fits the ~102 dp four tabs get at 410 dp (decision 4 of the
 * Settings Diet wireframe); the scrolling fallback uses Material's 16.
 */
internal object SettingsTabs {
    val FIXED_PADDING = 10.dp
    val SCROLL_PADDING = 16.dp

    /** Every title, plus its padding, fits an equal share of the row. All in px. */
    fun fit(titleWidths: List<Float>, share: Float, padding: Float): Boolean =
        titleWidths.all { it + padding <= share }
}

/**
 * CCRM-103 (Hybrid Notification), shape grammar rev D §1e: Appearance › Usage end mark,
 * after Usage display. Three choices, Line the default; each preview is an over-pace ring
 * and bar (64% against a 52% mark) drawn with that choice.
 */
@Composable
internal fun UsageEndMarkGroup(selected: UsageEndMark, onChange: (UsageEndMark) -> Unit) {
    Text("Usage end mark", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    Text(
        "How a bar or ring ends at your usage",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(6.dp))
    val choices = listOf(UsageEndMark.ROUND to "Round", UsageEndMark.LINE to "Line", UsageEndMark.PACE to "Pace colour")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((value, text) in choices) {
            FilterChip(selected = selected == value, onClick = { onChange(value) }, label = { Text(text) })
        }
    }
    Spacer(Modifier.height(10.dp))
    val accent = MaterialTheme.colorScheme.primary
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
        for ((value, _) in choices) {
            androidx.compose.runtime.CompositionLocalProvider(LocalUsageEndMark provides value) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GrammarRingBox(
                        size = 36.dp, pct = 64.0, elapsed = 52.0, accent = accent, figure = null,
                        description = "",
                        surface = MaterialTheme.colorScheme.surface,
                    )
                    Box(Modifier.width(54.dp)) {
                        UsageBarLine(
                            percent = 64.0, fillColor = barFill(64.0), height = 8.dp, elapsedPercent = 52.0,
                            surface = MaterialTheme.colorScheme.surface,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Appearance › Summary order (Robin, 2026-11-02; BEHAVIOR-MOBILE §6): Your order (default) · Most room
 * first · Resets soonest · Most used, as wrapping chips like the other Appearance choices.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun SummaryOrderGroup(cache: com.robin.claudeusage.data.UsageCache) {
    var order by remember { mutableStateOf(cache.summaryOrder()) }
    Text("Summary order", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (value in com.robin.claudeusage.data.SummaryOrder.entries) {
            FilterChip(
                selected = order == value,
                onClick = {
                    order = value
                    cache.setSummaryOrder(value)
                },
                label = { Text(value.label) },
            )
        }
    }
}

/**
 * Appearance › Tag marks (CCRM-118 (Header Glyphs), approved 2026-11-13): whether a tag's mark is drawn on account tabs,
 * the Summary rows and the snapshot; the tag itself, Settings and the Summary filter are untouched. Two 48 dp switch
 * rows with the tag's 20 dp outlined glyph. TalkBack: "Tag marks" (heading), "Personal, switch, on", then the note.
 */
@Composable
internal fun TagMarksGroup(cache: com.robin.claudeusage.data.UsageCache, onChanged: () -> Unit) {
    var marks by remember { mutableStateOf(cache.tagMarks()) }
    val note = "Draws the tag's mark on account tabs, the account header and the Summary rows. Off, the account " +
        "keeps its tag \u2014 Settings and the Summary filter always show both."
    Column(Modifier.fillMaxWidth().semantics { isTraversalGroup = true }) {
        Text(
            "Tag marks",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            note,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            // CCRM-118 §11: drawn under the title, read after the two rows.
            modifier = Modifier.semantics { traversalIndex = 1f },
        )
        for (tag in com.robin.claudeusage.data.AccountTag.entries) {
            val on = marks[tag] != false
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(value = on, role = Role.Switch) { v ->
                        marks = marks + (tag to v)
                        cache.setTagMark(tag, v)
                        onChanged()
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                com.robin.claudeusage.ui.TagGlyph(tag, 20.dp, MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(tag.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                // The row is the control; the switch only draws.
                Switch(checked = on, onCheckedChange = null)
            }
        }
    }
}
