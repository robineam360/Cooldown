import ActivityKit
import CooldownCore
import SwiftUI

/// CCRM-94 (iOS App): Settings and History of wireframe rev B §3. Settings is an iOS grouped list with the Android
/// sections, plus Lock Screen (the Live Activity switch).
struct SettingsScreen: View {
    @Environment(AppModel.self) private var model
    @Environment(\.dismiss) private var dismiss
    @Environment(\.palette) private var p
    @Binding var sheet: Sheet?
    @AppStorage("theme", store: Prefs.standard) private var theme = "system"
    @AppStorage("density", store: Prefs.standard) private var density = Density.comfortable.rawValue
    @AppStorage("chartSize", store: Prefs.standard) private var chartSize = ChartSize.medium.rawValue
    @State private var renaming: Account?
    @State private var noMail = false
    @Environment(\.openURL) private var openURL
    @State private var details: Account?
    @State private var colouring: Account?
    @State private var clearing: Account?
    @State private var removing: Account?
    @AppStorage(Display.Key.timeFormat, store: Prefs.defaults) private var timeFormat = "system"
    @State private var usageMode = Display.mode.rawValue
    @State private var endMark = Display.usageEndMark
    @State private var openOnSummary = Prefs.openOnSummary
    @State private var summaryOrder = Prefs.summaryOrder
    @State private var tagMarks = Prefs.tagMarks
    @AppStorage(Display.Key.chartDown, store: Prefs.defaults) private var chartDown = false
    @AppStorage(Display.Key.clockFirst, store: Prefs.defaults) private var clockFirst = false
    @AppStorage(Display.Key.redPastPace, store: Prefs.defaults) private var redPastPace = true
    @AppStorage(Display.Key.themeColour, store: Prefs.defaults) private var themeColour = ThemeColours.perProvider

    /// One Accounts row: mark, name, plan chip, the tag chip (on every account, CCRM-110), then the status word. Where it
    /// cannot hold everything (addendum T4 B, iPhone 17e): the whole row; then a plain "Signed in" leaves whole (no
    /// "Signed…"); beside a warning the tag chip drops its word, keeping its glyph; only then does the name give.
    @ViewBuilder private func accountRow(_ account: Account) -> some View {
        let word = AccountStatus.listWord(provider: account.provider, state: model.states[account.key] ?? AccountState(),
                                          addedAtMs: account.addedAtMs, nowMs: model.nowMs)
        let status = model.isSample ? SampleRules.accountWord : word.text
        let warning = !model.isSample && word.tone != nil
        if warning {
            ViewThatFits(in: .horizontal) {
                rowLine(account, status: status, warning: true, nameWhole: true, chipWord: true, showStatus: true)
                rowLine(account, status: status, warning: true, nameWhole: true, chipWord: false, showStatus: true)
                rowLine(account, status: status, warning: true, nameWhole: false, chipWord: false, showStatus: true)
            }
        } else {
            ViewThatFits(in: .horizontal) {
                rowLine(account, status: status, warning: false, nameWhole: true, chipWord: true, showStatus: true)
                rowLine(account, status: status, warning: false, nameWhole: true, chipWord: true, showStatus: false)
                rowLine(account, status: status, warning: false, nameWhole: false, chipWord: true, showStatus: false)
            }
        }
    }

    private func rowLine(_ account: Account, status: String, warning: Bool, nameWhole: Bool, chipWord: Bool, showStatus: Bool) -> some View {
        HStack(spacing: 10) {
            ProviderMark(provider: account.provider, size: 20)
            Text(account.label).lineLimit(1).fixedSize(horizontal: nameWhole, vertical: false).layoutPriority(2)
            // The chips never give way before the name does (T4 B: only then does the name ellipsize).
            PlanChip(provider: account.provider, plan: model.states[account.key]?.plan, tier: model.states[account.key]?.tier)
                .fixedSize()
            TagChip(tag: account.accountTag, showWord: chipWord)
            Spacer(minLength: 0)
            if showStatus {
                Text(status).font(.system(size: 14)).lineLimit(1).fixedSize()
                    .foregroundStyle(warning ? p.orange : p.sub)
                    .layoutPriority(warning ? 3 : 0)
            }
        }
    }

    private var chevron: some View {
        Image(systemName: "chevron.right").font(.system(size: 13, weight: .semibold)).foregroundStyle(p.sub.opacity(0.7))
    }

    /// The Summary order row's scroll id: Lock Screen › Order opens Appearance there.
    static let summaryOrderRow = "appearance.summaryOrder"

