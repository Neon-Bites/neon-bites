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
    /// a tiny grey copy of the screen, to see whether it changed
    private func small() -> [Int] {
        var px = [UInt8](repeating: 0, count: 96 * 54)
        let c = CGContext(data: &px, width: 96, height: 54, bitsPerComponent: 8, bytesPerRow: 96, space: CGColorSpaceCreateDeviceGray(), bitmapInfo: CGImageAlphaInfo.none.rawValue)!
        c.draw(XCUIScreen.main.screenshot().image.cgImage!, in: CGRect(x: 0, y: 0, width: 96, height: 54))
        return px.map(Int.init)
    }
    private func differ(_ a: [Int], _ b: [Int]) -> Double { Double(zip(a, b).map { abs($0 - $1) }.reduce(0, +)) / Double(a.count) }
    /// opens every window from the title and closes it again with its own button
    func testTour() {
        XCUIDevice.shared.orientation = .landscapeLeft
        app.launch(); Thread.sleep(forTimeInterval: 14)
        shot("01-start"); tap(696, 374); shot("02-skipped")
        let title = small()
        let windows: [(String, Double, Double, Double, Double)] = [
            ("03-upgrades", 752, 218, 480, 504), ("04-levels", 852, 218, 480, 483), ("05-shop", 644, 427, 480, 430), ("06-styles", 742, 427, 480, 504), ("07-regulars", 850, 427, 480, 504), ("08-achievements", 680, 484, 480, 504),
            ("09-missions", 90, 379, 480, 504), ("10-today", 90, 438, 480, 504), ("11-settings", 51, 505, 364, 437), ("12-comments", 300, 353, 480, 504), ("13-tutorial", 836, 484, 922, 27),
        ]
        for (name, x, y, bx, by) in windows {
            tap(x, y); shot(name); let d = differ(small(), title); XCTAssertGreaterThan(d, 6, "\(name) did not open")
            tap(bx, by); let e = differ(small(), title); print("TOUR \(name) opened \(Int(d)) closed \(Int(e))"); if e > 6 { shot(name + "-not-closed"); XCTFail("\(name) did not close: \(e)") }
        }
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
        tap(56, 360, wait: 0.2); tap(124, 360, wait: 0.2)
        Thread.sleep(forTimeInterval: 4); shot("9-cooking")
        XCUIDevice.shared.press(.home); Thread.sleep(forTimeInterval: 2); app.activate(); Thread.sleep(forTimeInterval: 2); shot("10-came-back")
        app.terminate(); app.launch(); Thread.sleep(forTimeInterval: 10); shot("11-opened-again")
    }
}
