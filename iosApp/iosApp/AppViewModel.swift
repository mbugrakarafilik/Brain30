import SwiftUI
import SharedLogic

class AppViewModel: ObservableObject {
    @AppStorage("player_name") var playerName: String = ""
    @AppStorage("onboarding_completed") var isOnboardingCompleted: Bool = false

    @Published var seasonState: SeasonState? = nil

    init() {
        refreshSeasonState()
    }

    func savePlayerName(_ name: String) {
        let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
        if !trimmed.isEmpty {
            self.playerName = trimmed
            self.isOnboardingCompleted = true
            refreshSeasonState()
        }
    }

    func markGameCompleted(dayNumber: Int, gameType: GameType) {
        let today = SeasonEngine.shared.getCurrentToday()
        let seasonKey = SeasonEngine.shared.getSeasonKey(year: today.year, monthNumber: today.monthNumber)
        let key = "games_\(seasonKey)_day_\(dayNumber)"
        var games = UserDefaults.standard.stringArray(forKey: key) ?? []
        if !games.contains(gameType.name) {
            games.append(gameType.name)
            UserDefaults.standard.set(games, forKey: key)
        }
        refreshSeasonState()
    }

    func refreshSeasonState() {
        let today = SeasonEngine.shared.getCurrentToday()
        let seasonKey = SeasonEngine.shared.getSeasonKey(year: today.year, monthNumber: today.monthNumber)

        let completedDaysArray = UserDefaults.standard.array(forKey: "completed_days_\(seasonKey)") as? [Int] ?? []
        let completedDaysSet = Set(completedDaysArray.map { KotlinInt(value: Int32($0)) })

        self.seasonState = SeasonEngine.shared.generateSeasonState(
            today: today,
            completedDays: completedDaysSet,
            completedDayGamesMap: [:]
        )
    }
}