    var body: some View {
        NavigationStack {
            ScrollViewReader { proxy in
            List {
                Section("Accounts") {
                    ForEach(model.accounts) { account in
                        // CCRM-96 (Weekly First) rev B §2: the row pushes the account's page (Plan, Accent colour,
                        // Headline, Model limits, Details, Clear history); the touch-and-hold menu stays.
                        NavigationLink {
                            AccountPage(account: account, onRename: { renaming = account },
                                        onSignIn: { sheet = model.signInAgain(account) })
                        } label: {
                        accountRow(account)
                        }
                        .contextMenu {
                            Button("Rename", systemImage: "pencil") { renaming = account }
                            TagSubmenu(account: account)
                            Button("Details…", systemImage: "info.circle") { details = account }
                            Button("Accent colour…", systemImage: "paintpalette") { colouring = account }
                            if !model.isSample {
                                Button("Sign in again", systemImage: "arrow.triangle.2.circlepath") {
                                    sheet = model.signInAgain(account)
                                }
                            }
                            Button("Clear usage history…", systemImage: "clock.arrow.circlepath") { clearing = account }
                            if !model.isSample { Button("Remove", systemImage: "trash", role: .destructive) { removing = account } }
                        }
                    }
                    .onMove { model.move(from: $0, to: $1) }
                    if !model.isSample { Button { sheet = .addAccount } label: { Label("Add account", systemImage: "plus") } }
                }
                // Android's "Usage credits" switches: one per account whose reading reports credits.
                let withCredits = model.accounts.filter { CardContent.credits(model.usage($0.key)?.credits) != nil }
                if !withCredits.isEmpty {
                    Section {
                        ForEach(withCredits) { account in
                            Toggle(isOn: Binding(get: { Display.creditsVisible(account.key) },
                                                 set: { Display.setCreditsVisible($0, for: account.key); model.displayChanged() })) {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Show for \(account.label)")
                                    Text("Credits card on this account's screen").font(.system(size: 13)).foregroundStyle(p.sub)
                                }
                            }
                        }
                    } header: { Text("Usage credits") }
                }
                // The sample data has no notifications or Live Activity to configure (rev B §7).
                if !model.isSample {
                Section {
                    // CCBG-85 (Reset Alert Labels), option A (Robin 2026-11-12): the account once, as a header row, then
                    // its "5h" and "Weekly" rows — Android's Reset pings layout; every label reads whole on a narrow iPhone.
                    ForEach(model.accounts) { account in
                        ResetAccountHeader(account: account)
                        // CCRM-121 (No 5h Hidden) §1e: no "5h" row for a plan with no 5h; its stored mode is kept and
                        // the row returns if the plan gains a 5h.
                        if NoFiveHour.planHasFive(model.usage(account.key), model.states[account.key]) { ResetModeRow(account: account, weekly: false) }
                        ResetModeRow(account: account, weekly: true)
                    }
                } header: { Text("Reset alerts") } footer: {
                    Text("“If busy” only alerts when the window that closed peaked at 80% or more. Alerts are set ahead from the reset times Cooldown last saw.")
                }
                LockScreenSection(onOrder: { withAnimation { proxy.scrollTo(Self.summaryOrderRow, anchor: .center) } })
                }
                Section {
                    Picker("Theme", selection: $theme) {
                        Text("System").tag("system"); Text("Light").tag("light"); Text("Dark").tag("dark")
                    }
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Theme colour")
                        ColourGrid(first: .perProvider, selection: Binding(
                            get: { themeColour == ThemeColours.perProvider ? nil : themeColour },
                            set: { themeColour = $0 ?? ThemeColours.perProvider; model.displayChanged() }))
                        Text(themeColour == ThemeColours.perProvider ? "Selected: Per provider: Claude orange, ChatGPT green."
                             : "Selected: \(themeColour). Every account's bars, numbers and charts use it, unless the account has its own accent colour.")
                            .font(.system(size: 13)).foregroundStyle(p.sub)
                    }
                    choice("Time format", $timeFormat, [("System", "system"), ("12-hour", "12"), ("24-hour", "24")],
                           note: "Times shown like \(CardContent.dayClock(Self.sampleTime, Self.sampleTime, Display.use24h, .current)).")
                    // CCRM-100 (Vs Pace Display): a third value. Stored as Display.setMode writes it (v1.9 then reads Used).
                    choice("Usage display", Binding(get: { usageMode }, set: { usageMode = $0; Display.setMode(PaceText.Mode(rawValue: $0) ?? .used) }),
                           [("Used", PaceText.Mode.used.rawValue), ("Left", PaceText.Mode.left.rawValue), ("Vs pace", PaceText.Mode.vsPace.rawValue)],
                           note: "How percentages read on every surface. Bars and colours always show what's spent. "
                               + (usageMode == PaceText.Mode.left.rawValue ? "Shows “53% left”: what remains of each window."
                                  : usageMode == PaceText.Mode.vsPace.rawValue ? "Shows “+10%” — how far under the pace mark you are (“−20%” over it): green under, red over."
                                  : "Shows “47% used”: what each window has consumed."))
                    // CCRM-103 (Hybrid Notification) rev D §1e: how a bar or ring ends at the usage. Line by default.
                    VStack(alignment: .leading, spacing: 8) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Usage end mark")
                            Text("How a bar or ring ends at your usage").font(.system(size: 13)).foregroundStyle(p.sub)
                        }
                        Picker("Usage end mark", selection: Binding(get: { endMark }, set: { mark in
                            endMark = mark
                            Display.setUsageEndMark(mark)
                            model.displayChanged()
                        })) {
                            Text("Round").tag(UsageEndMark.round); Text("Line").tag(UsageEndMark.line)
                            Text("Pace colour").tag(UsageEndMark.pace)
                        }
                        .pickerStyle(.segmented)
                        EndMarkPreviews()
                    }
                    // CCRM-98 (Summary Tab) P2: shown only with two or more accounts, on by default.
                    if SummaryRank.tabShown(accountCount: model.accounts.count) {
                        VStack(alignment: .leading, spacing: 6) {
                            Toggle("Open on the summary", isOn: Binding(get: { openOnSummary }, set: { openOnSummary = $0; Prefs.openOnSummary = $0 }))
                            Text("With two or more accounts, start on the All tab. Off: start on the last account you looked at.")
                                .font(.system(size: 13)).foregroundStyle(p.sub)
                        }
                        // Robin, 2026-11-02: the All tab's order, beside Open on the summary and shown with it. CCRM-122
                        // (Third Account) rev C §2a: it is also the Lock Screen panel's order (one setting, three writers).
                        VStack(alignment: .leading, spacing: 6) {
                            Picker("Summary order", selection: Binding(get: { summaryOrder }, set: { order in
                                summaryOrder = order
                                Prefs.summaryOrder = order
                                model.displayChanged()
                            })) {
                                ForEach(SummaryOrder.allCases, id: \.self) { Text($0.label).tag($0) }
                            }
                            Text("Also the order of the Lock Screen panel.").font(.system(size: 13)).foregroundStyle(p.sub)
                        }
                        .id(Self.summaryOrderRow)
                        // CCRM-118 (Header Glyphs) §2: whether each tag's mark is drawn (tabs, header, Summary rows). Shares the
                        // Summary group's gate; the Accounts tab and the filter always show both tags.
                        VStack(alignment: .leading, spacing: 6) {
                            Text("Tag marks").font(.system(size: 17)).accessibilityAddTraits(.isHeader)
                            ForEach(AccountTag.allCases, id: \.self) { tag in
                                Toggle(isOn: Binding(get: { tagMarks.shows(tag) }, set: { on in
                                    if tag == .work { tagMarks.work = on } else { tagMarks.personal = on }
                                    Prefs.tagMarks = tagMarks
                                    model.displayChanged()
                                })) {
                                    Label(tag.label, systemImage: TagGlyph.symbol(tag)).font(.system(size: 17)).foregroundStyle(p.txt)
                                }
                                .frame(minHeight: 44)
                            }
                            Text("Draws the tag's mark on account tabs, the account header and the Summary rows. Off, the account keeps its tag — Settings and the Summary filter always show both.")
                                .font(.system(size: 13)).foregroundStyle(p.sub)
                        }
                    }
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Density")
                        Picker("Density", selection: $density) {
                            Text("Comfortable").tag(Density.comfortable.rawValue); Text("Compact").tag(Density.compact.rawValue)
                        }
                        .pickerStyle(.segmented)
                        Text("Comfortable opens the first card's chart and keeps the rest a tap away. Compact folds each card to a title, bar and one line — tap it to open the chart in place.")
                            .font(.system(size: 13)).foregroundStyle(p.sub)
                    }
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Chart height")
                        Picker("Chart height", selection: $chartSize) {
                            Text("Small").tag(ChartSize.small.rawValue); Text("Medium").tag(ChartSize.medium.rawValue)
                            Text("Large").tag(ChartSize.large.rawValue)
                        }
                        .pickerStyle(.segmented)
                        Text("Large draws everything. Small keeps just the lines — guides, pace, curve — and drops every label; the pace and estimate text below the chart still say the numbers.")
                            .font(.system(size: 13)).foregroundStyle(p.sub)
                    }
                    choice("Chart orientation", $chartDown, [("Time across", false), ("Time down", true)],
                           note: "Time down puts usage on the same axis as the bar above it.")
                    choice("Reset time", $clockFirst, [("Countdown", false), ("Clock time", true)],
                           note: "Which form leads wherever a reset is shown. Where there's room, the other form keeps the second slot. "
                               + (clockFirst ? "Leads with “resets at 9:50 PM”." : "Leads with “resets in 2h 14m”, collapsing to “resets soon” inside five minutes."))
                    VStack(alignment: .leading, spacing: 6) {
                        Toggle("Show red past the pace mark", isOn: $redPastPace).onChange(of: redPastPace) { model.displayChanged() }
                        Text("Colours the bar past the even-pace tick, in the app, widgets and Live Activity. Off keeps the tick without the colour.")
                            .font(.system(size: 13)).foregroundStyle(p.sub)
                    }
                } header: { Text("Appearance") }
                Section {
                    LabeledContent("Version", value: AboutInfo.version())
                    LabeledContent("Made by", value: AboutInfo.author)
                    Button {
                        guard let url = AboutInfo.currentFeedbackURL() else { return }
                        openURL(url) { accepted in if !accepted { noMail = true } }
                    } label: {
                        HStack { Text("Share feedback").foregroundStyle(p.ink); Spacer(); chevron }
                    }
                    if let url = URL(string: AboutInfo.privacyURL) {
                        Link(destination: url) {
                            HStack { Text("Privacy policy").foregroundStyle(p.ink); Spacer(); chevron }
                        }
                    }
                    Text("Unofficial. Not affiliated with Anthropic, OpenAI or Google. “Claude” is a trademark of Anthropic, PBC; “ChatGPT” is a trademark of OpenAI; “Gemini” and “Antigravity” are trademarks of Google LLC.")
                        .font(.system(size: 13)).foregroundStyle(p.sub)
                } header: { Text("About") } footer: {
                    Text("Touch and hold an account to rename it, sign in again or remove it. Drag to reorder: the order is the same everywhere.")
                }
            }
            .navigationTitle("Settings")
            .toolbar {
                ToolbarItem(placement: .topBarLeading) { EditButton() }
                ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } }
            }
            .sheet(item: $renaming) { RenameSheet(account: $0) }
            .alert("Email me at \(AboutInfo.feedbackAddress)", isPresented: $noMail) { Button("OK", role: .cancel) {} }
            .alert("Remove “\(removing?.label ?? "")”?", isPresented: Binding(get: { removing != nil }, set: { if !$0 { removing = nil } })) {
                Button("Cancel", role: .cancel) { removing = nil }
                Button("Remove account", role: .destructive) { if let r = removing { Task { await model.remove(r.key) } }; removing = nil }
            } message: {
                Text(RemoveCopy.message(accountCount: model.accounts.count))
            }
            .alert("Clear usage history?", isPresented: Binding(get: { clearing != nil }, set: { if !$0 { clearing = nil } })) {
                Button("Cancel", role: .cancel) { clearing = nil }
                Button("Clear", role: .destructive) { if let c = clearing { model.clearHistory(c.key) }; clearing = nil }
            } message: {
                Text("This clears, for “\(clearing?.label ?? "")” only:\n•  8 days of trend history\n•  a year of session and weekly history\n\nCurrent readings and the sign-in stay.")
            }
            .sheet(item: $details) { AccountDetailsSheet(account: $0) }
            .sheet(item: $colouring) { AccentSheet(account: $0) }
            }
        }
    }
}

