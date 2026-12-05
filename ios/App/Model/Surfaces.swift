import ActivityKit
import BackgroundTasks
import CooldownCore
import Foundation
import OSLog
import UserNotifications
import WidgetKit

/// CCRM-94 (iOS App): what happens after every fetch — widgets and controls reload, the Live Activity updates, reset
/// alerts are rescheduled. iOS can't run anything at the moment a window resets, so everything is prepared ahead
/// from the known reset times (spec mobile §1–§2).
@MainActor
enum Surfaces {
    static func update(_ model: AppModel) async {
        guard !model.isDemo else { return }
        WidgetCenter.shared.reloadAllTimelines()
        ControlCenter.shared.reloadAllControls()
        let faces = Faces.load(storage: model.storage, nowMs: model.nowMs)
        await LiveActivities.sync(faces: faces)
        await ResetAlerts.schedule(faces: faces, states: model.states)
    }
}

// MARK: - Live Activity (wireframe rev B §6)

@MainActor
enum LiveActivities {
    /// What the Live Activity does after a fetch.
    enum Plan: Equatable {
        /// The rows to show (empty: no eligible row — the final frame if a shown window reset, else the activity ends).
        case rows([CooldownActivityAttributes.Row])
        /// CCRM-122 (Third Account) §2a″: the stored group has no accounts — no Live Activity; it starts again by itself
        /// the next time Cooldown runs once the group has accounts (the choice is kept).
        case groupEmpty
    }

    /// CCRM-122 rev C §2a′ / §2e: the group's accounts ranked exactly as the Summary ranks them under the Summary order
    /// (`LockScreenPick`, on `SummaryRank.ordered`), re-ranked on every update. Only accounts with a window running or a
    /// sign-in to fix are eligible, and eligibility is applied before the first `count` are taken. Zero eligible rows:
    /// `.rows([])` — the activity ends (a running one through the final frame, none starts) and starts again by itself
    /// at the first update where one is eligible. `faces` are in your order.
    static func plan(_ faces: [Face], group: SummaryFilter = Prefs.liveActivityGroup, order: SummaryOrder = Prefs.summaryOrder,
                     count: Int = Prefs.liveActivityCount, nowMs: Int64 = Date.now.ms) -> Plan {
        // CCRM-96 (Weekly First): each row leads with its account's Headline (Weekly by default; Auto takes over while
        // the 5h binds), the other window as the thin line.
        let leads = faces.map { $0.lead(for: .notification) }
        let candidates = zip(faces, leads).map { face, lead in
            LockScreenPick.Candidate(tag: face.account.accountTag, entry: face.rankEntry(nowMs: nowMs),
                                     eligible: lead.reset != nil || lead.status == .signIn)
        }
        switch LockScreenPick.pick(candidates, group: group, order: order, count: count) {
        case .groupEmpty: return .groupEmpty
        case .shown(let keys):
            let rows = keys.compactMap { key in leads.first { $0.account.key == key } }
                .map(CooldownActivityAttributes.Row.init)
            return .rows(rows)
        }
    }

    static func rows(_ faces: [Face]) -> [CooldownActivityAttributes.Row] {
        if case .rows(let rows) = plan(faces) { return rows }
        return []
    }

    static let log = Logger(subsystem: "com.robinrichardrajan.cooldown", category: "LiveActivity")

    /// Debug builds also print, so a device console (`devicectl … launch --console`) shows the decision.
    static func note(_ s: String) {
        log.info("\(s, privacy: .public)")
        #if DEBUG
        print("[LiveActivity] \(s)")
        #endif
    }

