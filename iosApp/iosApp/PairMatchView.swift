import SwiftUI
import SharedLogic

struct PairMatchView: View {
    let state: PairMatchState
    let onCardClick: (Int32) -> Void
    let onContinue: () -> Void
    let onBackClick: () -> Void

    var body: some View {
        ZStack {
            Color(red: 0.07, green: 0.08, blue: 0.13)
                .ignoresSafeArea()

            if state.status == .finished {
                PairMatchResultView(state: state, onContinue: onContinue)
            } else {
                PairMatchPlayingView(
                    state: state,
                    onCardClick: onCardClick,
                    onBackClick: onBackClick
                )
            }
        }
    }
}

struct PairMatchPlayingView: View {
    let state: PairMatchState
    let onCardClick: (Int32) -> Void
    let onBackClick: () -> Void

    var progress: Double {
        guard state.totalPairs > 0 else { return 0 }
        return Double(state.matchedPairsCount) / Double(state.totalPairs)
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

            // Progress & Moves
            HStack {
                Text("Eşleşme \(state.matchedPairsCount) / \(state.totalPairs) | Hamle: \(state.movesCount)")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white.opacity(0.7))

                Spacer()

                Text("🎴 PairMatch")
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

            Text("Kartlara dokunarak eşini bul!")
                .font(.system(size: 13))
                .foregroundColor(.white.opacity(0.6))

            Spacer()

            // 4x4 Grid Cards
            VStack(spacing: 10) {
                ForEach(0..<4, id: \.self) { r in
                    HStack(spacing: 10) {
                        ForEach(0..<4, id: \.self) { c in
                            let index = r * 4 + c
                            if index < state.cards.count {
                                let card = state.cards[index]
                                MemoryCardView(card: card)
                                    .onTapGesture {
                                        if !card.isFaceUp && !card.isMatched {
                                            onCardClick(card.id)
                                        }
                                    }
                            }
                        }
                    }
                }
            }
            .padding(12)
            .background(Color(red: 0.12, green: 0.13, blue: 0.21))
            .cornerRadius(20)

            Spacer()
        }
        .padding(16)
    }
}

struct MemoryCardView: View {
    let card: CardItem

    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 14)
                .fill(card.isMatched ? Color.green.opacity(0.8) : (card.isFaceUp ? Color(red: 0.48, green: 0.30, blue: 1.0) : Color.white.opacity(0.1)))

            RoundedRectangle(cornerRadius: 14)
                .stroke(card.isMatched ? Color.green : (card.isFaceUp ? Color(red: 0.48, green: 0.30, blue: 1.0) : Color.white.opacity(0.2)), lineWidth: 2)

            if card.isFaceUp || card.isMatched {
                Text(card.emoji)
                    .font(.system(size: 28))
            } else {
                Text("🧠")
                    .font(.system(size: 22))
                    .foregroundColor(.white.opacity(0.4))
            }
        }
        .aspectRatio(1, contentMode: .fit)
    }
}

struct PairMatchResultView: View {
    let state: PairMatchState
    let onContinue: () -> Void

    var body: some View {
        VStack(spacing: 24) {
            Text("🏆 Mükemmel!")
                .font(.system(size: 30, weight: .black))
                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))

            Text("Günün Tüm Antrenmanları Tamamlandı!")
                .font(.system(size: 16, weight: .semibold))
                .foregroundColor(.white.opacity(0.8))

            HStack(spacing: 20) {
                statItem(label: "Skor", value: "\(state.score)")
                statItem(label: "Hamle", value: "\(state.movesCount)")
                let mins = state.timeElapsedSeconds / 60
                let secs = state.timeElapsedSeconds % 60
                statItem(label: "Süre", value: String(format: "%02d:%02d", mins, secs))
            }
            .padding(.vertical, 16)

            Button(action: onContinue) {
                Text("Dashboard'a Dön 🏆")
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
