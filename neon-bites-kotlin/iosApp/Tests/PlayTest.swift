import XCTest

/// Plays the real app with fingers and takes pictures on the way.
/// Every place is given in the game's own 960 x 540 layout. On an iPad the game makes menus, the bar and the kitchen bigger;
/// `inMenu`, `inBar` and `inKitchen` do the same sums as CONFIG.lift and UI.zoom in the game.
final class PlayTest: XCTestCase {
    private struct Window {
        let name: String
        let open: (x: Double, y: Double)
        let close: (x: Double, y: Double)
        var grows = 1.03  // how much bigger this window may get on an iPad
    }

    private let windows = [
        Window(name: "03-upgrades", open: (752, 218), close: (480, 504)),
        Window(name: "04-levels", open: (852, 218), close: (480, 483), grows: 1.22),
        Window(name: "05-shop", open: (644, 427), close: (480, 430)),
        Window(name: "06-styles", open: (742, 427), close: (480, 504)),
        Window(name: "07-regulars", open: (850, 427), close: (480, 504)),
        Window(name: "08-achievements", open: (680, 484), close: (480, 504)),
        Window(name: "09-missions", open: (90, 379), close: (480, 504)),
        Window(name: "10-today", open: (90, 438), close: (480, 504)),
        Window(name: "11-settings", open: (51, 505), close: (364, 437), grows: 1.34),
        Window(name: "12-comments", open: (300, 353), close: (364, 504)),
        Window(name: "13-tutorial", open: (836, 484), close: (922, 27)),
    ]

    private let app = XCUIApplication()
    private var frame: CGRect { app.windows.firstMatch.frame }
    private var scale: Double { min(frame.width / 960, frame.height / 540) }

    /// the room above and below the 16:9 layout: 0 on an iPhone
    private var room: Double { min(100, max(0, (frame.height / scale - 540) / 2)) }

    private func inMenu(_ p: (x: Double, y: Double), grows: Double) -> (x: Double, y: Double) {
        let z = min(1 + room * 0.004, grows)
        return (480 + (p.x - 480) * z, 270 + (p.y - 270) * z)
    }

    private func inBar(_ p: (x: Double, y: Double)) -> (x: Double, y: Double) {
        let z = 1 + room * 0.0024
        return (960 - (960 - p.x) * z, p.y * z - room)
    }

    private func inKitchen(_ p: (x: Double, y: Double)) -> (x: Double, y: Double) {
        (p.x, 540 + room - (540 - p.y) * (1 + room * 0.0026))
    }

    private func wait(_ seconds: Double) { Thread.sleep(forTimeInterval: seconds) }

    private func at(_ x: Double, _ y: Double) -> XCUICoordinate {
        let f = frame, s = scale
        let place = CGVector(dx: (f.width - 960 * s) / 2 + x * s, dy: (f.height - 540 * s) / 2 + y * s)
        return app.windows.firstMatch.coordinate(withNormalizedOffset: .zero).withOffset(place)
    }

    private func tap(_ x: Double, _ y: Double, wait seconds: Double = 1.2) {
        at(x, y).tap()
        wait(seconds)
    }

    private func tap(_ p: (x: Double, y: Double), wait seconds: Double = 1.2) { tap(p.x, p.y, wait: seconds) }

    private let title = 1.05, welcome = 1.3

    private func shot(_ name: String) {
        let a = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        a.name = name
        a.lifetime = .keepAlways
        add(a)
        XCTAssertEqual(app.state, .runningForeground, "the app is gone at \(name)")
    }

    /// a tiny grey copy of the screen, to see whether it changed
    private func small() -> [Int] {
        let w = 96, h = 54
        var px = [UInt8](repeating: 0, count: w * h)
        let c = CGContext(
            data: &px, width: w, height: h, bitsPerComponent: 8, bytesPerRow: w,
            space: CGColorSpaceCreateDeviceGray(), bitmapInfo: CGImageAlphaInfo.none.rawValue
        )!
        c.draw(XCUIScreen.main.screenshot().image.cgImage!, in: CGRect(x: 0, y: 0, width: w, height: h))
        return px.map(Int.init)
    }

    private func differ(_ a: [Int], _ b: [Int]) -> Double {
        Double(zip(a, b).map { abs($0 - $1) }.reduce(0, +)) / Double(a.count)
    }

    /// a game that was played before opens with the daily gifts; on the welcome window this tap hits nothing
    private func closeToday() { tap(inMenu((480, 504), grows: 1.03)) }

    /// opens every window from the title and closes it again with its own button
    func testTour() {
        XCUIDevice.shared.orientation = .landscapeLeft
        app.launch()
        wait(14)
        shot("01-start")
        closeToday()
        tap(inMenu((696, 374), grows: welcome))
        shot("02-skipped")
        let before = small()

        for w in windows {
            tap(inMenu(w.open, grows: title))
            shot(w.name)
            let opened = differ(small(), before)
            XCTAssertGreaterThan(opened, 6, "\(w.name) did not open")

            tap(w.name.hasSuffix("tutorial") ? inBar(w.close) : inMenu(w.close, grows: w.grows))
            let closed = differ(small(), before)
            print("TOUR \(w.name) opened \(Int(opened)) closed \(Int(closed))")
            if closed > 6 {
                shot(w.name + "-not-closed")
                XCTFail("\(w.name) did not close: \(closed)")
            }
        }
    }

    /// starts the game, looks at the map, cooks, leaves the app and comes back
    func testPlay() {
        continueAfterFailure = false
        XCUIDevice.shared.orientation = .landscapeLeft
        app.launch()
        wait(2)
        shot("1-loading")
        wait(12)
        shot("2-welcome")
        closeToday()
        tap(inMenu((696, 374), grows: welcome))
        shot("3-after-skip")

        tap(inMenu((646, 218), grows: title), wait: 2)
        shot("5-map")
        at(480, 300).press(forDuration: 0.05, thenDragTo: at(300, 260))
        wait(1)
        shot("6-map-moved")
        // the BACK button of the map sits lower on a squarer screen
        tap(94, 500 + room)
        shot("7-title")

        tap(inMenu((750, 118), grows: title), wait: 6)
        shot("8-play")
        for x in [70.0, 185, 305, 420] { tap(inKitchen((x, 430)), wait: 0.2) }
        tap(inKitchen((56, 360)), wait: 0.2)
        tap(inKitchen((124, 360)), wait: 0.2)
        wait(4)
        shot("9-cooking")

        XCUIDevice.shared.press(.home)
        wait(2)
        app.activate()
        wait(2)
        shot("10-came-back")
        app.terminate()
        app.launch()
        wait(10)
        shot("11-opened-again")
    }
}