    static func sync(faces: [Face]) async {
        let running = Activity<CooldownActivityAttributes>.activities
        note("sync: on=\(Prefs.liveActivityOn) group=\(Prefs.liveActivityGroup.rawValue) order=\(Prefs.summaryOrder.rawValue) count=\(Prefs.liveActivityCount) faces=\(faces.map { "\($0.account.key):reset=\($0.reset.map(shortClock) ?? "nil"):\($0.status)" }) running=\(running.count)")
        guard Prefs.liveActivityOn, ActivityAuthorizationInfo().areActivitiesEnabled else {
            for activity in running { await activity.end(nil, dismissalPolicy: .immediate) }
            return
        }
        guard case .rows(let rows) = plan(faces) else {
            // §2a″: an empty group — none starts, a running one ends now.
            note("group empty: ending \(running.count)")
            for activity in running { await activity.end(nil, dismissalPolicy: .immediate) }
            return
        }
        note("rows=\(rows.map(\.key))")
        if rows.isEmpty {
            // No eligible row. CCBG-116 (False Reset Frame): only when a window the activity showed really reset does it
            // get the final frame for a few minutes, naming that window; rows that went for another reason (a group with
            // no window running, the account removed) end it at once. It re-arms when a fetch sees a new window.
            for activity in running {
                if let ended = CooldownActivityAttributes.ended(after: activity.content.state.rows) {
                    note("final frame: \(ended.windowName) reset")
                    await activity.end(ActivityContent(state: .init(rows: [], ended: ended), staleDate: nil),
                                       dismissalPolicy: .after(.now.addingTimeInterval(5 * 60)))
                } else {
                    note("no rows, nothing reset: ending at once")
                    await activity.end(nil, dismissalPolicy: .immediate)
                }
            }
            return
        }
        // Stale when the first window resets — the Weekly the row leads with, or its 5h ring (CCRM-103: every row is
        // Weekly-led, the 5h's reset rides in `fiveReset`) — so iOS greys it if the app hasn't refreshed by then.
        let stale = CooldownActivityAttributes.staleDate(rows)
        let content = ActivityContent(state: CooldownActivityAttributes.ContentState(rows: rows, ended: nil), staleDate: stale)
        if let activity = running.first {
            await activity.update(content)
            note("updated \(activity.id) state=\(activity.activityState)")
            // Only one is ever meant to run; end strays (an earlier install's, say).
            for extra in running.dropFirst() { await extra.end(nil, dismissalPolicy: .immediate) }
        } else {
            do {
                let started = try Activity.request(attributes: CooldownActivityAttributes(), content: content)
                note("requested \(started.id)")
            } catch {
                note("request failed: \(error)")
            }
        }
    }
}

// MARK: - Reset alerts (spec mobile §2)

enum ResetAlerts {
    static func requestPermission() async {
        _ = try? await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound])
    }

    /// One pending alert per account and window, at its reset. "If busy" is decided from the peak the last check saw.
    static func schedule(faces: [Face], states: [String: AccountState]) async {
        let center = UNUserNotificationCenter.current()
        let now = Date.now
        for face in faces {
            for weekly in [false, true] {
                let key = face.account.key
                let id = "reset.\(key).\(weekly ? "weekly" : "session")"
                center.removePendingNotificationRequests(withIdentifiers: [id])
                let mode = Prefs.resetMode(key, weekly: weekly)
                guard mode != "off", face.status != .plan, let reset = weekly ? face.weeklyReset : face.reset, reset > now else { continue }
                if mode == "smart" {
                    let state = states[key] ?? AccountState()
                    let peak = max(weekly ? state.weeklyPeak : state.sessionPeak, (weekly ? face.weeklyPct : face.pct) ?? 0)
                    guard peak >= 80 else { continue }
                }
                let content = UNMutableNotificationContent()
                content.title = "\(face.account.label): \(weekly ? "Weekly" : "5h") reset"
                content.body = "Usage is back at 0%."
                content.sound = .default
                content.threadIdentifier = key
                content.userInfo = ["key": key]
                let trigger = UNTimeIntervalNotificationTrigger(timeInterval: max(1, reset.timeIntervalSince(now)), repeats: false)
                try? await center.add(UNNotificationRequest(identifier: id, content: content, trigger: trigger))
            }
        }
    }
}

// MARK: - Background refresh

enum BackgroundRefresh {
    static let id = "com.robinrichardrajan.cooldown.refresh"

    /// Asks iOS for a refresh in 15 minutes or later; iOS decides when (spec mobile §1).
    static func schedule() {
        let request = BGAppRefreshTaskRequest(identifier: id)
        request.earliestBeginDate = Date(timeIntervalSinceNow: 15 * 60)
        try? BGTaskScheduler.shared.submit(request)
    }
}
