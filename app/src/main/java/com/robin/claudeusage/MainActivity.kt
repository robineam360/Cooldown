package com.robin.claudeusage

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.material3.LocalTextStyle
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.sp
import com.robin.claudeusage.channel.Channel
import com.robin.claudeusage.data.SyntheticSeries
import com.robin.claudeusage.share.ShareCard
import com.robin.claudeusage.share.SummarySnapshot
import com.robin.claudeusage.widgets.WidgetHost
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabPosition
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import android.text.format.DateFormat
import com.robin.claudeusage.alerts.Alerts
import com.robin.claudeusage.data.CredentialStoreOpener
import com.robin.claudeusage.data.ErrorKind
import com.robin.claudeusage.data.Profile
import com.robin.claudeusage.data.ProfileRegistry
import com.robin.claudeusage.data.Provider
import com.robin.claudeusage.data.QuickLinks
import com.robin.claudeusage.data.SampleMode
import com.robin.claudeusage.ui.SampleBannerSlot
import com.robin.claudeusage.ui.SampleEntry
import com.robin.claudeusage.data.UsageCache
import com.robin.claudeusage.data.UsageRepository
import com.robin.claudeusage.ui.ChartColumnMaxWidth
import com.robin.claudeusage.ui.LocalWindowHeight
import androidx.compose.foundation.layout.widthIn
import com.robin.claudeusage.ui.ContentColumn
import com.robin.claudeusage.ui.ContentMaxWidth
import com.robin.claudeusage.ui.Fmt
import com.robin.claudeusage.ui.LocalUsageEndMark
import com.robin.claudeusage.ui.LocalWidthClass
import com.robin.claudeusage.ui.Palette
import com.robin.claudeusage.ui.ProviderMark
import com.robin.claudeusage.ui.ProfileTabStrip
import com.robin.claudeusage.ui.ProviderTabLabel
import com.robin.claudeusage.ui.ProvideWidthClass
import com.robin.claudeusage.ui.Rooms
import com.robin.claudeusage.ui.WideMaxWidth
import com.robin.claudeusage.ui.Motion
import com.robin.claudeusage.ui.LocalAppDark
import com.robin.claudeusage.ui.resolve24h
import com.robin.claudeusage.ui.resolveDark
import com.robin.claudeusage.ui.twoPane
import com.robin.claudeusage.work.Polling
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.robin.claudeusage.data.CardId
import com.robin.claudeusage.data.AccountRead
import com.robin.claudeusage.data.Headline
import com.robin.claudeusage.data.SummaryRank
import com.robin.claudeusage.notify.PinnedTaps
import com.robin.claudeusage.data.WeeklyFirstNotice
import com.robin.claudeusage.ui.PaceText
import com.robin.claudeusage.ui.ChartOrientation
import com.robin.claudeusage.ui.ChartSize
import com.robin.claudeusage.ui.Density

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Retires the notification channels CCRM-61 (Settings Diet) left without a
        // poster, so an upgraded install stops offering to configure alerts that no
        // longer exist. One-shot, guarded inside.
        Alerts.retireOldChannels(this, UsageCache(this))
        // CCRM-24 (Share Card): the last share's snapshot never outlives the process.
        ShareCard.Files.clear(this)
        // CCRM-124 (Tap to All): a multi-account notification tap opens the All tab with All selected for that visit;
        // the empty group's "Choose group" opens Settings › Alerts (CCRM-122 (Third Account)); CCRM-123 (Widget Group
        // Filter): an emptied group's Strip opens Settings › Accounts. CCBG-113 (Tap Stack): read through NavRequest,
        // the same mapping onNewIntent uses for a tap while the app is open.
        // CCBG-121 (Recreation Reset): a recreation keeps the request counter, so the app body's key is unchanged and its
        // saved screen, tab and visit come back; the restored state wins over the intent's target.
        val seq = NavRequest.restoredSeq(savedInstanceState)
        val request = NavRequest.of(seq, intent)
        // CCRM-33 (App Shortcuts): the "Refresh now" shortcut opens the app with
        // this extra — a manual poll of every signed-in account, the same path
        // the pinned notification's Refresh action takes. Only on a fresh launch (CCBG-113 (Tap Stack)): a
        // recreation (dark mode, font scale, locale) replays the same intent and must not poll again.
        if (savedInstanceState == null && request?.refresh == true) {
            Polling.refreshOnce(this, manual = true)
        }
        // Republish so shortcut labels track renamed profiles even when the
        // rename happened on another device restore or a cleared cache.
        Shortcuts.publish(this)
        // CCRM-113 (Sample Port): a real surface (the notification, a widget, a shortcut, a reset ping) never opens
        // made-up numbers — a launch that names an account, or asks for a refresh, leaves the sample first.
        // Only on a fresh launch: a recreation (dark mode, font scale, locale) keeps the sample, and keeps its intent.
        if (savedInstanceState == null && request != null) SampleMode.exit()
        nav.value = Nav(seq, request, startProfile(request))
        // Measured at the root so every screen sees the same window width, and so
        // it re-measures on a fold/unfold without the activity being torn down.
        setContent { ProvideWidthClass { App(nav.value) } }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(NavRequest.STATE_SEQ, nav.value.seq)
    }

    /**
     * CCBG-113 (Tap Stack): with singleTop and the taps' CLEAR_TOP | SINGLE_TOP, a tap while the app is open lands
     * here instead of stacking a second MainActivity. A tap that names a target re-opens the app body on it, exactly
     * as a cold launch shows it (any open Settings or History gives way); one that names none (the Strip widget)
     * leaves the app as it was.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val seq = nav.value.seq + 1
        val request = NavRequest.of(seq, intent) ?: return
        if (request.refresh) Polling.refreshOnce(this, manual = true)
        SampleMode.exit()
        nav.value = Nav(seq, request, startProfile(request))
    }

    /** The account a request opens on: the named one, else the last account looked at (CCRM-98 (Summary Tab)). */
    private fun startProfile(request: NavRequest?): Profile =
        ProfileRegistry(this).resolve(request?.profileKey ?: LastAccount.get(this))

    private val nav = mutableStateOf(Nav(0L, null, null))
}

/** CCBG-113 (Tap Stack): the current launch request; a new [seq] re-keys the app body so the request applies afresh. */
private data class Nav(val seq: Long, val request: NavRequest?, val startProfile: Profile?)

private enum class Screen { MAIN, SETTINGS, HISTORY }

/**
 * CCRM-98 (Summary Tab): with Open on the summary off (or one account), launch opens the
 * last account looked at (spec/mobile surfaces app.md, the iOS `lastAccount` call). Kept
 * in its own small preferences file so a v1.9 downgrade never reads it.
 */
internal object LastAccount {
    private const val FILE = "main_ui"
    private const val KEY = "lastAccount"
    fun get(context: android.content.Context): String? =
        context.getSharedPreferences(FILE, android.content.Context.MODE_PRIVATE).getString(KEY, null)
    fun set(context: android.content.Context, key: String) {
        context.getSharedPreferences(FILE, android.content.Context.MODE_PRIVATE).edit().putString(KEY, key).apply()
    }
}

