import CooldownCore
import Foundation
import OSLog
import WidgetKit

/// CCBG-109 (Widget Refresh Stall): a widget timeline fetches the accounts that are due before it draws, so the
/// home-screen and lock-screen widgets move while the app is closed. It runs the app's own `UsageRepository` — same
/// Keychain group, same App Group files, same gates — behind the cross-process `FetchLock` the app also takes, so the
/// two processes never renew one token family at once. `WidgetRefresh.dueKeys` keeps it at or under the app's 180 s
/// floor, and WidgetKit's own budget decides how often a timeline runs at all.
enum WidgetFetch {
    static let log = Logger(subsystem: "com.robinrichardrajan.cooldown", category: "WidgetFetch")

    /// One repository per extension process, so its serial gate covers every widget kind's timeline.
    static let repo: UsageRepository = {
        let info = Bundle.main.infoDictionary ?? [:]
        AppInfo.configure(version: info["CFBundleShortVersionString"] as? String, build: info["CFBundleVersion"] as? String, commit: nil)
        Antigravity.configure(clientSecret: info["AntigravityClientSecret"] as? String)
        let storage = Shared.storage
        return UsageRepository(api: APIClient(), credentials: CredentialStore.shared(accessGroup: Shared.keychainGroup),
                               storage: storage, lock: FetchLock(storage: storage), lockWaitMs: WidgetRefresh.lockWaitMs,
                               isKnown: { AccountsStore.lists($0, storage: storage) })
    }()

    /// Fetches every due account for the timeline of `kind`. CCBG-115 (Reload-All Budget): a reload the extension asks
    /// for counts against each widget's daily budget, so the other kinds are told to reload only when a success changed
    /// what the faces show (`WidgetReload.kinds`), and `kind` itself never is — its timeline draws the new reading.
    /// Returns quickly when nothing is due (the common case: the app or another timeline fetched a moment ago), and
    /// within about 12 s whatever the network does (`WidgetRefresh.run`: one 10 s deadline for every account, then a
    /// 2 s grace), after which the timeline draws from the cached snapshot.
    static func refreshIfDue(kind: String, now: Date = .now) async {
        let storage = Shared.storage
        let keys = AccountsStore(storage: storage).load().map(\.key)
        let due = WidgetRefresh.dueKeys(keys, states: AccountStateStore(storage: storage), nowMs: now.ms)
        guard !due.isEmpty else { return }
        let before = Faces.load(storage: storage, nowMs: now.ms)
        let results = await WidgetRefresh.run(repo, keys: due)
        let outcomes = results.map { "\($0.key):\(UsageRepository.kind($0.value.outcome))" }.sorted()
        guard results.values.contains(where: { $0.outcome == .success }) else {
            log.info("widget fetch (\(kind, privacy: .public)): \(outcomes.joined(separator: " "), privacy: .public)")
            return
        }
        // Judged at the same instant, so only the fetch can make the two differ, not the clock.
        let others = WidgetReload.kinds(before: before, after: Faces.load(storage: storage, nowMs: now.ms), running: kind)
        log.info("widget fetch (\(kind, privacy: .public)): \(outcomes.joined(separator: " "), privacy: .public) reload=\(others.joined(separator: ","), privacy: .public)")
        for other in others { WidgetCenter.shared.reloadTimelines(ofKind: other) }
    }
}
