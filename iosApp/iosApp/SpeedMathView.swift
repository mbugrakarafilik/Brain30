import SwiftUI
import SharedLogic

struct SpeedMathView: View {
    let state: SpeedMathState
    let onOptionClick: (Int32) -> Void
    let onContinue: () -> Void
    let onBackClick: () -> Void

    var body: some View {
        ZStack {
            Color(red: 0.07, green: 0.08, blue: 0.13)
                .ignoresSafeArea()

            if state.status == .finished {
                SpeedMathResultView(state: state, onContinue: onContinue)
            } else {
                SpeedMathPlayingView(
                    state: state,
                    onOptionClick: onOptionClick,
                    onBackClick: onBackClick
                )
            }
        }
    }
}

struct SpeedMathPlayingView: View {
    let state: SpeedMathState
    let onOptionClick: (Int32) -> Void
    let onBackClick: () -> Void

    var progress: Double {
        guard state.totalQuestions > 0 else { return 0 }
        return Double(state.currentQuestionIndex + 1) / Double(state.totalQuestions)
    }

    var body: some View {
        VStack(spacing: 20) {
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
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(Color(red: 0.48, green: 0.30, blue: 1.0))
                    .cornerRadius(12)

                Spacer()

                let mins = state.timeElapsedSeconds / 60
                let secs = state.timeElapsedSeconds % 60
                Text(String(format: "⏱️ %02d:%02d", mins, secs))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(Color.white.opacity(0.1))
                    .cornerRadius(12)
            }

            // Question progress
            HStack {
                Text("Soru \(state.currentQuestionIndex + 1) / \(state.totalQuestions)")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white.opacity(0.7))

                Spacer()

                Text("🧮 SpeedMath")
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

            Spacer()

            // Question Card
            if let currentQ = state.currentQuestion {
                VStack {
                    Text(currentQ.questionText)
                        .font(.system(size: 38, weight: .black))
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)
                }
                .frame(maxWidth: .infinity)
                .frame(height: 180)
                .background(Color(red: 0.12, green: 0.13, blue: 0.21))
                .cornerRadius(24)

                Spacer()

                // Options (2x2 Grid)
                let options = currentQ.options
                VStack(spacing: 14) {
                    HStack(spacing: 14) {
                        if options.count > 0 { optionButton(option: options[0].int32Value) }
                        if options.count > 1 { optionButton(option: options[1].int32Value) }
                    }
                    HStack(spacing: 14) {
                        if options.count > 2 { optionButton(option: options[2].int32Value) }
                        if options.count > 3 { optionButton(option: options[3].int32Value) }
                    }
                }
            }

            Spacer()
        }
        .padding(20)
    }

    private func optionButton(option: Int32) -> some View {
        Button(action: { onOptionClick(option) }) {
            Text("\(option)")
                .font(.system(size: 24, weight: .bold))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 64)
                .background(Color(red: 0.48, green: 0.30, blue: 1.0))
                .cornerRadius(16)
        }
    }
}

struct SpeedMathResultView: View {
    let state: SpeedMathState
    let onContinue: () -> Void

    var body: some View {
        VStack(spacing: 24) {
            Text("🎉 Harika!")
                .font(.system(size: 30, weight: .black))
                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))

            Text("SpeedMath Oyunu Tamamlandı")
                .font(.system(size: 16))
                .foregroundColor(.white.opacity(0.7))

            HStack(spacing: 20) {
                statItem(label: "Skor", value: "\(state.score)")
                statItem(label: "Doğru", value: "\(state.correctCount) / \(state.totalQuestions)")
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
