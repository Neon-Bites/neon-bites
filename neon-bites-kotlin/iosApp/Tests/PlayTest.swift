import XCTest

/// Plays the real app with fingers and takes pictures on the way.
final class PlayTest: XCTestCase {
    private let app = XCUIApplication()
    private func at(_ x: Double, _ y: Double) -> XCUICoordinate {   // x, y: the game's own 960 x 540 layout
        let f = app.windows.firstMatch.frame, s = min(f.width / 960, f.height / 540)
        return app.windows.firstMatch.coordinate(withNormalizedOffset: .zero).withOffset(CGVector(dx: (f.width - 960 * s) / 2 + x * s, dy: (f.height - 540 * s) / 2 + y * s))
    }
    private func tap(_ x: Double, _ y: Double, wait: Double = 1.2) { at(x, y).tap(); Thread.sleep(forTimeInterval: wait) }
    private func shot(_ name: String) {
        let a = XCTAttachment(screenshot: XCUIScreen.main.screenshot()); a.name = name; a.lifetime = .keepAlways; add(a)
        XCTAssertEqual(app.state, .runningForeground, "the app is gone at \(name)")
    }
    func testPlay() {
        continueAfterFailure = false
        XCUIDevice.shared.orientation = .landscapeLeft
        app.launch(); Thread.sleep(forTimeInterval: 2); shot("1-loading")
        Thread.sleep(forTimeInterval: 12); shot("2-welcome")
        tap(696, 374); shot("3-after-skip")
        tap(646, 218, wait: 2); shot("5-map")
        at(480, 300).press(forDuration: 0.05, thenDragTo: at(300, 260)); Thread.sleep(forTimeInterval: 1); shot("6-map-moved")
        let f = app.windows.firstMatch.frame
        tap(94, 500 + min(100, max(0, (f.height / min(f.width / 960, f.height / 540) - 540) / 2))); shot("7-title")
        tap(750, 118, wait: 6); shot("8-play")
        for x in [70.0, 185, 305, 420] { tap(x, 430, wait: 0.2) }
        Thread.sleep(forTimeInterval: 4); shot("9-cooking")
        XCUIDevice.shared.press(.home); Thread.sleep(forTimeInterval: 2); app.activate(); Thread.sleep(forTimeInterval: 2); shot("10-came-back")
        app.terminate(); app.launch(); Thread.sleep(forTimeInterval: 10); shot("11-opened-again")
    }
}