extension SettingsScreen {
    /// "Thu 11:45 PM" in the chosen format, for the Time format note.
    static let sampleTime: Int64 = {
        var c = DateComponents(); c.year = 2026; c.month = 10; c.day = 22; c.hour = 23; c.minute = 45
        return Int64((Calendar.current.date(from: c) ?? .now).timeIntervalSince1970 * 1000)
    }()

    /// A segmented choice with its note underneath, as Android's Appearance rows read.
    func choice<V: Hashable>(_ title: String, _ value: Binding<V>, _ options: [(String, V)], note: String) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title)
            Picker(title, selection: value) {
                ForEach(options, id: \.1) { Text($0.0).tag($0.1) }
            }
            .pickerStyle(.segmented)
            .onChange(of: value.wrappedValue) { model.displayChanged() }
            Text(note).font(.system(size: 13)).foregroundStyle(p.sub)
        }
    }
}

/// Appearance › Usage end mark's three previews (rev D §1e): each an over-pace ring (36 pt) and bar (54 × 8 pt), 64%
/// against a 52% mark, drawn Round · Line · Pace colour.
struct EndMarkPreviews: View {
    @Environment(\.palette) private var p
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let accent = Provider.claude.accent(scheme)
        HStack(spacing: 18) {
            ForEach(UsageEndMark.allCases, id: \.self) { mark in
                HStack(spacing: 8) {
                    GrammarRing(pct: 64, pace: 52, accent: accent, figure: Display.ringNumber(64, pace: 52),
                                figureColour: Display.isDistance(64, pace: 52)
                                    ? Display.figureColour(64, pace: 52, ink: p.ink, usage: p.ink, scheme) : nil,
                                endMark: mark, surface: p.card)
                        .frame(width: 36, height: 36)
                    GrammarBar(pct: 64, pace: 52, accent: accent, height: 8, showsRoom: false, endMark: mark, surface: p.card)
                        .frame(width: 54)
                }
            }
        }
        .padding(.top, 4)
        .accessibilityHidden(true)
    }
}

/// CCRM-96 (Weekly First) rev B §2 and CCRM-99 (Model Limits Toggle): one account's page — Plan, Accent colour,
/// Headline (Weekly · 5-hour · Auto; greyed with its reason on a plan with no 5h), Show model limits (only while the
/// plan reports one), Details and Clear usage history.
struct AccountPage: View {
    @Environment(AppModel.self) private var model
    @Environment(\.palette) private var p
    @Environment(\.colorScheme) private var scheme
    @Environment(\.dismiss) private var dismiss
    let account: Account
    /// The Settings screen owns the rename sheet, the sign-in sheets and the Remove alert; the page asks for them.
    var onRename: () -> Void = {}
    var onSignIn: () -> Void = {}
    @State private var removing = false
    @State private var headline = Headline.default
    @State private var tokenExpiry: Int64?
    @State private var modelLimits = true
    @State private var colouring = false
    @State private var details = false
    @State private var clearing = false

