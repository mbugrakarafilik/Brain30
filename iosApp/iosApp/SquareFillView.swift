import SwiftUI
import SharedLogic

struct SquareFillView: View {
    let dayNumber: Int
    let onGameFinished: (Int32, Int32) -> Void
    let onBackClick: () -> Void

    @StateObject private var engineWrapper = SquareFillEngineWrapper()

    var body: some View {
        ZStack {
            Color(red: 0.07, green: 0.08, blue: 0.13)
                .ignoresSafeArea()

            if engineWrapper.state.status == .finished {
                SquareFillResultView(
                    state: engineWrapper.state,
                    onContinue: {
                        onGameFinished(engineWrapper.state.score, engineWrapper.state.totalWords)
                    }
                )
            } else {
                SquareFillPlayingView(
                    state: engineWrapper.state,
                    onCellClick: { r, c in
                        engineWrapper.selectCell(row: r, col: c)
                    },
                    onKeyPress: { char in
                        engineWrapper.inputLetter(char: char)
                    },
                    onDeletePress: {
                        engineWrapper.deleteLetter()
                    },
                    onBackClick: onBackClick
                )
            }
        }
        .onAppear {
            engineWrapper.startNewGame()
        }
    }
}

class SquareFillEngineWrapper: ObservableObject {
    private let engine = SquareFillEngine(random: Random.Default())
    private var timer: Timer? = nil

    @Published var state: SquareFillState = SquareFillState(
        rows: 8,
        cols: 8,
        grid: [],
        words: [],
        completedWordIds: [],
        selectedRow: nil,
        selectedCol: nil,
        activeWordId: nil,
        activeTypingIsHorizontal: true,
        activeClue: nil,
        totalWords: 6,
        score: 0,
        timeElapsedSeconds: 0,
        status: SquareFillStatus.idle
    )

    func startNewGame() {
        self.state = engine.startNewGame()
        startTimer()
    }

    private func startTimer() {
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            guard let self = self else { return }
            if self.state.status == .playing {
                self.state = self.engine.onTickSecond()
            }
        }
    }

    func selectCell(row: Int, col: Int) {
        self.state = engine.selectCell(row: Int32(row), col: Int32(col))
    }

    func inputLetter(char: Character) {
        if let asciiVal = char.utf8.first {
            let kotlinChar = KotlinChar(value: UInt16(asciiVal))
            self.state = engine.inputLetter(char: kotlinChar)
            if self.state.status == .finished {
                timer?.invalidate()
            }
        }
    }

    func deleteLetter() {
        self.state = engine.deleteLetter()
    }

    deinit {
        timer?.invalidate()
    }
}

struct SquareFillPlayingView: View {
    let state: SquareFillState
    let onCellClick: (Int, Int) -> Void
    let onKeyPress: (Character) -> Void
    let onDeletePress: () -> Void
    let onBackClick: () -> Void

    var body: some View {
        VStack(spacing: 12) {
            // Header
            HStack {
                Button(action: onBackClick) {
                    Text("✕ Çık")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.white)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 6)
                        .overlay(
                            RoundedRectangle(cornerRadius: 10)
                                .stroke(Color.white.opacity(0.3), lineWidth: 1)
                        )
                }

                Spacer()

                Text("⭐ \(state.score) Puan")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(Color(red: 0.48, green: 0.30, blue: 1.0))
                    .cornerRadius(12)

                Spacer()

                let mins = state.timeElapsedSeconds / 60
                let secs = state.timeElapsedSeconds % 60
                Text(String(format: "⏱️ %02d:%02d", mins, secs))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(Color.white.opacity(0.1))
                    .cornerRadius(12)
            }

            Text("🔲 Mini Kare Bulmaca (6 Kelime)")
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))

            if let clue = state.activeClue {
                Text(clue)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(Color.orange.opacity(0.3))
                    .cornerRadius(12)
            } else {
                Text("Boş karelere dokun ve kelimeleri tamamla!")
                    .font(.system(size: 12))
                    .foregroundColor(.white.opacity(0.6))
            }

            // Crossword Grid 8x8
            VStack(spacing: 4) {
                ForEach(0..<Int(state.rows), id: \.self) { r in
                    HStack(spacing: 4) {
                        ForEach(0..<Int(state.cols), id: \.self) { c in
                            if let cell = (r < state.grid.count && c < (state.grid[r] as? [CrosswordCell])?.count ?? 0) ? ((state.grid[r] as? [CrosswordCell])?[c]) : nil {
                                let isSelected = (state.selectedRow?.intValue == r && state.selectedCol?.intValue == c)
                                CrosswordCellView(cell: cell, isSelected: isSelected)
                                    .onTapGesture {
                                        if cell.isEditable {
                                            onCellClick(r, c)
                                        }
                                    }
                            } else {
                                Color.clear.aspectRatio(1, contentMode: .fit)
                            }
                        }
                    }
                }
            }
            .padding(10)
            .background(Color(red: 0.12, green: 0.13, blue: 0.21))
            .cornerRadius(18)

            Spacer()

            // Turkish Keyboard
            TurkishKeyboardSwiftUI(
                onKeyPress: onKeyPress,
                onDeletePress: onDeletePress
            )
        }
        .padding(12)
    }
}