/**
 * CCRM-113 (Sample Port): the root picks the repository the whole tree reads — the real one, or the sample's in-memory
 * twin — and re-keys the tree when the mode flips, so every dialog, sheet and menu closes and its pending edit is dropped
 * (isolation rule C1-3). Anything the tree opens binds to the repository it was composed with, never to the flag.
 */
@Composable
private fun App(nav: Nav) {
    val startProfile = nav.startProfile ?: return
    val explicitProfile = nav.request?.explicitProfile == true
    val summaryAll = nav.request?.summaryAll == true
    val openAlwaysOn = nav.request?.openAlwaysOn == true
    val openAccounts = nav.request?.openAccounts == true
    val context = LocalContext.current
    // CCBG-46 (Keystore Wedge): the one repository allowed to reset an unreadable
    // credential store — opening the app is the only path that may sign accounts out.
    val realRepo = remember { UsageRepository(context, credentialResetAllowed = true) }
    // Asked once per launch, outside the re-keyed tree: entering or leaving the sample never prompts again
    // (a permission prompt over made-up data is what the sample's design avoids).
    val notifPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val sampleOn by SampleMode.active.collectAsState()
    val sampleRepo = if (sampleOn) SampleMode.repo() else null
    // Where Exit returns to: the tab the user was on before entering (null: the launch's own choice).
    // CCBG-113 (Tap Stack): a new tap request starts from its own target, not from where a sample exit would return.
    var resumeKey by remember(nav.seq) { mutableStateOf<String?>(null) }
    val repo = sampleRepo ?: realRepo
    val start = when {
        sampleRepo != null -> sampleRepo.registry().first()
        resumeKey != null && resumeKey != ALL_KEY -> realRepo.registry().resolve(resumeKey)
        else -> startProfile
    }
    // CCBG-113 (Tap Stack): a tap while the app is open bumps nav.seq, so the body re-opens on the request with fresh
    // state — tab, screen, Settings tab and the All visit — exactly as a cold launch would show it.
    key(sampleRepo != null, nav.seq) {
        AppBody(
            repo = repo, realRepo = realRepo, startProfile = start, explicitProfile = explicitProfile,
            summaryAll = summaryAll, openAlwaysOn = openAlwaysOn, openAccounts = openAccounts,
            sample = sampleRepo != null, resumeKey = resumeKey,
            onEnterSample = { from -> SampleMode.enter(context, from) },
            onExitSample = { resumeKey = SampleMode.exit() },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBody(
    repo: UsageRepository,
    realRepo: UsageRepository,
    startProfile: Profile,
    explicitProfile: Boolean,
    sample: Boolean,
    resumeKey: String?,
    onEnterSample: (String?) -> Unit,
    onExitSample: () -> Unit,
    summaryAll: Boolean = false,
    openAlwaysOn: Boolean = false,
    openAccounts: Boolean = false,
) {
    val context = LocalContext.current
    val cache = remember { repo.cacheSettings() }
    var screen by rememberSaveable { mutableStateOf(if (openAlwaysOn || openAccounts) Screen.SETTINGS else Screen.MAIN) }
    // CCRM-122 (Third Account): Settings opens on Alerts when the notification's "Choose group" asked for it.
    val settingsTab = if (openAlwaysOn) 1 else 0
    // CCRM-124 (Tap to All): All is in force on the All tab for this visit — until the user leaves the All tab or the
    // app, or taps a segment. The remembered Summary filter is never rewritten by it.
    var allVisit by rememberSaveable { mutableStateOf(summaryAll) }
    val lifecycle = (context as? androidx.activity.ComponentActivity)?.lifecycle
    androidx.compose.runtime.DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) allVisit = false
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }
    // Deliberately not persisted: the debug easter egg re-locks on every launch.
    var debugUnlocked by remember { mutableStateOf(false) }
    var themeName by remember { mutableStateOf(cache.themeColorName()) }
    // CCRM-56 (Provider Identity): the account whose tab is showing on Main or
    // History — MaterialTheme.primary follows it there, so a ChatGPT tab tints
    // the whole shell green even when the global theme is "Per provider".
    var selectedProfile by remember { mutableStateOf(startProfile) }
    // CCRM-98 (Summary Tab): the All tab is showing — no single account to theme from,
    // share or lay out, so Main takes Settings' neutral shell while it is up.
    var onSummary by remember { mutableStateOf(false) }
    val startOnSummary = remember {
        when {
            // The sample has three accounts and opens on the All tab; Exit returns to the tab the user was on.
            sample -> true
            resumeKey != null -> resumeKey == ALL_KEY
            // CCRM-124: the notification's All target; with no Summary (under two accounts) the first account opens.
            summaryAll -> SummaryRank.tabShown(repo.configuredProfiles().size)
            else -> !explicitProfile && SummaryRank.opensOnSummary(repo.configuredProfiles().size, cache.openOnSummary())
        }
    }
    // Entry points hand over the tab they were opened from, so Exit can return to it.
    val enterSample = { onEnterSample(if (onSummary) ALL_KEY else if (repo.configuredProfiles().isEmpty()) null else selectedProfile.key) }
    // CCRM-29 (Display Mode): the two three-way modes, hoisted so the Settings
    // chips recompose the whole app; the booleans every render site reads are
    // derived below.
    var themeMode by remember { mutableStateOf(cache.themeMode()) }
    var timeFormat by remember { mutableStateOf(cache.timeFormat()) }
    val use24h = resolve24h(timeFormat, DateFormat.is24HourFormat(context))
    // CCRM-22 (Used or Left): hoisted like use24h so flipping the chips in
    // Settings recomposes every readout behind them.
    // CCRM-100 (Vs Pace Display): the token's third value, Vs pace.
    var usageMode by remember { mutableStateOf(cache.usageMode()) }
    // CCRM-103 (Hybrid Notification): Appearance › Usage end mark, read by every bar and ring.
    var usageEndMark by remember { mutableStateOf(cache.usageEndMark()) }
    // CCRM-23 (Reset Display): same hoisting for which reset form leads.
    var resetClock by remember { mutableStateOf(cache.resetClock()) }
    // Hoisted like use24h so flipping the toggle in Settings recomposes the bars
    // behind it — CCRM-43 (Bar Pace Marks)'s one toggle since CCRM-61 (Settings
    // Diet), shared with the pinned notification's own red.
    var showOverPace by remember { mutableStateOf(cache.showOverPace()) }
    // CCRM-72 (Main Screen Redesign) / CCRM-75 (Chart Height) / CCRM-77 (Transposed
    // Chart): the three global Appearance chips, hoisted exactly like showOverPace so
    // flipping one in Settings redraws every card behind it.
    var density by remember { mutableStateOf(cache.density()) }
    var chartSize by remember { mutableStateOf(cache.chartSize()) }
    var chartOrientation by remember { mutableStateOf(cache.chartOrientation()) }
    // CCRM-25 (Card Layout): bumped by the layout sheet so the main screen re-reads the
    // account's card order the moment it changes, without waiting for a poll.
    var layoutTick by remember { mutableIntStateOf(0) }
    var layoutMenuOpen by remember { mutableStateOf(false) }
    var showLayoutSheet by remember { mutableStateOf(false) }
    // CCRM-24 (Share Card): the rendered card while its preview is up; nothing is on disk
    // until Share is tapped.
    var shareCard by remember { mutableStateOf<Bitmap?>(null) }
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    // R8 (CCRM-15 (Above-Pace Verification)): a mode change redraws Main at once rather
    // than on the next 5-second tick.
    val syntheticMode by SyntheticSeries.mode.collectAsState()
    LaunchedEffect(syntheticMode) { tick++ }

    // Ticks every few seconds so "updated Xm ago" and background results stay fresh.
    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000)
            tick++
        }
    }

    // The Add-sheet rule: an account whose sign-in never finished (and has none pending) is swept at launch.
    LaunchedEffect(Unit) {
        if (!sample) withContext(Dispatchers.IO) { realRepo.settleProvisional() }
    }

    LaunchedEffect(Unit) {
        // The sample never starts a fetch, and polling is real work that carries on without it.
        if (!sample && repo.configuredProfiles().isNotEmpty()) {
            Polling.schedulePeriodic(context, cache.pollIntervalMinutes())
            val stalest = repo.configuredProfiles()
                .minOfOrNull { repo.snapshot(it).fetchedAt } ?: 0L
            if (System.currentTimeMillis() - stalest > 180_000) {
                Polling.refreshOnce(context, manual = false)
            }
        }
    }

    fun goBack() {
        screen = Screen.MAIN
    }

    // System back walks the screen stack instead of exiting the app.
    BackHandler(enabled = screen != Screen.MAIN) { goBack() }

    // CCRM-25 (Card Layout), wireframe §9: the cards the selected account actually
    // reports — the ⋮'s own gate, and the set the layout sheet arranges (and holds its
    // never-blank invariant) over. Read here rather than in the two places that need it
    // so they can't disagree about what the account has.
    val presentCards = remember(selectedProfile, tick) {
        dataCards(repo.snapshot(selectedProfile).data, cache.creditsVisible(selectedProfile))
    }

    // CCRM-24 (Share Card): a card needs a reading to show. Every account with two cards
    // has one, so the ⋮ shows exactly when this is true and Share is never disabled.
    val canShare = remember(selectedProfile, tick) { repo.snapshot(selectedProfile).data != null } && !onSummary
    // CCRM-112 (Summary Snapshot): the All tab's ⋮ returns with "Share snapshot", hidden when no account the filter
    // shows has a reading. Read at the tick, like the rest of the Summary.
    val canShareSummary = onSummary && remember(tick, cache.summaryFilterStored(), allVisit) {
        val configured = repo.configuredProfiles()
        val filter = if (allVisit) com.robin.claudeusage.data.SummaryFilter.ALL else cache.summaryFilter(configured)
        configured.any { filter.matches(cache.tag(it)) && repo.snapshot(it).data != null }
    }

    val dark = resolveDark(themeMode, isSystemInDarkTheme())
    // A forced theme diverges from the system theme that the manifest's
    // windowLightStatusBar attribute follows (CCBG-13), so the icons are set
    // programmatically from the resolved mode.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? android.app.Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view)
                    .isAppearanceLightStatusBars = !dark
            }
        }
    }
    // CCRM-56 (Provider Identity), decision 1: Main and History follow the
    // selected tab's own resolved accent; Settings (and the guide) show the
    // global choice, with "Per provider" resolving to the plain default there —
    // there is no single account to resolve it against on that screen.
    val effectiveAccent = when (screen) {
        Screen.MAIN, Screen.HISTORY ->
            if (screen == Screen.MAIN && onSummary) themeName.takeIf { it != Palette.PER_PROVIDER } ?: Palette.DEFAULT
            else Palette.accentName(cache, selectedProfile)
        else -> themeName.takeIf { it != Palette.PER_PROVIDER } ?: Palette.DEFAULT
    }
    val baseScheme = when {
        effectiveAccent == Palette.DYNAMIC && dark -> dynamicDarkColorScheme(context)
        effectiveAccent == Palette.DYNAMIC -> dynamicLightColorScheme(context)
        dark -> darkColorScheme(
            primary = Palette.color(effectiveAccent, true),
            onPrimary = Color(0xFF1F1F1F),
        )
        else -> lightColorScheme(
            primary = Palette.color(effectiveAccent, false),
            onPrimary = Color.White,
        )
    }
    // CCRM-60 (Dual Identity), decision 4: "two rooms" — Main and History, the same
    // two screens that already follow the selected tab's accent (CCRM-56 (Provider
    // Identity) decision 1), also take that account's surface tint and card tint.
    // Settings and the Guide keep Material's defaults, so this is scoped to those
    // two screens only. Applied as a `copy()` on top of whichever branch above ran
    // — the DYNAMIC branch's own scheme is otherwise untouched — so every branch
    // gets the room's tokens the same way instead of threading them through three
    // different constructor calls.
    val scheme = if ((screen == Screen.MAIN && !onSummary) || screen == Screen.HISTORY) {
        val room = Rooms.forProvider(selectedProfile.provider)
        val roomSurface = Color(if (dark) room.surfaceDark else room.surfaceLight)
        val roomCard = Color(if (dark) room.cardDark else room.cardLight)
        baseScheme.copy(
            surface = roomSurface,
            background = roomSurface,
            surfaceContainer = roomCard,
            surfaceContainerLow = roomCard,
            surfaceContainerHigh = roomCard,
            surfaceContainerHighest = roomCard,
            surfaceVariant = roomCard,
        )
    } else {
        baseScheme
    }

    CompositionLocalProvider(LocalAppDark provides dark, LocalUsageEndMark provides usageEndMark) {
    MaterialTheme(colorScheme = scheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    Column {
                    // R8 (CCRM-15 (Above-Pace Verification)): Main's marker, and its off
                    // switch — the 7-tap unlock relocks on recreation, so the Debug chips
                    // alone could strand the mode on. Wireframe rev D §9c.
                    val syntheticBanner = screen == Screen.MAIN && syntheticMode != SyntheticSeries.Mode.OFF
                    if (syntheticBanner) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF9A6B1E))
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .clickable {
                                    SyntheticSeries.set(SyntheticSeries.Mode.OFF)
                                    com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                                }
                                .height(34.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "SYNTHETIC DATA · tap to turn off",
                                color = Color(0xFF1A1400),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.35.sp,
                            )
                        }
                    }
                    TopAppBar(
                        windowInsets = if (syntheticBanner) WindowInsets(0) else TopAppBarDefaults.windowInsets,
                        title = {
                            // CCRM-60 (Dual Identity), decision 3: the main screen only —
                            // Settings, History and the Guide keep a plain text title.
                            if (screen == Screen.MAIN) {
                                AppTitle(dark)
                            } else {
                                Text(
                                    when (screen) {
                                        Screen.SETTINGS -> "Settings"
                                        Screen.HISTORY -> "Usage history"
                                        Screen.MAIN -> "Cooldown"
                                    }
                                )
                            }
                        },
                        navigationIcon = {
                            if (screen != Screen.MAIN) {
                                IconButton(onClick = { goBack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        actions = {
                            if (screen == Screen.MAIN) {
                                IconButton(onClick = { screen = Screen.HISTORY }) {
                                    Icon(Icons.Filled.DateRange, contentDescription = "Usage history")
                                }
                                IconButton(onClick = { screen = Screen.SETTINGS }) {
                                    Icon(Icons.Filled.Settings, contentDescription = "Settings")
                                }
                                // CCRM-25 (Card Layout), wireframe §9: the layout entry
                                // shows only once the selected account has two or more
                                // cards to arrange — with one, the never-blank invariant
                                // leaves nothing to hide or fold. CCRM-24 (Share Card)
                                // puts "Share snapshot" under it, so the ⋮ itself now
                                // shows whenever the account has a reading (Fable, Step 6).
                                if (canShare || canShareSummary) {
                                    Box {
                                        IconButton(onClick = { layoutMenuOpen = true }) {
                                            Icon(
                                                Icons.Filled.MoreVert,
                                                contentDescription = "More options",
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = layoutMenuOpen,
                                            onDismissRequest = { layoutMenuOpen = false },
                                        ) {
                                            if (!onSummary && presentCards.size >= 2) {
                                                DropdownMenuItem(
                                                    text = { Text("Main screen layout") },
                                                    onClick = {
                                                        layoutMenuOpen = false
                                                        showLayoutSheet = true
                                                    },
                                                )
                                            }
                                            DropdownMenuItem(
                                                text = { Text("Share snapshot") },
                                                onClick = {
                                                    layoutMenuOpen = false
                                                    val profile = selectedProfile
                                                    val summary = onSummary
                                                    val visit = allVisit
                                                    scope.launch {
                                                        shareCard = withContext(Dispatchers.Default) {
                                                            if (summary) renderSummaryCard(
                                                                context, repo, cache, dark, usageMode, use24h, showOverPace,
                                                                allVisit = visit,
                                                            ) else renderShareCard(
                                                                context, repo, cache, profile, dark,
                                                                usageMode == PaceText.Mode.LEFT, showOverPace,
                                                            )
                                                        }
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        },
                    )
                    }
                },
            ) { innerPadding ->
                // History lays its own content out in columns when there's room, so
                // it gets the wider cap — but only when it'll actually use it, or the
                // cap would just stretch one column. The guide is prose and stays at
                // one readable measure at any size. Settings computes its own per-tab
                // width below — a HorizontalPager can't live inside this column at
                // all, let alone a capped one (see the Screen.SETTINGS branch).
                val contentWidth = when (screen) {
                    Screen.HISTORY -> if (LocalWidthClass.current.twoPane) WideMaxWidth else ContentMaxWidth
                    else -> ContentMaxWidth
                }
                when (screen) {
                    Screen.MAIN ->
                        ProfileTabs(
                            repo, use24h, usageMode, resetClock, showOverPace,
                            density, chartSize, chartOrientation, layoutTick, tick,
                            startProfile, { screen = Screen.SETTINGS },
                            Modifier.padding(innerPadding),
                            realRepo = realRepo,
                            sample = sample,
                            onEnterSample = enterSample,
                            onExitSample = onExitSample,
                            onProfileChange = {
                                selectedProfile = it
                                // The sample's made-up accounts are never remembered as "the last account looked at".
                                if (!sample) LastAccount.set(context, it.key)
                            },
                            startOnSummary = startOnSummary,
                            onSummaryChange = {
                                onSummary = it
                                // Leaving the All tab ends the notification's one-time All view.
                                if (!it) allVisit = false
                            },
                            allVisit = allVisit,
                            onVisitChoice = { allVisit = false },
                            onLayoutChanged = { layoutTick++ },
                        )
                    // CCRM-61 (Settings Diet): its own branch, not the shared
                    // ContentColumn below — a HorizontalPager needs a bounded height,
                    // which a `verticalScroll` column can't give it. SettingsScreen
                    // fills the size it's handed and lays out its own tab bar and
                    // per-page columns instead.
                    Screen.SETTINGS ->
                        SettingsScreen(
                            repo = repo,
                            use24h = use24h,
                            themeMode = themeMode,
                            onThemeMode = { themeMode = it },
                            timeFormat = timeFormat,
                            onTimeFormat = { timeFormat = it },
                            usageMode = usageMode,
                            onUsageMode = { usageMode = it },
                            usageEndMark = usageEndMark,
                            onUsageEndMark = { usageEndMark = it },
                            resetClock = resetClock,
                            onResetClock = { resetClock = it },
                            showOverPace = showOverPace,
                            onShowOverPace = { showOverPace = it },
                            density = density,
                            onDensity = { density = it },
                            chartSize = chartSize,
                            onChartSize = { chartSize = it },
                            chartOrientation = chartOrientation,
                            onChartOrientation = { chartOrientation = it },
                            themeName = themeName,
                            onTheme = { themeName = it },
                            debugUnlocked = debugUnlocked,
                            onDebugUnlock = { debugUnlocked = true },
                            sample = sample,
                            onEnterSample = enterSample,
                            onExitSample = onExitSample,
                            initialTab = settingsTab,
                            modifier = Modifier.padding(innerPadding),
                        )
                    else -> ContentColumn(
                        modifier = Modifier.padding(innerPadding),
                        maxWidth = contentWidth,
                    ) {
                        Spacer(Modifier.height(8.dp))
                        if (sample) com.robin.claudeusage.ui.SampleBanner(onExitSample, Modifier.padding(top = 6.dp))
                        HistoryScreen(repo, tick, onProfileChange = { selectedProfile = it })
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
            // CCRM-25 (Card Layout) + CCRM-35 (Layout Reset): the sheet the top bar's ⋮
            // opens, for the account whose tab is showing.
            if (showLayoutSheet) {
                LayoutSheet(
                    profile = selectedProfile,
                    cache = cache,
                    present = presentCards,
                    onChanged = { layoutTick++ },
                    onDismiss = { showLayoutSheet = false },
                )
            }
            // CCRM-24 (Share Card), wireframe rev D §9e: render, then preview — nothing
            // leaves without being seen.
            shareCard?.let { bmp ->
                SharePreview(
                    bmp,
                    onShare = {
                        shareCard = null
                        val uri = ShareCard.Files.write(context, bmp)
                        context.startActivity(ShareCard.Files.chooser(uri))
                    },
                    onDismiss = { shareCard = null },
                )
            }
        }
    }
    }
}

/** CCRM-98 (Summary Tab): the All tab's key in the selection, never a profile key. */
private const val ALL_KEY = "__all__"

@Composable
private fun ProfileTabs(
    repo: UsageRepository,
    use24h: Boolean,
    mode: PaceText.Mode,
    resetClock: Boolean,
    showOverPace: Boolean,
    density: Density,
    chartSize: ChartSize,
    chartOrientation: ChartOrientation,
    layoutTick: Int,
    tick: Int,
    startProfile: Profile,
    onOpenSettings: () -> Unit,
    modifier: Modifier,
    onProfileChange: (Profile) -> Unit,
    startOnSummary: Boolean = false,
    onSummaryChange: (Boolean) -> Unit = {},
    onLayoutChanged: () -> Unit = {},
    /** CCRM-113 (Sample Port): the real repository, for the store and crash cards that stay real in the sample. */
    realRepo: UsageRepository = repo,
    sample: Boolean = false,
    onEnterSample: () -> Unit = {},
    onExitSample: () -> Unit = {},
    /** CCRM-124 (Tap to All): the Summary shows All for this visit. */
    allVisit: Boolean = false,
    onVisitChoice: () -> Unit = {},
) {
    // CCRM-6 (Multi-Account): only accounts with a token get a tab. Someone with one
    // account sees no strip at all and gains its ~48 dp; a new account appears the moment
    // its token lands. Signing in stays in Settings, so a tab is never the route to it.
    // At zero we fall back to the registry's first account, which shows its own empty state.
    val profiles = repo.configuredProfiles().ifEmpty { listOf(repo.registry().first()) }
    // CCRM-98 (Summary Tab): with two or more accounts an "All" tab comes first. A null
    // page is the All tab; every other page is its account.
    val summary = SummaryRank.tabShown(repo.configuredProfiles().size)
    val pages: List<Profile?> = (if (summary) listOf<Profile?>(null) else emptyList()) + profiles
    // CCRM-71 (Account Order): the selected tab is keyed on the account's stable
    // `profile.key`, never on its position — a HorizontalPager only understands page
    // *indices*, so the index the key currently resolves to is recomputed on every
    // render and the pager is nudged onto it, rather than trusting whatever index it
    // was last sitting on. Without this, reordering accounts in the sheet would leave
    // the pager on the same raw index and silently swap which account is on screen.
    var selectedKey by rememberSaveable { mutableStateOf(if (startOnSummary) ALL_KEY else startProfile.key) }
    // Falls back to the first page when the selected key has been removed (or the All tab
    // went away with the second account) or hasn't been assigned yet.
    val selectedIndex = pages.indexOfFirst { (it?.key ?: ALL_KEY) == selectedKey }.let { if (it >= 0) it else 0 }
    // One profile at a time at every width, tabs and swipe included. A wide window used
    // to split into two side-by-side profile panes, on the theory that both accounts at
    // once was the point — but each pane then drew a chart no wider than the one on the
    // cover screen, so unfolding cost a gesture and bought nothing. The question you
    // open this app with is how much is left on the account you're about to spend, and
    // both-at-once already has a better home in the always-on notification, CCRM-62
    // (Duet Notification) — and, since v2.0, the All tab.
    val pagerState = rememberPagerState(
        initialPage = selectedIndex,
        pageCount = { pages.size },
    )
    // Keeps the pager's raw page index honest whenever the *key's* resolved index moves
    // out from under it — a reorder, an account signing out, or the list shrinking —
    // without waiting for a swipe.
    LaunchedEffect(selectedIndex) {
        if (pagerState.currentPage != selectedIndex) {
            pagerState.scrollToPage(selectedIndex)
        }
    }
    // CCRM-56 (Provider Identity): reports the visible tab's account up so the app
    // shell can theme from it — a swipe counts the same as a tab tap. The All tab
    // reports itself instead (CCRM-98 (Summary Tab)).
    LaunchedEffect(pagerState.currentPage, pages) {
        val page = pagerState.currentPage.coerceIn(0, pages.lastIndex)
        val profile = pages.getOrNull(page)
        if (profile == null && pages.isNotEmpty()) {
            selectedKey = ALL_KEY
            onSummaryChange(true)
        } else if (profile != null) {
            selectedKey = profile.key
            onSummaryChange(false)
            onProfileChange(profile)
        }
    }
    val scope = rememberCoroutineScope()
    // Read inside the click, never captured at composition: the user can flip the
    // system animation setting while the app is open, and the very next tab press
    // must honour the new answer.
    val motionContext = LocalContext.current
    fun goTo(index: Int) {
        scope.launch {
            // The zero-duration limit of the same page turn — identical
            // landing, no travel — per CCRM-32 (Reduce Motion).
            if (Motion.reduced(Motion.scale(motionContext))) {
                pagerState.scrollToPage(index)
            } else {
                pagerState.animateScrollToPage(index)
            }
        }
    }

    // CCRM-85 (Crash Capture), wireframe rev B §1: one app-wide card above the tabs and
    // outside the pager, so it never repeats per page. At compact height (a phone in
    // landscape) pinning it would eat a short screen, so it moves into the open page's
    // scrolling column instead.
    val compactHeight = LocalWindowHeight.current < 480.dp
    // CCBG-50 (Degraded Store Notice): read here so the account list above re-reads the
    // store when it degrades, recovers or takes a write.
    val store by CredentialStoreOpener.state.collectAsState()

    // CCRM-96 (Weekly First): the one-time "Weekly now leads" notice, in the same slot.
    val context = LocalContext.current
    val cache = remember { repo.cacheSettings() }
    var noticePending by remember { mutableStateOf(cache.weeklyFirstNotice() == WeeklyFirstNotice.PENDING) }
    val notice: @Composable (Modifier) -> Unit = { slot ->
        if (noticePending) {
            WeeklyFirstNoticeCard(
                onKeepWeekly = {
                    cache.markWeeklyFirstNoticeShown()
                    noticePending = false
                },
                onKeep5hFirst = {
                    for (p in repo.profiles()) cache.setHeadline(p, Headline.FIVE_HOUR)
                    cache.markWeeklyFirstNoticeShown()
                    noticePending = false
                    com.robin.claudeusage.notify.Surfaces.refresh(context, cache)
                    onLayoutChanged()
                },
                modifier = slot,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (!compactHeight) {
            // CCBG-50 wireframe rev B §1: the live notice first, then the restart card,
            // then a waiting crash card, all in the crash card's slot.
            val slot = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
                .widthIn(max = ChartColumnMaxWidth - 40.dp)
                .fillMaxWidth()
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                // The banner leads the slot on every tab, All included: there is always a way out (§9 b).
                if (sample) SampleBannerSlot(onExitSample)
                DegradedStoreNotice(use24h, slot)
                StoreChangeCard(realRepo, use24h, onOpenSettings, slot)
                CrashCard(use24h, slot)
                notice(slot)
            }
        }
        // One tab is no choice, so the strip disappears entirely rather than showing a lone
        // tab with nothing to switch to.
        if (pages.size > 1) {
            // Clamped at the call site as well as in the effect above: the effect runs
            // after this composition, so for one frame after an account disappears the
            // pager's page can still be past the end — and TabRow's indicator indexes
            // straight into its tab positions with whatever it is handed.
            val selected = pagerState.currentPage.coerceIn(0, pages.lastIndex)
            // The strip's own text/indicator colour stays neutral, never the swiped-to
            // profile's accent — see CCRM-56 (Provider Identity) above.
            val tabContentColor = MaterialTheme.colorScheme.onSurface
            val tabs: @Composable () -> Unit = {
                pages.forEachIndexed { index, profile ->
                    Tab(
                        selected = selected == index,
                        onClick = { goTo(index) },
                        text = {
                            if (profile == null) AllTabLabel() else ProviderTabLabel(repo.cacheSettings(), profile)
                        },
                        selectedContentColor = tabContentColor,
                        unselectedContentColor = tabContentColor.copy(alpha = 0.6f),
                    )
                }
            }
            // Fixed while every label (All included) fits its share on one line, scrolling once one
            // would not — CCBG-81 (History Tab Wrap), the same strip as History's. The
            // indicator follows the accent by decision, CCRM-60 (Dual Identity).
            val tabIndicator: @Composable (List<TabPosition>) -> Unit = { tabPositions ->
                TabRowDefaults.run {
                    SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selected]),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            val cache = repo.cacheSettings()
            ProfileTabStrip(
                selected = selected,
                contentColor = tabContentColor,
                indicator = tabIndicator,
                labels = pages.map { profile ->
                    @Composable { if (profile == null) AllTabLabel() else ProviderTabLabel(cache, profile) }
                },
            ) { tabs() }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Top,
        ) { page ->
            ContentColumn(maxWidth = ChartColumnMaxWidth) {
                Spacer(Modifier.height(16.dp))
                if (compactHeight) {
                    val slot = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    // At compact height the banner moves into the scrolling column, as the other notices do.
                    if (sample) SampleBannerSlot(onExitSample)
                    DegradedStoreNotice(use24h, slot)
                    StoreChangeCard(realRepo, use24h, onOpenSettings, slot)
                    CrashCard(use24h, slot)
                    notice(slot)
                }
                val profile = pages.getOrNull(page)
                if (profile == null) {
                    SummaryScreen(
                        repo, profiles, mode, use24h, showOverPace, tick,
                        onOpen = { p -> pages.indexOf(p).takeIf { it >= 0 }?.let { goTo(it) } },
                        allVisit = allVisit,
                        onVisitChoice = onVisitChoice,
                    )
                } else {
                    // A new store state is a new answer to "has this account a token".
                    key(store.version) {
                        ProfileScreen(
                            repo, profile, use24h, mode, resetClock, showOverPace,
                            density, chartSize, chartOrientation, layoutTick, tick, onOpenSettings,
                            onEnterSample = onEnterSample,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** The All tab's label: three bars of different lengths, then "All" (rev B's mark). */
@Composable
private fun AllTabLabel() {
    val ink = MaterialTheme.colorScheme.onSurface
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
            val u = size.width / 24f
            for ((y, w) in listOf(5f to 18f, 10.5f to 12f, 16f to 15f)) {
                drawRoundRect(
                    ink,
                    topLeft = androidx.compose.ui.geometry.Offset(3 * u, y * u),
                    size = androidx.compose.ui.geometry.Size(w * u, 3 * u),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f * u),
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Text("All")
    }
}

@Composable
private fun ProfileScreen(
    repo: UsageRepository,
    profile: Profile,
    use24h: Boolean,
    /** CCRM-22 (Used or Left) and CCRM-100 (Vs Pace Display): the Usage display token. */
    mode: PaceText.Mode,
    resetClock: Boolean,
    showOverPace: Boolean,
    /** CCRM-72 (Main Screen Redesign): Comfortable / Compact, hoisted like [mode]. */
    density: Density,
    /** CCRM-75 (Chart Height) and CCRM-77 (Transposed Chart), hoisted the same way. */
    chartSize: ChartSize,
    chartOrientation: ChartOrientation,
    /** Bumped by the layout sheet (CCRM-25 (Card Layout)) so the order re-reads. */
    layoutTick: Int,
    tick: Int,
    onOpenSettings: () -> Unit,
    /** CCRM-113 (Sample Port): the first screen's "Try with sample data". */
    onEnterSample: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val cache = remember { repo.cacheSettings() }
    var refreshing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var snapshot by remember(profile) { mutableStateOf(repo.snapshot(profile)) }
    LaunchedEffect(tick, profile) { snapshot = repo.snapshot(profile) }
    val data = snapshot.data
    // Re-read the history file only when a new fetch lands, not on every tick.
    val history = remember(profile, snapshot.fetchedAt) { repo.history().points(profile) }
    // CCRM-60 (Dual Identity), decision 4: the Claude room's headline percentages
    // set in the system serif; every other room's stay the default sans. Nothing
    // else on the card changes.
    val serifHeadline = Rooms.forProvider(profile.provider).serifHeadline
    val compact = density == Density.COMPACT
    val store by CredentialStoreOpener.state.collectAsState()

    if (!repo.hasCredentials(profile)) {
        // CCBG-50 wireframe rev B §2: while the notice explains, "sign in" is the wrong
        // advice — the sign-in is very likely saved, just locked. Once a change is held,
        // the card returns under the notice.
        if (store.degraded && !store.held) return
        val label = cache.profileLabel(profile)
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("No $label account yet", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                // CCRM-57 (Provider Plumbing): the two sign-ins are different flows
                // with different buttons, so this can't name one of them for both.
                Text(
                    if (profile.provider == Provider.CLAUDE) {
                        "Open Settings and tap \"Sign in on this phone\" for the " +
                            "$label account. It opens Claude's sign-in in your " +
                            "browser — no computer needed."
                    } else {
                        "Open Settings and tap \"Sign in with a code\" for the " +
                            "$label account. It shows a short code to type at " +
                            "auth.openai.com — on this phone or any other device."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        // The first screen (no account at all) offers the sample, 12 dp under the card, which is unchanged.
        if (!repo.isSample && repo.configuredProfiles().isEmpty()) SampleEntry(onEnterSample)
        return
    }

    if (data == null) {
        // CCBG-27 (Free Plan 403): a plan that reports no usage has nothing to refresh
        // for; the notice below the fold says why, so no "try Refresh" here.
        if (snapshot.lastStatusKind != ErrorKind.PLAN.key) {
            Text("No data yet — try Refresh now.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
        }
    } else {
        // Pay-as-you-go credits. Shown once there is either a cap or real spend to
        // report — an account with neither has no credit budget, and "$0.00 of $0.00"
        // tells nobody anything. The *limit* is not the existence test: switching the
        // monthly cap off leaves real spend with no ceiling (CCBG-9).
        val creditsVisible = cache.creditsVisible(profile)
        val credits = data.credits?.takeIf { it.isReportable && creditsVisible }
        // CCRM-56 (Provider Identity), decision 6: a window the account does not
        // have is not shown at all — no placeholder card, no dash — on any
        // surface, Claude included. ChatGPT's Plus/Pro accounts lack a 5-hour
        // window since OpenAI lifted it 2026-07-12; the rule applies uniformly
        // rather than special-casing the provider.
        val present = dataCards(data, creditsVisible)

        // CCRM-25 (Card Layout): order, visibility and the fold, per account. Cards with
        // no data drop out here exactly as they always did — the layout only ever
        // arranges what the account actually reports.
        // CCRM-96 (Weekly First): an untouched layout takes the Headline's order.
        val layout = remember(profile, layoutTick) { cardOrderLayout(cache.layout(profile), cache.headline(profile)) }
        // CCRM-99 (Model Limits Toggle): per account, read with the layout.
        val showModelLimits = remember(profile, layoutTick) { cache.showModelLimits(profile) }
        // CCRM-103 (Hybrid Notification): the tile hides only when both window cards are
        // hidden, sits in the first un-hidden one's place, and the page is never blank.
        val drawn = drawnCards(layout, present)
        val mainCards = drawn.main
        val foldedCards = drawn.folded
        val startOnFive = tileStartsOnFive(layout, hasSession = data.session != null)
        // Session-only, collapsed by default (wireframe §7e): folding a card is the
        // persistent decision, peeking under the disclosure is not.
        var moreOpen by remember(profile) { mutableStateOf(false) }

        // CCRM-72 (Main Screen Redesign): the open/folded state of each Compact card,
        // remembered per card per account. Held as an immutable Set and replaced whole
        // on every toggle — a MutableSet in a MutableState would let a mutation land
        // without a recomposition (lint's MutableCollectionMutableState).
        var expandedCards by remember(profile) {
            mutableStateOf(CardId.entries.filter { cache.expanded(profile, it) }.toSet())
        }
        // CCRM-25 (Card Layout), wireframe §7f: a card behind More always renders
        // collapsed to begin with — the disclosure is a peek, not a second screen — so
        // its open state is session-only and deliberately never reads or writes the
        // persisted per-card flag above.
        var foldedOpen by remember(profile) { mutableStateOf(emptySet<CardId>()) }
        val isOpen: (CardId, Boolean) -> Boolean = { id, folded ->
            if (folded) id in foldedOpen else id in expandedCards
        }
        val toggle: (CardId, Boolean) -> Unit = { id, folded ->
            if (folded) {
                foldedOpen = if (id in foldedOpen) foldedOpen - id else foldedOpen + id
            } else {
                val open = id !in expandedCards
                expandedCards = if (open) expandedCards + id else expandedCards - id
                cache.setExpanded(profile, id, open)
            }
        }

        // CCRM-73 (Model Cap Chart): which series the 7-day chart draws, per account and
        // persisted — collapsing or expanding the card never changes it.
        var storedCap by remember(profile) { mutableStateOf(cache.weeklyChart(profile)) }
        val selectedCap = weeklyChartSelection(storedCap, data.modelCaps.map { it.modelName })

        val cardBody: @Composable (CardId, Boolean) -> Unit = { id, folded ->
            // A card under "More" draws in its Compact form whatever the density —
            // the disclosure is a peek, not a second full screen (wireframe §7f).
            val cardCompact = compact || folded
            when (id) {
                // CCRM-103 (Hybrid Notification): one account tile for both windows. It sits
                // in the 7-day card's slot; `dataCards` keeps it under SESSION only for an
                // account that reports no 7-day window at all, so it never draws twice.
                CardId.SESSION, CardId.WEEKLY -> AccountTile(
                    data = data,
                    history = history,
                    compact = cardCompact,
                    expanded = isOpen(id, folded),
                    onToggle = { toggle(id, folded) },
                    selectedCap = selectedCap,
                    onSelectCap = { name ->
                        storedCap = name
                        cache.setWeeklyChart(profile, name)
                    },
                    use24h = use24h,
                    mode = mode,
                    resetClock = resetClock,
                    showOverPace = showOverPace,
                    chartSize = chartSize,
                    chartOrientation = chartOrientation,
                    showModelLimits = showModelLimits,
                    startOnFive = startOnFive,
                )
                CardId.CREDITS -> credits?.let { CreditsCard(it, mode == PaceText.Mode.LEFT, serifHeadline) }
            }
        }

        mainCards.forEachIndexed { index, id ->
            if (index > 0) Spacer(Modifier.height(12.dp))
            cardBody(id, false)
        }
        if (foldedCards.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            MoreDisclosure(moreOpen, foldedCards.size) { moreOpen = !moreOpen }
            if (moreOpen) {
                foldedCards.forEach { id ->
                    Spacer(Modifier.height(8.dp))
                    cardBody(id, true)
                }
            }
        }

        // CCRM-56 (Provider Identity), decision 6: with no window and no credits,
        // one honest line rather than three empty cards.
        if (present.isEmpty()) {
            Text(
                "This account reports no usage windows right now.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    // CCRM-72 (Main Screen Redesign), wireframe §2: one status line in place of the
    // Refresh button and the "Last success / Last attempt" pair.
    StatusLine(
        fetchedAt = snapshot.fetchedAt,
        lastAttemptAt = snapshot.lastAttemptAt,
        lastOk = snapshot.lastStatus == "OK",
        refreshing = refreshing,
        // Recomputed every tick so "Checked 14m ago" ages without a new fetch.
        now = remember(tick) { System.currentTimeMillis() },
        sample = repo.isSample,
    ) {
        scope.launch {
            refreshing = true
            message = null
            val result = repo.refreshNow(profile, manual = true)
            message = if (result.message == "OK") null else result.message
            refreshing = false
            snapshot = repo.snapshot(profile)
        }
    }
    message?.let {
        Spacer(Modifier.height(8.dp))
        Text(it, style = MaterialTheme.typography.bodyMedium)
    }
    if (snapshot.lastStatus != "OK") {
        Spacer(Modifier.height(6.dp))
        ErrorNotice(
            snapshot = snapshot,
            provider = profile.provider,
            backoffUntil = cache.backoffUntil(profile),
            use24h = use24h,
            onOpenSettings = onOpenSettings,
        )
    }
}

/**
 * CCRM-27 (Error Taxonomy): the typed failure as a tinted notice row — copy that
 * names the fix up top, the raw status as the small evidence line, and the one
 * action that actually helps for this kind. Renders *beside* the retained
 * last-good cards above, never in place of them.
 */
@Composable
private fun ErrorNotice(
    snapshot: com.robin.claudeusage.data.Snapshot,
    /** CCRM-57 (Provider Plumbing): the copy and the status link both key on it. */
    provider: com.robin.claudeusage.data.Provider,
    backoffUntil: Long,
    use24h: Boolean,
    onOpenSettings: () -> Unit,
) {
    val kind = ErrorKind.fromKey(snapshot.lastStatusKind)
    val context = LocalContext.current
    val tint = if (kind.severe) MaterialTheme.colorScheme.error else barFill(95.0)
    val detail = buildString {
        append(snapshot.lastStatus)
        // The retry moment comes from the backoff clock the app already keeps —
        // printed, not invented (CCRM-26 (Quick Links)'s honesty rule).
        if (kind == ErrorKind.RATE_LIMITED && backoffUntil > System.currentTimeMillis()) {
            append(" · next try ~${Fmt.timeOnly(Instant.ofEpochMilli(backoffUntil), use24h)}")
        }
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.11f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                kind.title(provider),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = tint,
            )
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = tint.copy(alpha = 0.8f),
            )
            when (kind) {
                // CCRM-26 (Quick Links): the "is it me or is it them" escape stays,
                // now scoped to the kinds where it answers the question.
                ErrorKind.NETWORK, ErrorKind.SERVER ->
                    TextButton(onClick = {
                        openInBrowser(context, QuickLinks.statusUrl(provider), null)
                    }) {
                        Text(QuickLinks.statusLabel(provider))
                    }
                ErrorKind.AUTH ->
                    TextButton(onClick = onOpenSettings) { Text("Open Settings") }
                // CCRM-87 (Update Channel): "Check for updates" on the github build;
                // the Play build has no action, since Play updates by itself.
                ErrorKind.INVALID_RESPONSE -> Channel.InvalidResponseAction(onOpenSettings)
                // CCBG-27 (Free Plan 403): the only fix is a plan change, so that is the
                // one link offered.
                ErrorKind.PLAN ->
                    TextButton(onClick = {
                        openInBrowser(context, QuickLinks.plansUrl(provider), null)
                    }) {
                        Text(QuickLinks.plansLabel(provider))
                    }
                else -> {}
            }
        }
    }
}

/**
 * CCRM-24 (Share Card): the open account's card, rendered off the main thread. Every
 * earlier snapshot in `cacheDir/share` is deleted first.
 */
private fun renderShareCard(
    context: android.content.Context,
    repo: UsageRepository,
    cache: UsageCache,
    profile: Profile,
    dark: Boolean,
    usageLeft: Boolean,
    showOverPace: Boolean,
): Bitmap? {
    ShareCard.Files.clear(context)
    // The ribbon follows the provenance of what is actually drawn — the snapshot's own
    // flag, or a synthetic history — never a mode read at some other moment (Astra, Step 6).
    val historySynthetic = SyntheticSeries.isOn
    val history = repo.history().points(profile)
    val account = WidgetHost.accounts(context, cache, dark, withEstimates = false)
        .firstOrNull { it.key == profile.key } ?: return null
    // CCRM-24 (Share Card), Weekly first: the rows follow the account's Headline, and
    // Auto reads whether the 5h binds the same way the notification does.
    val binding = AccountRead.sessionBinding(account.data, AccountRead.sessionHitsLimitAtMs(account.data, history))
    val model = ShareCard.model(
        account, history, dark, usageLeft, showOverPace,
        synthetic = account.synthetic || historySynthetic || SampleMode.isOn,
        headline = cache.headline(profile), sessionBinding = binding,
    )
    return ShareCard.render(context, model)
}

/**
 * CCRM-112 (Summary Snapshot): the Summary as an image — the accounts the filter shows, in the screen's order, then
 * the map with the layers on screen. Rendered off the main thread; every earlier snapshot in `cacheDir/share` goes
 * first. Null when no account shown has a reading.
 */
private fun renderSummaryCard(
    context: android.content.Context,
    repo: UsageRepository,
    cache: UsageCache,
    dark: Boolean,
    mode: PaceText.Mode,
    use24h: Boolean,
    showOverPace: Boolean,
    /** CCRM-124 (Tap to All): the notification's one-time All view is on screen, so the snapshot shows All. */
    allVisit: Boolean = false,
): Bitmap? {
    ShareCard.Files.clear(context)
    val configured = repo.configuredProfiles()
    val filter = if (allVisit) com.robin.claudeusage.data.SummaryFilter.ALL else cache.summaryFilter(configured)
    val shown = configured.filter { filter.matches(cache.tag(it)) }
    val histories = shown.associateWith { repo.history().points(it) }
    val rows = summaryRows(repo, shown, histories)
    if (!SummarySnapshot.hasReading(rows)) return null
    val accounts = WidgetHost.accounts(context, cache, dark, withEstimates = false)
    val model = SummarySnapshot.model(
        accounts = accounts,
        rows = rows,
        tags = shown.associate { it.key to cache.tag(it) },
        filter = filter,
        order = cache.summaryOrder(),
        layers = cache.mapLayers(),
        mode = mode,
        use24h = use24h,
        dark = dark,
        showOverPace = showOverPace,
        synthetic = SyntheticSeries.isOn || SampleMode.isOn || accounts.any { a -> a.synthetic && shown.any { it.key == a.key } },
        accentOf = { Palette.color(Palette.accentName(cache, it.profile), dark) },
        tagMarks = cache.tagMarks(),
    )
    return SummarySnapshot.render(context, model)
}

/** The render-then-preview dialog: the card as it will be sent, then Cancel or Share. */
@Composable
private fun SharePreview(bmp: Bitmap, onShare: () -> Unit, onDismiss: () -> Unit) {
    val image = remember(bmp) { bmp.asImageBitmap() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share snapshot") },
        text = {
            Image(
                image,
                contentDescription = "The snapshot that will be shared",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(bmp.width.toFloat() / bmp.height)
                    .clip(RoundedCornerShape(16.dp)),
            )
        },
        confirmButton = { TextButton(onClick = onShare) { Text("Share") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/**
 * The main screen's title (Robin, 2026-11-02): the app's identity — the Claude, ChatGPT and Gemini marks, always
 * all three, at the marks' own optical sizes (20 dp boxes, 4 dp apart), then "Cooldown". Where the three do not
 * fit beside the title in the width the top bar leaves, the app's own "Shared pace" tile (CCRM-101 (Icon v3),
 * `ic_app_mark`) stands in for them. The width is measured, not guessed.
 */
@Composable
private fun AppTitle(dark: Boolean) {
    val style = LocalTextStyle.current
    val measurer = rememberTextMeasurer()
    BoxWithConstraints {
        val textDp = with(LocalDensity.current) { measurer.measure("Cooldown", style).size.width.toDp() }
        val fitsThree = AppTitleMarks.fits(maxWidth, textDp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (fitsThree) {
                AppTitleMarks.providers.forEachIndexed { i, p ->
                    if (i > 0) Spacer(Modifier.width(AppTitleMarks.GAP))
                    ProviderMark(p, size = AppTitleMarks.MARK, tint = Palette.color(p.themeName, dark))
                }
            } else {
                Image(
                    painterResource(R.drawable.ic_app_mark),
                    contentDescription = null,
                    modifier = Modifier.size(AppTitleMarks.TILE),
                )
            }
            Spacer(Modifier.width(AppTitleMarks.TEXT_GAP))
            Text("Cooldown", maxLines = 1, softWrap = false)
        }
    }
}

/** The title's sizes, and the width the three marks need beside "Cooldown" ([width]); tested. */
internal object AppTitleMarks {
    val providers = listOf(Provider.CLAUDE, Provider.CHATGPT, Provider.ANTIGRAVITY)
    val MARK = 20.dp
    val GAP = 4.dp
    val TEXT_GAP = 8.dp
    val TILE = 24.dp

    fun width(textWidth: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp =
        MARK * providers.size + GAP * (providers.size - 1) + TEXT_GAP + textWidth

    /** The three marks show when the title slot holds them beside the text; else the tile. */
    fun fits(slot: androidx.compose.ui.unit.Dp, textWidth: androidx.compose.ui.unit.Dp): Boolean = slot >= width(textWidth)
}