    /// Parity rev B §1-2: the status line with its check-now button, the condition rows, and the sign-in action.
    @ViewBuilder private var signInSection: some View {
        let state = model.states[account.key] ?? AccountState()
        let broken = state.reauthNeeded || state.lastKind == "authNeeded"
        Section {
            HStack(spacing: 8) {
                Text(AccountStatus.line(provider: account.provider, state: state, tokenExpiresAtMs: tokenExpiry,
                                        busy: model.isRefreshing, nowMs: model.nowMs))
                    .font(.system(size: 13.5)).foregroundStyle(p.sub)
                Spacer(minLength: 8)
                Button {
                    Task { await model.refresh(manual: true) }
                } label: {
                    Group {
                        if model.isRefreshing { ProgressView().controlSize(.small) }
                        else { Image(systemName: "arrow.clockwise").font(.system(size: 14, weight: .semibold)) }
                    }
                    .frame(width: 28, height: 28)
                    .overlay(Circle().stroke(p.sub.opacity(0.3), lineWidth: 1))
                }
                .buttonStyle(.borderless)
                .disabled(model.isRefreshing || model.isDemo)
                .accessibilityLabel("Check now")
            }
            ForEach(AccountStatus.conditions(provider: account.provider, state: state, addedAtMs: account.addedAtMs, nowMs: model.nowMs), id: \.text) { row in
                Text(row.text).font(.system(size: 13.5)).foregroundStyle(row.tone == .red ? p.red : p.orange)
            }
            if !model.isSample {
                Button(account.provider == .chatgpt ? "Sign in with a code" : "Sign in again", action: onSignIn)
                    .font(.system(size: 16, weight: broken ? .semibold : .regular))
                    .foregroundStyle(account.accent(scheme))
            }
        } header: { Text("Sign-in") } footer: {
            if account.provider == .chatgpt && !model.isSample {
                Text("Shows a short code to type at auth.openai.com — on this phone or any other device.")
            }
        }
    }

    var body: some View {
        let usage = model.usage(account.key)
        let hasSession = NoFiveHour.planHasFive(usage, model.states[account.key])
        let caps = usage?.modelCaps ?? []
        List {
            Section("Account") {
                // Parity rev B §1: the Name row renames (one sheet, shared with the touch-and-hold Rename).
                Button(action: onRename) {
                    LabeledContent("Name") {
                        HStack(spacing: 4) {
                            Text(account.label).lineLimit(1).truncationMode(.tail)
                            Image(systemName: "chevron.right").font(.system(size: 13, weight: .semibold)).foregroundStyle(p.sub.opacity(0.7))
                        }
                    }
                }
                .foregroundStyle(p.ink)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Plan")
                    // API-CONTRACT §11's name, as the pill shows it.
                    Text(model.states[account.key]?.plan.map { PlanNames.display(account.provider, $0, tier: model.states[account.key]?.tier) } ?? "—")
                        .font(.system(size: 15)).foregroundStyle(p.sub)
                }
                Button { colouring = true } label: {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Accent colour…").foregroundStyle(p.ink)
                        Circle().fill(account.accent(scheme)).frame(width: 12, height: 12)
                    }
                }
                // CCRM-110 (Account Tags) rev B §6 and the 2026-11-11 addendum: a menu picker of two rows, Personal · Work, glyphs
                // leading and a check on the current one; the Summary's filter groups by it. There is no None.
                LabeledContent("Tag") {
                    let tag = model.account(account.key)?.accountTag ?? .personal
                    Menu {
                        TagPickerRows(selection: tag) { model.setTag(account.key, $0) }
                    } label: {
                        HStack(spacing: 5) {
                            Image(systemName: TagGlyph.symbol(tag)).font(.system(size: 13))
                            Text(tag.label)
                            Image(systemName: "chevron.up.chevron.down").font(.system(size: 11, weight: .semibold))
                        }
                        .foregroundStyle(p.sub)
                        .accessibilityElement(children: .ignore)
                        .accessibilityLabel(tag.label)
                    }
                }
            }
            signInSection
            // CCRM-121 (No 5h Hidden) §1e: a plan with no 5h has no Headline control and no footer.
            if hasSession {
                Section {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Lead with")
                        Text("What widgets, the lock screen, the Live Activity, the iPad sidebar and the card order show first.")
                            .font(.system(size: 13)).foregroundStyle(p.sub)
                        Picker("Lead with", selection: Binding(get: { headline }, set: { new in
                            headline = new
                            Prefs.setHeadline(account.key, new)
                            model.displayChanged()
                        })) {
                            Text("Weekly").tag(Headline.weekly); Text("5-hour").tag(Headline.fiveHour); Text("Auto").tag(Headline.auto)
                        }
                        .pickerStyle(.segmented)
                    }
                } header: { Text("Headline") } footer: {
                    Text("Auto shows Weekly, and switches to 5h while 5h is past 90% or on course to run out before it resets.")
                }
            }
            if !caps.isEmpty {
                let names = caps.map { $0.modelName.replacingOccurrences(of: "Claude ", with: "") }
                Section("Model limits") {
                    Toggle(isOn: Binding(get: { modelLimits }, set: { on in
                        modelLimits = on
                        Prefs.setShowModelLimits(account.key, on)
                        model.displayChanged()
                    })) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Show model limits")
                            Text(modelLimits
                                 ? caps.map { "\($0.modelName.replacingOccurrences(of: "Claude ", with: "")) · \(Int($0.window.percent ?? 0))% this week" }.joined(separator: ", ")
                                 : "Hidden: \(names.joined(separator: ", ")). The limit still applies to that model; Cooldown just stops drawing it.")
                                .font(.system(size: 13)).foregroundStyle(p.sub)
                        }
                    }
                }
            }
            Section("Usage") {
                Button("Details…") { details = true }.foregroundStyle(p.ink)
                Button("Clear usage history…") { clearing = true }.foregroundStyle(p.red)
            }
            if !model.isSample {
                Section {
                    Button { removing = true } label: { Text("Remove account").frame(maxWidth: .infinity) }
                        .foregroundStyle(p.red)
                }
            }
        }
        .navigationTitle(account.label)
        .onAppear {
            headline = Prefs.headline(account.key)
            modelLimits = Prefs.showModelLimits(account.key)
            tokenExpiry = model.tokenExpiresAtMs(account.key)
        }
        .onChange(of: model.isRefreshing) { tokenExpiry = model.tokenExpiresAtMs(account.key) }
        .alert("Remove “\(account.label)”?", isPresented: $removing) {
            Button("Cancel", role: .cancel) {}
            Button("Remove account", role: .destructive) { let key = account.key; dismiss(); Task { await model.remove(key) } }
        } message: { Text(RemoveCopy.message(accountCount: model.accounts.count)) }
        .sheet(isPresented: $colouring) { AccentSheet(account: account) }
        .sheet(isPresented: $details) { AccountDetailsSheet(account: account) }
        .alert("Clear usage history?", isPresented: $clearing) {
            Button("Cancel", role: .cancel) {}
            Button("Clear", role: .destructive) { model.clearHistory(account.key) }
        } message: {
            Text("This clears, for “\(account.label)” only:\n•  8 days of trend history\n•  a year of session and weekly history\n\nCurrent readings and the sign-in stay.")
        }
    }
}

