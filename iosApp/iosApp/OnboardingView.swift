import SwiftUI

struct OnboardingView: View {
    @ObservedObject var viewModel: AppViewModel
    @State private var nameInput: String = ""
    @State private var errorMessage: String? = nil

    var body: some View {
        ZStack {
            Color(red: 0.07, green: 0.08, blue: 0.13)
                .ignoresSafeArea()

            VStack(spacing: 24) {
                VStack(spacing: 8) {
                    Text("🧠 BRAIN30")
                        .font(.system(size: 34, weight: .black))
                        .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))

                    Text("Günlük Zihin Oyunları & Bulmaca")
                        .font(.system(size: 16, weight: .medium))
                        .foregroundColor(.white.opacity(0.7))
                        .multilineTextAlignment(.center)
                }

                VStack(spacing: 20) {
                    Text("Şampiyon, adın ne?")
                        .font(.system(size: 20, weight: .bold))
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)

                    TextField("Adını yaz...", text: $nameInput)
                        .padding()
                        .background(Color.white.opacity(0.1))
                        .cornerRadius(12)
                        .foregroundColor(.white)
                        .accentColor(.purple)
                        .onChange(of: nameInput) { _ in
                            if errorMessage != null {
                                errorMessage = nil
                            }
                        }

                    if let error = errorMessage {
                        Text(error)
                            .font(.system(size: 13))
                            .foregroundColor(.red)
                    }

                    Button(action: submitName) {
                        Text("Antrenmana Başla 🚀")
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
                .shadow(radius: 10)
            }
            .padding(24)
        }
    }

    private func submitName() {
        let trimmed = nameInput.trimmingCharacters(in: .whitespacesAndNewlines)
        if !trimmed.isEmpty {
            viewModel.savePlayerName(trimmed)
        } else {
            errorMessage = "Lütfen adını gir"
        }
    }
}
