import SwiftUI
import SharedLogic

@main
struct iOSApp: App {
    init() {
        IosDependencies.shared.start()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