/// The colour swatches shared by Theme colour (led by "Per provider") and an account's Accent colour (led by its
/// provider's own colour). `nil` is the leading choice.
struct ColourGrid: View {
    enum First { case perProvider, provider(Provider) }
    let first: First
    @Binding var selection: String?
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 10), count: 6), spacing: 10) {
            swatch(nil)
            ForEach(ThemeColours.options) { swatch($0.name) }
        }
        .padding(.vertical, 2)
    }

    private func swatch(_ name: String?) -> some View {
        let on = selection == name
        return Button { selection = name } label: {
            ZStack {
                if let name, let option = ThemeColours.option(name) {
                    Circle().fill(scheme == .dark ? option.dark : option.light)
                } else {
                    switch first {
                    case .perProvider:
                        // Three equal bands since CCRM-55 (rev B §6 default).
                        Circle().fill(AngularGradient(stops: [
                            .init(color: Provider.claude.accent(scheme), location: 0), .init(color: Provider.claude.accent(scheme), location: 1 / 3),
                            .init(color: Provider.chatgpt.accent(scheme), location: 1 / 3), .init(color: Provider.chatgpt.accent(scheme), location: 2 / 3),
                            .init(color: Provider.antigravity.accent(scheme), location: 2 / 3), .init(color: Provider.antigravity.accent(scheme), location: 1),
                        ], center: .center))
                    case .provider(let provider):
                        Circle().fill(provider.accent(scheme))
                    }
                }
                if on { Image(systemName: "checkmark").font(.system(size: 14, weight: .bold)).foregroundStyle(.white) }
            }
            .frame(width: 36, height: 36)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(name ?? (first.isPerProvider ? "Per provider" : "Provider colour"))
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}

extension ColourGrid.First {
    var isPerProvider: Bool { if case .perProvider = self { true } else { false } }
}

/// Touch and hold → Accent colour…: the account's own colour over the theme colour (Android's three levels).
struct AccentSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(\.dismiss) private var dismiss
    @Environment(\.palette) private var p
    let account: Account
    @State private var name: String?

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 14) {
                ColourGrid(first: .provider(account.provider), selection: Binding(
                    get: { name }, set: { name = $0; Display.setAccentName($0, for: account.key); model.displayChanged() }))
                Text("First swatch: provider colour (default). This account's bars, numbers, charts and widgets use the colour picked here, whatever the theme colour.")
                    .font(.system(size: 13)).foregroundStyle(p.sub)
                Spacer(minLength: 0)
            }
            .padding(20)
            .navigationTitle("Accent colour · \(account.provider.displayName)").navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } } }
        }
        .presentationDetents([.medium])
        .onAppear { name = Display.accentName(account.key) }
    }
}

/// Touch and hold → Details…: what Android's dialog lists, from what this app records.
struct AccountDetailsSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(\.dismiss) private var dismiss
    let account: Account

    var body: some View {
        let state = model.states[account.key]
        NavigationStack {
            List {
                if let plan = state?.plan {
                    LabeledContent("Plan", value: PlanNames.display(account.provider, plan, tier: state?.tier))
                }
                if let email = state?.email { LabeledContent("Email", value: email) }
                LabeledContent("Last checked", value: stamp(state?.lastAttemptAtMs ?? 0))
                LabeledContent("Last successful check", value: stamp(state?.lastSuccessAtMs ?? 0))
                if state?.reauthNeeded == true {
                    Text("Sign-in stopped working: sign in again from the account's menu.").foregroundStyle(.orange)
                } else if account.provider == .claude, let added = account.addedAtMs {
                    let expiry = added + 30 * 86_400_000
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Sign-in expires around \(CardContent.dayClock(expiry, model.nowMs, Display.use24h, .current)) · ~\(max(0, (expiry - model.nowMs) / 86_400_000))d left")
                        Text("Anthropic doesn't report the real expiry. This is a flat ~30-day estimate from sign-in, corrected if renewal stops working earlier.")
                            .font(.system(size: 13)).foregroundStyle(.secondary)
                    }
                }
                LabeledContent("Added", value: account.addedAtMs.map { Date(ms: $0).formatted(date: .abbreviated, time: .omitted) } ?? "—")
            }
            .navigationTitle(account.label).navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Close") { dismiss() } } }
        }
    }

    private func stamp(_ ms: Int64) -> String {
        guard ms > 0 else { return "never" }
        let ago = Fmt.compactDuration(ms: max(model.nowMs - ms, 0))
        return "\(CardContent.dayClock(ms, model.nowMs, Display.use24h, .current)) · \(ago) ago"
    }
}

/// CCBG-85 (Reset Alert Labels): the account's name once, above its two rows — mark 18 + name 15 pt semibold.
struct ResetAccountHeader: View {
    let account: Account
    var body: some View {
        HStack(spacing: 10) {
            ProviderMark(provider: account.provider, size: 18)
            Text(account.label).font(.system(size: 15, weight: .semibold)).lineLimit(1)
        }
        .accessibilityAddTraits(.isHeader)
    }
}

/// One account's window: Off / If busy / Always (spec mobile §2). Turning one on asks for notification permission.
struct ResetModeRow: View {
    @Environment(AppModel.self) private var model
    let account: Account
    let weekly: Bool
    @State private var mode = "smart"

