import SwiftUI
import SharedLogic

struct ProfileView: View {
    let onCloseClick: () -> Void

    @StateObject private var holder = ViewModelHolder(IosDependencies.shared.profileViewModel())
    @State private var state: ProfileUiState? = nil
    @State private var isFormFilled: Bool = false
    @State private var nameInput: String = ""
    @State private var sloganInput: String = ""

    var body: some View {
        ZStack {
            Color(red: 0.07, green: 0.08, blue: 0.13)
                .ignoresSafeArea()

            VStack(spacing: 0) {
                // Top Header
                HStack {
                    Button(action: onCloseClick) {
                        Text("✕ Kapat")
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

                    Text("👤 Oyuncu Profilim")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.white)

                    Spacer()
                    Spacer().frame(width: 60)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 14)
                .background(Color(red: 0.12, green: 0.13, blue: 0.21))

                ScrollView {
                    VStack(spacing: 20) {
                        // Avatar Circle
                        ZStack {
                            Circle()
                                .fill(Color(red: 0.48, green: 0.30, blue: 1.0).opacity(0.3))
                                .frame(width: 90, height: 90)

                            Text(String((nameInput.isEmpty ? (state?.playerName ?? "") : nameInput).prefix(1)).uppercased())
                                .font(.system(size: 42, weight: .black))
                                .foregroundColor(.white)
                        }
                        .padding(.top, 16)

                        VStack(spacing: 4) {
                            Text(nameInput.isEmpty ? "İsimsiz Şampiyon" : nameInput)
                                .font(.system(size: 22, weight: .bold))
                                .foregroundColor(.white)

                            Text(sloganInput.isEmpty ? (state?.slogan ?? "") : sloganInput)
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))
                        }

                        // Stats Card
                        HStack(spacing: 20) {
                            if let state = state, let season = state.season {
                                profileStatItem(label: "Toplam Skor", value: "⭐ \(state.totalScore)")
                                profileStatItem(label: "Tamamlanan", value: "📅 \(season.completedDaysCount)/\(season.totalDaysInMonth) Gün")
                                profileStatItem(label: "Seri", value: "🔥 \(max(1, season.completedDaysCount)) Gün")
                            }
                        }
                        .padding(20)
                        .frame(maxWidth: .infinity)
                        .background(Color(red: 0.12, green: 0.13, blue: 0.21))
                        .cornerRadius(20)

                        // Editable Profile Form
                        VStack(alignment: .leading, spacing: 16) {
                            Text("Profil Bilgilerini Düzenle")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(.white)

                            VStack(alignment: .leading, spacing: 6) {
                                Text("Oyuncu Adı")
                                    .font(.system(size: 13))
                                    .foregroundColor(.white.opacity(0.7))

                                TextField("Adını gir...", text: edited($nameInput))
                                    .padding()
                                    .background(Color.white.opacity(0.1))
                                    .cornerRadius(12)
                                    .foregroundColor(.white)
                            }

                            VStack(alignment: .leading, spacing: 6) {
                                Text("Unvan / Slogan")
                                    .font(.system(size: 13))
                                    .foregroundColor(.white.opacity(0.7))

                                TextField("Motto veya unvanını gir...", text: edited($sloganInput))
                                    .padding()
                                    .background(Color.white.opacity(0.1))
                                    .cornerRadius(12)
                                    .foregroundColor(.white)
                            }

                            if state?.formStatus == .saved {
                                Text("✅ Profil güncellendi!")
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(Color.green)
                            } else if state?.formStatus == .nameMissing {
                                Text("Lütfen adını gir")
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(.red)
                            }

                            Button(action: saveProfile) {
                                Text("💾 Profili Kaydet")
                                    .font(.system(size: 16, weight: .bold))
                                    .foregroundColor(.white)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 50)
                                    .background(Color(red: 0.48, green: 0.30, blue: 1.0))
                                    .cornerRadius(14)
                            }
                        }
                        .padding(20)
                        .background(Color(red: 0.12, green: 0.13, blue: 0.21))
                        .cornerRadius(20)
                    }
                    .padding(20)
                }
            }
        }
        .task {
            for await newState in holder.viewModel.state {
                state = newState
                // Form yalnızca ilk yüklemede doldurulur; sonrası kullanıcının yazdığıdır.
                if !isFormFilled && newState.season != nil {
                    nameInput = newState.playerName
                    sloganInput = newState.slogan
                    isFormFilled = true
                }
            }
        }
    }

    private func saveProfile() {
        holder.viewModel.save(name: nameInput, slogan: sloganInput)
    }

    /// Yalnızca kullanıcı yazdığında çalışır; formu kodla doldurmak düzenleme sayılmaz.
    private func edited(_ text: Binding<String>) -> Binding<String> {
        Binding(
            get: { text.wrappedValue },
            set: { newValue in
                guard newValue != text.wrappedValue else { return }
                text.wrappedValue = newValue
                holder.viewModel.onFormEdited()
            }
        )
    }

    private func profileStatItem(label: String, value: String) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))
            Text(label)
                .font(.system(size: 11))
                .foregroundColor(.white.opacity(0.6))
        }
    }
}
