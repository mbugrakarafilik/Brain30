import SwiftUI
import SharedLogic

/// Ortak Brain30Store'u SwiftUI'a bağlar; uygulama mantığı store'dadır.
class AppViewModel: ObservableObject {
    // DataStore dosyası süreç boyunca yalnızca bir kez açılabilir.
    private static let sharedStore = Brain30Store_iosKt.createIosStore()

    let store: Brain30Store = AppViewModel.sharedStore

    @Published private(set) var isLoading: Bool = true
    @Published private(set) var playerName: String = ""
    @Published private(set) var slogan: String = ""
    @Published private(set) var isOnboardingCompleted: Bool = false
    @Published private(set) var totalScore: Int = 0
    @Published private(set) var seasonState: SeasonState? = nil
    @Published private(set) var play: PlayState? = nil

    private var subscription: StoreSubscription? = nil

    init() {
        subscription = store.watch { [weak self] state in
            self?.apply(state)
        }
    }

    deinit {
        subscription?.cancel()
    }

    func savePlayerName(_ name: String) {
        store.savePlayerName(name: name)
    }

    func updateProfile(name: String, slogan: String) {
        store.updateProfile(name: name, slogan: slogan)
    }

    private func apply(_ state: AppState) {
        isLoading = state.isLoading
        playerName = state.profile.name
        slogan = state.profile.slogan
        isOnboardingCompleted = state.profile.isOnboardingCompleted
        totalScore = Int(state.profile.totalScore)
        seasonState = state.season
        play = state.play
    }
}
