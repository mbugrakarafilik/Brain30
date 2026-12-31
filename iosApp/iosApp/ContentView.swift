import SwiftUI
import SharedLogic

struct ContentView: View {
    @StateObject private var viewModel = AppViewModel()
    @State private var isProfileOpen: Bool = false

    var body: some View {
        Group {
            if viewModel.isLoading {
                ProgressView()
            } else if !viewModel.isOnboardingCompleted {
                OnboardingView(viewModel: viewModel)
            } else if let play = viewModel.play {
                GameView(play: play, store: viewModel.store)
            } else if isProfileOpen {
                ProfileView(
                    viewModel: viewModel,
                    onCloseClick: { isProfileOpen = false }
                )
            } else {
                DashboardView(
                    viewModel: viewModel,
                    onStartDayClick: { day in
                        viewModel.store.openDay(dayNumber: day.dayNumber)
                    },
                    onProfileClick: { isProfileOpen = true }
                )
            }
        }
    }
}

private struct GameView: View {
    let play: PlayState
    let store: Brain30Store

    var body: some View {
        if let game = play.speedMath {
            SpeedMathView(
                state: game,
                onOptionClick: { store.submitAnswer(answer: $0) },
                onContinue: { store.continueToNextGame() },
                onBackClick: { store.closeDay() }
            )
        } else if let game = play.squareFill {
            SquareFillView(
                state: game,
                onCellClick: { row, col in store.selectCell(row: Int32(row), col: Int32(col)) },
                onKeyPress: { store.inputLetter(letter: String($0)) },
                onDeletePress: { store.deleteLetter() },
                onContinue: { store.continueToNextGame() },
                onBackClick: { store.closeDay() }
            )
        } else if let game = play.wordRush {
            WordRushView(
                state: game,
                onLetterSelect: { store.pickTile(tileId: $0.id) },
                onLetterRemove: { store.returnTile(tileId: $0.id) },
                onShuffle: { store.shuffleTiles() },
                onClear: { store.clearTiles() },
                onContinue: { store.continueToNextGame() },
                onBackClick: { store.closeDay() }
            )
        } else if let game = play.pairMatch {
            PairMatchView(
                state: game,
                onCardClick: { store.flipCard(cardId: $0) },
                onContinue: { store.continueToNextGame() },
                onBackClick: { store.closeDay() }
            )
        }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
