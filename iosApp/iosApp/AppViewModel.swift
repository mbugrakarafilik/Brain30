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
        if games.count >= 4 {
            let daysKey = "completed_days_\(seasonKey)"
            var completedDays = UserDefaults.standard.array(forKey: daysKey) as? [Int] ?? []
            if !completedDays.contains(dayNumber) {
                completedDays.append(dayNumber)
                UserDefaults.standard.set(completedDays, forKey: daysKey)
            }
        }
        refreshSeasonState()
    }

    func refreshSeasonState() {
        let today = SeasonEngine.shared.getCurrentToday()
        let seasonKey = SeasonEngine.shared.getSeasonKey(year: today.year, monthNumber: today.monthNumber)

        let completedDaysArray = UserDefaults.standard.array(forKey: "completed_days_\(seasonKey)") as? [Int] ?? []
        let completedDayStrings = completedDaysArray.map { String($0) }

        var gamesMap: [String: [String]] = [:]
        for dayNum in 1...31 {
            let key = "games_\(seasonKey)_day_\(dayNum)"
            if let games = UserDefaults.standard.stringArray(forKey: key), !games.isEmpty {
                gamesMap[String(dayNum)] = games
            }
        }

        self.seasonState = SeasonEngine.shared.generateSeasonStateFromStrings(
            today: today,
            completedDays: completedDayStrings,
            completedGamesByDay: gamesMap
        )
    }
}
