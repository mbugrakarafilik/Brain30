import SwiftUI
import SharedLogic

/// Bir günün 4 oyununu sırayla gösterir.
struct DayPlayView: View {
    let onClose: () -> Void

    @StateObject private var holder: ViewModelHolder<DayPlayViewModel>
    @State private var play: PlayState? = nil

    init(seasonKey: String, dayNumber: Int32, onClose: @escaping () -> Void) {
        self.onClose = onClose
        _holder = StateObject(
            wrappedValue: ViewModelHolder(
                IosDependencies.shared.dayPlayViewModel(seasonKey: seasonKey, dayNumber: dayNumber)
            )
        )
    }

    var body: some View {
        Group {
            if let play = play {
                game(play, viewModel: holder.viewModel)
            } else {
                ProgressView()
            }
        }
        .task {
            for await state in holder.viewModel.state {
                if state.isClosed {
                    onClose()
                } else {
                    play = state.play
                }
            }
        }
    }

    @ViewBuilder
    private func game(_ play: PlayState, viewModel: DayPlayViewModel) -> some View {
        if let game = play.speedMath {
            SpeedMathView(
                state: game,
                onOptionClick: { viewModel.submitAnswer(answer: $0) },
                onContinue: { viewModel.continueToNextGame() },
                onBackClick: onClose
            )
        } else if let game = play.squareFill {
            SquareFillView(
                state: game,
                onCellClick: { row, col in viewModel.selectCell(row: Int32(row), col: Int32(col)) },
                onKeyPress: { viewModel.inputLetter(letter: String($0)) },
                onDeletePress: { viewModel.deleteLetter() },
                onContinue: { viewModel.continueToNextGame() },
                onBackClick: onClose
            )
        } else if let game = play.wordRush {
            WordRushView(
                state: game,
                onLetterSelect: { viewModel.pickTile(tileId: $0.id) },
                onLetterRemove: { viewModel.returnTile(tileId: $0.id) },
                onShuffle: { viewModel.shuffleTiles() },
                onClear: { viewModel.clearTiles() },
                onContinue: { viewModel.continueToNextGame() },
                onBackClick: onClose
            )
        } else if let game = play.pairMatch {
            PairMatchView(
                state: game,
                onCardClick: { viewModel.flipCard(cardId: $0) },
                onContinue: { viewModel.continueToNextGame() },
                onBackClick: onClose
            )
        }
    }
}