    var body: some View {
        HStack(spacing: 10) {
            // Under the header's name: the mark's 18 pt and its 10 pt gap.
            Text(weekly ? "Weekly" : "5h").lineLimit(1).padding(.leading, 28)
                .accessibilityHidden(true)  // the control reads "<name>, 5h reset alert"
            Spacer(minLength: 8)
            Picker("", selection: $mode) {
                Text("Off").tag("off"); Text("If busy").tag("smart"); Text("Always").tag("always")
            }
            .pickerStyle(.segmented).fixedSize()
            .accessibilityLabel("\(account.label), \(weekly ? "Weekly" : "5h") reset alert")
        }
        .onAppear { mode = Prefs.resetMode(account.key, weekly: weekly) }
        .onChange(of: mode) { _, new in
            guard new != Prefs.resetMode(account.key, weekly: weekly) else { return }
            Prefs.setResetMode(account.key, weekly: weekly, new)
            Task {
                if new != "off" { await ResetAlerts.requestPermission() }
                model.surfacesChanged()
            }
        }
    }
}

/// The Live Activity switch and what it shows — CCRM-122 (Third Account) rev C §2e: the "Shows" picks are gone; a group
/// (All · Personal · Work), the Summary order (chosen in Appearance, named here) and a count (1 · 2 · 3). The last three
/// rows exist with two or more accounts, the Summary's gate.
struct LockScreenSection: View {
    @Environment(AppModel.self) private var model
    @AppStorage("liveActivity.on", store: Prefs.defaults) private var on = false
    /// Opens Appearance at Summary order (the order is not chosen here).
    var onOrder: () -> Void = {}
    /// Mirrors the stored group and count so a tap redraws at once (UserDefaults isn't observed).
    @State private var group = Prefs.liveActivityGroup
    @State private var count = Prefs.liveActivityCount

    var body: some View {
        let _ = model.displayStamp
        let tags = model.accounts.map(\.accountTag)
        let gated = LockScreenPick.gated(accountCount: model.accounts.count)
        Section {
            Toggle("Live Activity", isOn: $on)
                .onChange(of: on) { model.surfacesChanged() }
            if gated {
                LockScreenRows(group: group, order: Prefs.summaryOrder, count: count, tags: tags,
                               onGroup: { group = $0; Prefs.liveActivityGroup = $0; model.surfacesChanged() },
                               onOrder: onOrder,
                               onCount: { count = $0; Prefs.liveActivityCount = $0; model.surfacesChanged() })
            }
        } header: { Text("Lock Screen") } footer: {
            Text(LockScreenRows.footer(enabled: ActivityAuthorizationInfo().areActivitiesEnabled, gated: gated, group: group, tags: tags))
        }
    }
}

/// §2e's three rows, drawn as rows of the Settings list (and alone for the renders): "Accounts" with the group's segments
/// (a group no account carries is dimmed to 38%; a tap selects nothing and shows the note for 3 s), "Order" naming the
/// Summary order with a way to change it, and "How many" 1 · 2 · 3.
struct LockScreenRows: View {
    let group: SummaryFilter
    let order: SummaryOrder
    let count: Int
    let tags: [AccountTag]
    var onGroup: (SummaryFilter) -> Void = { _ in }
    var onOrder: () -> Void = {}
    var onCount: (Int) -> Void = { _ in }
    /// For renders only: the note as it reads right after a tap on a dimmed segment.
    var previewNotice: SummaryFilter?
    @State private var notice: SummaryFilter?
    @State private var noticeToken = 0
    @Environment(\.palette) private var p

    static let note = "Tag one in Accounts."
    static let shownFooter = "Up to three accounts’ Weekly and 5h on the Lock Screen while a window runs, in the Summary’s order. iOS keeps it up to 8 hours and it updates when Cooldown checks."

    /// The section's footer: switched off in iOS; the stored group empty (§2a″); otherwise what the panel does.
    static func footer(enabled: Bool, gated: Bool, group: SummaryFilter, tags: [AccountTag]) -> String {
        guard enabled else { return "Live Activities are switched off for Cooldown in the iOS Settings app." }
        if gated, LockScreenPick.isEmpty(group, tags: tags) {
            return "No \(group.label) accounts, so nothing shows on the Lock Screen. Tag one in Accounts, or choose another group."
        }
        return shownFooter
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 10) {
                Text("Accounts")
                Spacer(minLength: 0)
                Segments(items: SummaryFilter.allCases.map { Segments.Item(id: $0.rawValue, label: $0.label, tag: $0.tag) }, selected: group.rawValue,
                         dimmed: Set(SummaryFilter.allCases.filter { LockScreenPick.isEmpty($0, tags: tags) }.map(\.rawValue))) { id in
                    guard let f = SummaryFilter(rawValue: id) else { return }
                    if LockScreenPick.isEmpty(f, tags: tags) { show(f) } else { onGroup(f) }
                }
                .accessibilityLabel("Accounts")
            }
            if let shown = notice ?? previewNotice {
                Text("No \(shown.label) accounts yet. \(Self.note)").font(.system(size: 12)).foregroundStyle(p.sub)
            }
        }
        .frame(minHeight: 44)
        Button(action: onOrder) {
            HStack(spacing: 10) {
                Text("Order").foregroundStyle(p.ink)
                Spacer(minLength: 0)
                Text("Summary order: \(order.header)").font(.system(size: 15)).foregroundStyle(p.sub).lineLimit(1)
                Image(systemName: "chevron.right").font(.system(size: 13, weight: .semibold)).foregroundStyle(p.sub.opacity(0.7))
            }
            .frame(minHeight: 44)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityHint("Opens Appearance, Summary order")
        HStack(spacing: 10) {
            Text("How many")
            Spacer(minLength: 0)
            Segments(items: LockScreenPick.counts.map { Segments.Item(id: "\($0)", label: "\($0)") }, selected: "\(count)", dimmed: []) { id in
                if let n = Int(id) { onCount(n) }
            }
            .accessibilityLabel("How many accounts")
        }
        .frame(minHeight: 44)
    }

    private func show(_ filter: SummaryFilter) {
        notice = filter
        noticeToken += 1
        let token = noticeToken
        Task { @MainActor in
            try? await Task.sleep(nanoseconds: 3_000_000_000)
            if noticeToken == token { notice = nil }
        }
    }

    /// An outlined segmented bar (the app's own, as the Summary filter): the chosen segment a tonal fill and semibold; a
    /// dimmed segment at 38%, still tappable so it can answer. Tags lead with their 12 pt glyph.
    struct Segments: View {
        struct Item: Identifiable {
            let id: String
            let label: String
            var tag: AccountTag? = nil
        }
        let items: [Item]
        let selected: String
        let dimmed: Set<String>
        let onTap: (String) -> Void
        @Environment(\.palette) private var p

        var body: some View {
            HStack(spacing: 0) {
                ForEach(Array(items.enumerated()), id: \.offset) { i, item in
                    let on = item.id == selected
                    let off = dimmed.contains(item.id)
                    Button { onTap(item.id) } label: {
                        HStack(spacing: 4) {
                            if let tag = item.tag {
                                Image(systemName: TagGlyph.symbol(tag)).font(.system(size: 12, weight: on ? .semibold : .regular))
                                    .accessibilityHidden(true)
                            }
                            Text(item.label).font(.system(size: 14, weight: on ? .semibold : .regular))
                        }
                        .foregroundStyle(p.ink)
                        .opacity(off ? 0.38 : 1)
                        .padding(.horizontal, 10)
                        .frame(minWidth: 36, minHeight: 32)
                        .background(on ? p.ink.opacity(0.13) : Color.clear)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .overlay(alignment: .leading) { if i > 0 { Rectangle().fill(p.sub.opacity(0.5)).frame(width: 1) } }
                    .accessibilityLabel(off ? "\(item.label), dimmed" : item.label)
                    .accessibilityAddTraits(on ? .isSelected : [])
                }
            }
            .frame(height: 32)
            .clipShape(RoundedRectangle(cornerRadius: 8))
            .overlay(RoundedRectangle(cornerRadius: 8).stroke(p.sub.opacity(0.5), lineWidth: 1))
            .fixedSize()
            .accessibilityElement(children: .contain)
        }
    }
}

