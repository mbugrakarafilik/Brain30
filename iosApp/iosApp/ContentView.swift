import SwiftUI
import SharedLogic

struct ContentView: View {
    @StateObject private var viewModel = AppViewModel()
    @State private var activeGameDay: DaySummary? = nil
    @State private var currentGameType: GameType = .speedMath

    var body: some View {
        Group {
            if viewModel.isOnboardingCompleted {
                if let day = activeGameDay {
                    switch currentGameType {
                    case .speedMath:
                        SpeedMathView(
                            dayNumber: Int(day.dayNumber),
                            onGameFinished: { score, correct in
                                viewModel.markGameCompleted(dayNumber: Int(day.dayNumber), gameType: .speedMath)
                                currentGameType = .squareFill
                            },
                            onBackClick: {
                                activeGameDay = nil
                                currentGameType = .speedMath
                            }
                        )
                    case .squareFill:
                        SquareFillView(
                            dayNumber: Int(day.dayNumber),
                            onGameFinished: { score, lines in
                                viewModel.markGameCompleted(dayNumber: Int(day.dayNumber), gameType: .squareFill)
                                currentGameType = .wordRush
                            },
                            onBackClick: {
                                activeGameDay = nil
                                currentGameType = .speedMath
                            }
                        )
                    case .wordRush:
                        WordRushView(
                            dayNumber: Int(day.dayNumber),
                            onGameFinished: { score, words in
                                viewModel.markGameCompleted(dayNumber: Int(day.dayNumber), gameType: .wordRush)
                                currentGameType = .pairMatch
                            },
                            onBackClick: {
                                activeGameDay = nil
                                currentGameType = .speedMath
                            }
                        )
                    case .pairMatch:
                        PairMatchView(
                            dayNumber: Int(day.dayNumber),
                            onGameFinished: { score, pairs in
                                viewModel.markGameCompleted(dayNumber: Int(day.dayNumber), gameType: .pairMatch)
                                activeGameDay = nil
                                currentGameType = .speedMath
                            },
                            onBackClick: {
                                activeGameDay = nil
                                currentGameType = .speedMath
                            }
                        )
                    default:
                        EmptyView().onAppear {
                            activeGameDay = nil
                            currentGameType = .speedMath
                        }
                    }
                } else {
                    DashboardView(
                        viewModel: viewModel,
                        onStartDayClick: { day in
                            activeGameDay = day
                            currentGameType = .speedMath
                        }
                    )
                }
            } else {
                OnboardingView(viewModel: viewModel)
            }
        }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
