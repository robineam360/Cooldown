import Foundation
import Testing

@testable import CooldownCore

/// CCRM-121 (No 5h Hidden): the fetch records whether the plan has a 5h window, so the app knows it when the snapshot
/// is not there to say it.
@Suite("Known 5h capability")
struct FiveHourCapabilityTests {

    @Test("a reading with a 5h window records it")
    func claudeHasFive() async {
        let h = Harness()
        h.api.queueUsage(HTTPResult(code: 200, body: claudeBody(session: 42, sessionReset: t0 + 3_600_000)))
        h.api.queueProfile(HTTPResult(code: 200, body: proProfile))
        _ = await h.repo.refresh("teams", manual: false)
        #expect(await h.repo.state("teams").hasFiveHour == true)
    }

    @Test("a weekly-only reading records no 5h")
    func chatGPTWeeklyOnly() async throws {
        let h = Harness(provider: .chatgpt)
        h.api.queueUsage(HTTPResult(code: 200, body: try Fixtures.text("chatgpt/weekly-only.json")))
        #expect(await h.repo.refresh("teams", manual: false).outcome == .success)
        #expect(await h.repo.state("teams").hasFiveHour == false)
    }

    @Test("a state written before the field decodes as unknown")
    func oldStateDecodes() throws {
        let old = #"{"lastSuccessAtMs":1,"lastAttemptAtMs":1,"lastKind":"success","lastMessage":"","consecutive429":0,"backoffUntilMs":0,"firstRenewalFailAtMs":0,"reauthNeeded":false,"planCheckedAtMs":0,"sessionKeyMs":0,"sessionPeak":0,"weeklyKeyMs":0,"weeklyPeak":0}"#
        let state = try JSONDecoder().decode(AccountState.self, from: Data(old.utf8))
        #expect(state.lastSuccessAtMs == 1)
        #expect(state.hasFiveHour == nil)
    }
}