/// History: Android's screen as shipped — per account, 5-hour / 7-day, week by week.
/// The Remove alert's message (Android's lines, adapted; the last account adds a line about the first-launch screen).
enum RemoveCopy {
    static func message(accountCount: Int) -> String {
        "This deletes, permanently and only for this account:\n•  the saved sign-in\n•  its cached usage and settings — alerts, credits, reset alerts\n•  8 days of trend history\n•  a year of session and weekly history"
            + (accountCount == 1 ? "\n\nThis is your only account. Cooldown goes back to its first-launch screen." : "")
    }
}

/// CCRM-94 (iOS App) parity wireframes rev B §4: History's layout rules. Since CCRM-116 (Inner Panes) the two panes
/// follow the main page's rule (`PaneGeometry`): a regular-width window shows 5-hour and 7-day as two panes — side by
/// side when wider than tall, 5-hour over 7-day when taller — so History never disagrees with the page (CCBG-90 (Inner
/// Portrait Stretch)). The 600 pt breakpoint is gone.
enum HistoryLayout {
    static func twoColumns(regularWidth: Bool) -> Bool { regularWidth }

    static func footnote(twoColumns: Bool, kind: String) -> String {
        "History is recorded as each window closes, so it fills in over time. Peak "
            + (twoColumns ? "5h and weekly" : kind == HistoryStats.sessionKind ? "5h" : "weekly")
            + " readings are sampled when the app checks."
    }
}

struct HistoryScreen: View {
    @Environment(AppModel.self) private var model
    @Environment(\.palette) private var p
    @Environment(\.colorScheme) private var scheme
    @Environment(\.horizontalSizeClass) private var sizeClass
    @State private var key: String?
    @State private var kind = HistoryStats.sessionKind
    @State private var weekIndex5 = 0
    @State private var weekIndex7 = 0
    @State private var size: CGSize = .zero

    private var panes: Bool { HistoryLayout.twoColumns(regularWidth: sizeClass == .regular) }
    private var tall: Bool { panes && size != .zero && PaneGeometry.axis(for: size) == .stacked }

    private func index(_ kind: String) -> Binding<Int> {
        kind == HistoryStats.sessionKind ? $weekIndex5 : $weekIndex7
    }

    var body: some View {
        let account = model.account(key ?? model.selectedKey) ?? model.accounts.first
        let state = account.flatMap { model.states[$0.key] }
        // A plan with no 5-hour window has one pane at every width (no picker, no second pane).
        let usage = account.flatMap { model.usage($0.key) }
        let hasSession = usage == nil || usage?.session != nil
        let two = hasSession && panes
        let activeKind = hasSession ? kind : HistoryStats.weeklyKind
        let strip = AccountTabs(accounts: model.accounts, selected: Binding(get: { account?.key }, set: { key = $0; weekIndex5 = 0; weekIndex7 = 0 }))
        Group {
            if panes {
                // The strip stays above the panes at the column's width; the footnote closes the 7-day pane.
                VStack(alignment: .leading, spacing: 14) {
                    strip.padding(.horizontal, -20)
                    if let account {
                        PaneSplit(hasSecond: hasSession) {
                            ScrollView {
                                if hasSession {
                                    pane(account, kind: HistoryStats.sessionKind, heading: "5-hour windows", state: state, two: true)
                                        .padding(.bottom, 16)
                                } else {
                                    weeklyPane(account, state: state, two: two, kind: activeKind)
                                }
                            }
                            .scrollBounceBehavior(.basedOnSize)
                        } second: {
                            ScrollView { weeklyPane(account, state: state, two: two, kind: activeKind) }
                                .scrollBounceBehavior(.basedOnSize)
                        }
                    }
                }
                .padding(.horizontal, 20).padding(.top, 8).padding(.bottom, 12)
            } else {
                ScrollView {
                    VStack(alignment: .leading, spacing: 14) {
                        strip.padding(.horizontal, -16)
                        if let account {
                            if hasSession {
                                Picker("Window", selection: $kind) {
                                    Text("5-hour").tag(HistoryStats.sessionKind)
                                    Text("7-day").tag(HistoryStats.weeklyKind)
                                }
                                .pickerStyle(.segmented).frame(width: 200)
                            }
                            pane(account, kind: activeKind, heading: nil, state: state, two: false)
                        }
                        footnote(two: false, kind: activeKind)
                    }
                    .padding(.horizontal, 16).padding(.top, 8)
                }
            }
        }
        .onGeometryChange(for: CGSize.self) { $0.size } action: { size = $0 }
        .background(p.bg.ignoresSafeArea())
        .navigationTitle("Usage history")
        // CCRM-116 §6: taller than wide, the back button and the title share the bar, as on the main page.
        .navigationBarTitleDisplayMode(tall ? .inline : .large)
    }

