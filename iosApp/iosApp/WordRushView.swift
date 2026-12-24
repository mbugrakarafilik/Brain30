import SwiftUI
import SharedLogic

struct WordRushView: View {
    let dayNumber: Int
    let onGameFinished: (Int32, Int32) -> Void
    let onBackClick: () -> Void

    @StateObject private var engineWrapper = WordRushEngineWrapper()

    var body: some View {
        ZStack {
            Color(red: 0.07, green: 0.08, blue: 0.13)
                .ignoresSafeArea()

            if engineWrapper.state.status == .finished {
                WordRushResultView(
                    state: engineWrapper.state,
                    onContinue: {
                        onGameFinished(engineWrapper.state.score, engineWrapper.state.correctWordsCount)
                    }
                )
            } else {
                WordRushPlayingView(
                    state: engineWrapper.state,
                    onLetterSelect: { tile in
                        engineWrapper.selectAvailableLetter(tile: tile)
                    },
                    onLetterRemove: { tile in
                        engineWrapper.removeSelectedLetter(tile: tile)
                    },
                    onShuffle: {
                        engineWrapper.shuffleAvailableLetters()
                    },
                    onClear: {
                        engineWrapper.clearSelectedLetters()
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

class WordRushEngineWrapper: ObservableObject {
    private let engine = WordRushEngine(random: Random.Default())
    private var timer: Timer? = nil

    @Published var state: WordRushState = WordRushState(
        words: [],
        currentWordIndex: 0,
        availableLetters: [],
        selectedLetters: [],
        score: 0,
        correctWordsCount: 0,
        totalWords: 5,
        timeElapsedSeconds: 0,
        status: WordRushStatus.idle,
        isWrongAttempt: false
    )

    func startNewGame() {
        self.state = engine.startNewGame(count: 5)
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

    func selectAvailableLetter(tile: LetterTile) {
        self.state = engine.selectAvailableLetter(tile: tile)
    }

    func removeSelectedLetter(tile: LetterTile) {
        self.state = engine.removeSelectedLetter(tile: tile)
    }

    func shuffleAvailableLetters() {
        self.state = engine.shuffleAvailableLetters()
    }

    func clearSelectedLetters() {
        self.state = engine.clearSelectedLetters()
    }

    deinit {
        timer?.invalidate()
    }
}

struct WordRushPlayingView: View {
    let state: WordRushState
    let onLetterSelect: (LetterTile) -> Void
    let onLetterRemove: (LetterTile) -> Void
    let onShuffle: () -> Void
    let onClear: () -> Void
    let onBackClick: () -> Void

    var targetLength: Int {
        Int(state.currentItem?.targetWord.count ?? 5)
    }

    var progress: Double {
        guard state.totalWords > 0 else { return 0 }
        return Double(state.currentWordIndex + 1) / Double(state.totalWords)
    }

    var tileSize: CGFloat {
        if targetLength <= 5 { return 50 }
        else if targetLength == 6 { return 42 }
        else if targetLength == 7 { return 36 }
        else { return 32 }
    }

    var fontSize: CGFloat {
        if targetLength <= 5 { return 22 }
        else if targetLength == 6 { return 18 }
        else { return 15 }
    }

    var tileSpacing: CGFloat {
        if targetLength <= 5 { return 8 }
        else if targetLength <= 7 { return 5 }
        else { return 3 }
    }

    var body: some View {
        VStack(spacing: 16) {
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

            // Progress
            HStack {
                Text("Kelime \(state.currentWordIndex + 1) / \(state.totalWords)")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white.opacity(0.7))

                Spacer()

                Text("🔤 WordRush")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))
            }

            GeometryReader { geometry in
                ZStack(alignment: .leading) {
                    RoundedRectangle(cornerRadius: 4)
                        .fill(Color.white.opacity(0.2))
                        .frame(height: 8)

                    RoundedRectangle(cornerRadius: 4)
                        .fill(Color(red: 0.48, green: 0.30, blue: 1.0))
                        .frame(width: geometry.size.width * CGFloat(progress), height: 8)
                }
            }
            .frame(height: 8)

            Spacer().frame(height: 10)

            // Category Hint Banner
            if let item = state.currentItem {
                Text("💡 Kategori: \(item.hintCategory)")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 12)
                    .frame(maxWidth: .infinity)
                    .background(Color.orange.opacity(0.3))
                    .cornerRadius(14)
            }

            Spacer()

            // Answer Slots
            HStack(spacing: tileSpacing) {
                ForEach(0..<targetLength, id: \.self) { i in
                    let tile = i < state.selectedLetters.count ? state.selectedLetters[i] : nil
                    let isWrong = state.isWrongAttempt

                    ZStack {
                        RoundedRectangle(cornerRadius: 10)
                            .fill(isWrong ? Color.red.opacity(0.7) : (tile != nil ? Color(red: 0.48, green: 0.30, blue: 1.0) : Color.white.opacity(0.1)))

                        RoundedRectangle(cornerRadius: 10)
                            .stroke(isWrong ? Color.red : (tile != nil ? Color(red: 0.48, green: 0.30, blue: 1.0) : Color.white.opacity(0.2)), lineWidth: 2)

                        if let charVal = tile?.char {
                            Text(String(UnicodeScalar(UInt8(charVal.value))!))
                                .font(.system(size: fontSize, weight: .black))
                                .foregroundColor(.white)
                        }
                    }
                    .frame(width: tileSize, height: tileSize)
                    .onTapGesture {
                        if let t = tile {
                            onLetterRemove(t)
                        }
                    }
                }
            }

            Spacer()

            // Available Scrambled Letter Tiles Pool
            Text("Harflere dokunarak kelimeyi oluştur:")
                .font(.system(size: 13))
                .foregroundColor(.white.opacity(0.6))

            HStack(spacing: tileSpacing) {
                ForEach(state.availableLetters, id: \.id) { tile in
                    ZStack {
                        RoundedRectangle(cornerRadius: 12)
                            .fill(Color(red: 0.12, green: 0.13, blue: 0.21))

                        RoundedRectangle(cornerRadius: 12)
                            .stroke(Color(red: 0.48, green: 0.30, blue: 1.0), lineWidth: 2)

                        Text(String(UnicodeScalar(UInt8(tile.char.value))!))
                            .font(.system(size: fontSize, weight: .bold))
                            .foregroundColor(.white)
                    }
                    .frame(width: tileSize, height: tileSize)
                    .onTapGesture {
                        onLetterSelect(tile)
                    }
                }
            }

            Spacer()

            // Action Buttons
            HStack(spacing: 16) {
                Button(action: onShuffle) {
                    Text("🔀 Karıştır")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.white)
                        .padding(.horizontal, 20)
                        .padding(.vertical, 12)
                        .overlay(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(Color.white.opacity(0.3), lineWidth: 1)
                        )
                }

                Button(action: onClear) {
                    Text("🗑️ Temizle")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.white)
                        .padding(.horizontal, 20)
                        .padding(.vertical, 12)
                        .background(Color.white.opacity(0.15))
                        .cornerRadius(12)
                }
            }

            Spacer()
        }
        .padding(16)
    }
}

struct WordRushResultView: View {
    let state: WordRushState
    let onContinue: () -> Void

    var body: some View {
        VStack(spacing: 24) {
            Text("🎉 Süper!")
                .font(.system(size: 30, weight: .black))
                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))

            Text("WordRush Oyunu Tamamlandı")
                .font(.system(size: 16))
                .foregroundColor(.white.opacity(0.7))

            HStack(spacing: 20) {
                statItem(label: "Skor", value: "\(state.score)")
                statItem(label: "Kelime", value: "\(state.correctWordsCount) / \(state.totalWords)")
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
