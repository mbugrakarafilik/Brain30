import SwiftUI
import SharedLogic

struct OnboardingView: View {
    @StateObject private var holder = ViewModelHolder(IosDependencies.shared.onboardingViewModel())
    @State private var nameInput: String = ""
    @State private var showNameError: Bool = false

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
                            if showNameError {
                                holder.viewModel.onNameEdited()
                            }
                        }

                    if showNameError {
                        Text("Lütfen adını gir")
                            .font(.system(size: 13))
                            .foregroundColor(.red)
                    }

                    Button(action: { holder.viewModel.submit(name: nameInput) }) {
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
        .task {
            for await state in holder.viewModel.state {
                showNameError = state.showNameError
            }
        }
    }
}
