import NeonBitesKit
import UIKit

@main
final class AppDelegate: UIResponder, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        configurationForConnecting session: UISceneSession,
        options: UIScene.ConnectionOptions
    ) -> UISceneConfiguration {
        let c = UISceneConfiguration(name: nil, sessionRole: session.role)
        c.delegateClass = SceneDelegate.self
        return c
    }
}

final class SceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options: UIScene.ConnectionOptions) {
        guard let scene = scene as? UIWindowScene else { return }
        let w = UIWindow(windowScene: scene)
        w.rootViewController = GameScreen()
        w.makeKeyAndVisible()
        window = w
    }

    func sceneDidBecomeActive(_ scene: UIScene) { NeonBites.shared.resume() }
    func sceneWillResignActive(_ scene: UIScene) { NeonBites.shared.pause() }
}

/// The one screen of the app. The game itself is the Kotlin code in ../apple and ../shared.
final class GameScreen: UIViewController {
    override func loadView() {
        view = UIView()
        view.backgroundColor = .black
        let g = NeonBites.shared.view
        g.frame = view.bounds
        g.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(g)
    }

    // dragging food near the edge does not leave the game
    override var preferredScreenEdgesDeferringSystemGestures: UIRectEdge { .all }
    override var prefersStatusBarHidden: Bool { true }
    override var prefersHomeIndicatorAutoHidden: Bool { true }
    override var supportedInterfaceOrientations: UIInterfaceOrientationMask { .landscape }
}