struct CrosswordCellView: View {
    let cell: CrosswordCell
    let isSelected: Bool

    var body: some View {
        Group {
            if cell.isBlocked {
                Color.clear
                    .aspectRatio(1, contentMode: .fit)
            } else {
                ZStack {
                    RoundedRectangle(cornerRadius: 6)
                        .fill(cell.isCorrectInWord ? Color.green.opacity(0.8) : (cell.isWrongInWord ? Color.red.opacity(0.7) : (cell.isPreFilled ? Color(red: 0.48, green: 0.30, blue: 1.0).opacity(0.4) : (isSelected ? Color.orange.opacity(0.3) : Color.white.opacity(0.1)))))

                    RoundedRectangle(cornerRadius: 6)
                        .stroke(cell.isCorrectInWord ? Color.green : (cell.isWrongInWord ? Color.red : (isSelected ? Color.orange : (cell.isPreFilled ? Color(red: 0.48, green: 0.30, blue: 1.0) : Color.white.opacity(0.2)))), lineWidth: (isSelected || cell.isCorrectInWord || cell.isWrongInWord) ? 2 : 1)

                    if let charStr = cell.displayChar?.description {
                        Text(charStr)
                            .font(.system(size: 16, weight: (cell.isPreFilled || cell.isCorrectInWord) ? .black : .bold))
                            .foregroundColor(.white)
                    }
                }
                .aspectRatio(1, contentMode: .fit)
            }
        }
    }
}

struct TurkishKeyboardSwiftUI: View {
    let onKeyPress: (Character) -> Void
    let onDeletePress: () -> Void

    let row1: [Character] = ["A", "B", "C", "Ç", "D", "E", "F", "G", "Ğ", "H"]
    let row2: [Character] = ["I", "İ", "J", "K", "L", "M", "N", "O", "Ö", "P"]
    let row3: [Character] = ["R", "S", "Ş", "T", "U", "Ü", "V", "Y", "Z"]

    var body: some View {
        VStack(spacing: 6) {
            HStack(spacing: 4) {
                ForEach(row1, id: \.self) { char in
                    keyButton(text: String(char)) { onKeyPress(char) }
                }
            }

            HStack(spacing: 4) {
                ForEach(row2, id: \.self) { char in
                    keyButton(text: String(char)) { onKeyPress(char) }
                }
            }

            HStack(spacing: 4) {
                ForEach(row3, id: \.self) { char in
                    keyButton(text: String(char)) { onKeyPress(char) }
                }

                Button(action: onDeletePress) {
                    Text("⌫")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 40)
                        .background(Color.red.opacity(0.6))
                        .cornerRadius(8)
                }
            }
        }
    }

    private func keyButton(text: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(text)
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 40)
                .background(Color.white.opacity(0.15))
                .cornerRadius(8)
        }
    }
}

struct SquareFillResultView: View {
    let state: SquareFillState
    let onContinue: () -> Void

    var body: some View {
        VStack(spacing: 24) {
            Text("🎉 Mükemmel!")
                .font(.system(size: 30, weight: .black))
                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))

            Text("Mini Kare Bulmaca Tamamlandı")
                .font(.system(size: 16))
                .foregroundColor(.white.opacity(0.7))

            HStack(spacing: 20) {
                statItem(label: "Skor", value: "\(state.score)")
                statItem(label: "Kelime", value: "\(state.totalWords) Kelime")
                let mins = state.timeElapsedSeconds / 60
                let secs = state.timeElapsedSeconds % 60
                statItem(label: "Süre", value: String(format: "%02d:%02d", mins, secs))
            }
            .padding(.vertical, 16)

            Button(action: onContinue) {
                Text("Devam Et ➔")
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 52)
                    .background(Color(red: 0.48, green: 0.30, blue: 1.0))
                    .cornerRadius(14)
            }
        }
        .padding(28)
        .background(Color(red: 0.12, green: 0.13, blue: 0.21))
        .cornerRadius(24)
        .padding(24)
    }

    private func statItem(label: String, value: String) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))
            Text(label)
                .font(.system(size: 12))
                .foregroundColor(.white.opacity(0.6))
        }
    }
}