    /// The 7-day pane: Plan Fit, the week card, then the footnote that closes it.
    private func weeklyPane(_ account: Account, state: AccountState?, two: Bool, kind: String) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            pane(account, kind: HistoryStats.weeklyKind, heading: two ? "7-day windows" : nil, state: state, two: two)
            footnote(two: two, kind: kind)
        }
        .padding(.bottom, 16)
    }

    private func footnote(two: Bool, kind: String) -> some View {
        Text(HistoryLayout.footnote(twoColumns: two, kind: kind))
            .font(.system(size: 13.5)).foregroundStyle(p.txt)
            .fixedSize(horizontal: false, vertical: true)
    }

    /// One window kind's column: an optional heading, Plan Fit on the 7-day side, then the week card.
    @ViewBuilder private func pane(_ account: Account, kind: String, heading: String?, state: AccountState?, two: Bool) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            if let heading {
                Text(heading).font(.system(size: 14, weight: .semibold)).foregroundStyle(account.accent(scheme)).padding(.leading, 4)
            }
            if kind == HistoryStats.weeklyKind, state?.lastKind != "plan" { planFit(account, two: two) }
            weekCard(account, kind: kind, index: index(kind))
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    /// Android's Plan Fit block (iOS subset: no plan or model tags on history records yet, so the plan is the live one and
    /// the cap is the generic "the cap"). Shown for a new account too, hidden for a plan-refused one (caller).
    @ViewBuilder private func planFit(_ account: Account, two: Bool) -> some View {
        let st = model.states[account.key]
        let live = st?.plan.map { PlanNames.display(account.provider, $0, tier: st?.tier) }
        let reading = PlanFit.evaluate(records: model.records[account.key] ?? [], livePlan: live, nowMs: model.nowMs)
        let lines = PlanFitCopy.build(reading, fallbackPlan: live, compact: !two)
        VStack(alignment: .leading, spacing: 0) {
            Text(lines.header).font(.system(size: 11, weight: .semibold)).foregroundStyle(p.sub)
            Text(lines.reading).font(.system(size: 15, weight: .semibold)).foregroundStyle(p.ink).padding(.top, 2)
            Text(lines.evidence).font(.system(size: 13)).foregroundStyle(p.sub).padding(.top, 2)
            if let five = lines.fiveHourLine { Text(five).font(.system(size: 13)).foregroundStyle(p.sub).padding(.top, 2) }
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(p.fill, in: RoundedRectangle(cornerRadius: 12, style: .continuous))
        .accessibilityElement(children: .combine)
    }

    @ViewBuilder private func weekCard(_ account: Account, kind: String, index weekIndex: Binding<Int>) -> some View {
        let weeks = HistoryStats.weeks(bars: bars(account, kind: kind), timeZone: .current)
        let index = min(weekIndex.wrappedValue, max(weeks.count - 1, 0))
        CardBox {
            if weeks.isEmpty {
                Text("No closed windows yet.").foregroundStyle(p.txt).frame(maxWidth: .infinity)
            } else {
                let week = weeks[index]
                HStack {
                    Button { weekIndex.wrappedValue = index + 1 } label: { Image(systemName: "chevron.left") }
                        .disabled(index + 1 >= weeks.count).accessibilityLabel("Earlier week")
                    VStack(spacing: 2) {
                        Text(index == 0 ? "This week" : index == 1 ? "Last week" : HistoryContent.weekTitle(mondayISO: week.monday))
                            .font(.system(size: 17, weight: .semibold))
                        Text(range(week.monday)).font(.system(size: 14)).foregroundStyle(p.txt)
                    }
                    .frame(maxWidth: .infinity)
                    Button { weekIndex.wrappedValue = index - 1 } label: { Image(systemName: "chevron.right") }
                        .disabled(index == 0).accessibilityLabel("Later week")
                }
                .foregroundStyle(p.ink)
                let maxed = week.bars.filter(\.hitLimit).count
                Text("\(week.bars.count) \(kind == HistoryStats.sessionKind ? "session" : "week")\(week.bars.count == 1 ? "" : "s")\(maxed > 0 ? " · \(maxed) maxed out" : "")")
                    .font(.system(size: 14)).foregroundStyle(p.txt).frame(maxWidth: .infinity).padding(.vertical, 10)
                ForEach(week.bars, id: \.resetMs) { bar in
                    HStack(spacing: 10) {
                        VStack(alignment: .leading, spacing: 1) {
                            Text(CardContent.dayClock(bar.startMs, model.nowMs, Display.use24h, .current)).font(.system(size: 13.5)).foregroundStyle(p.txt)
                            if bar.current {
                                Text("now").font(.system(size: 12.5, weight: .semibold)).foregroundStyle(account.accent(scheme))
                            }
                        }
                        .frame(width: 104, alignment: .leading)
                        UsageBar(pct: bar.peakPct, pace: nil, accent: account.accent(scheme), height: 11)
                        Text("\(Int(bar.peakPct))%").font(.system(size: 13.5)).monospacedDigit()
                            .foregroundStyle(bar.peakPct >= 100 ? p.red : p.txt).frame(width: 44, alignment: .trailing)
                    }
                    .padding(.vertical, 3)
                }
            }
        }
    }

    private func bars(_ account: Account, kind: String) -> [HistoryStats.Bar] {
        let records = model.records[account.key] ?? []
        let usage = model.usage(account.key)
        let window = kind == HistoryStats.sessionKind ? usage?.session : usage?.weekly
        let state = model.states[account.key]
        var current: HistoryStats.Bar?
        if let window, let reset = window.resetsAtMs {
            let peak = max(window.percent ?? 0, kind == HistoryStats.sessionKind ? state?.sessionPeak ?? 0 : state?.weeklyPeak ?? 0)
            current = .init(startMs: reset - HistoryStats.windowMs(kind: kind), resetMs: reset, peakPct: peak,
                            hitLimit: peak >= HistoryStats.hitLimitThreshold, current: true)
        }
        return HistoryStats.bars(records: records, kind: kind, current: current)
    }

    /// "20–26 Oct" for the week starting on that Monday.
    private func range(_ mondayISO: String) -> String {
        let parse = DateFormatter()
        parse.locale = Locale(identifier: "en_US_POSIX"); parse.dateFormat = "yyyy-MM-dd"
        guard let monday = parse.date(from: mondayISO),
              let sunday = Calendar(identifier: .gregorian).date(byAdding: .day, value: 6, to: monday) else { return mondayISO }
        let day = DateFormatter(); day.locale = Locale(identifier: "en_GB"); day.dateFormat = "d"
        let dayMonth = DateFormatter(); dayMonth.locale = Locale(identifier: "en_GB"); dayMonth.dateFormat = "d MMM"
        let sameMonth = Calendar.current.component(.month, from: monday) == Calendar.current.component(.month, from: sunday)
        return "\(sameMonth ? day.string(from: monday) : dayMonth.string(from: monday))–\(dayMonth.string(from: sunday))"
    }
}
