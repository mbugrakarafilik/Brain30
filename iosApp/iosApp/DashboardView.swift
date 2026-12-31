import SwiftUI
import SharedLogic

struct DashboardView: View {
    let onOpenDay: (_ seasonKey: String, _ dayNumber: Int32) -> Void
    let onOpenProfile: () -> Void

    @StateObject private var holder = ViewModelHolder(IosDependencies.shared.dashboardViewModel())
    @State private var state: DashboardUiState? = nil

    var body: some View {
        ZStack {
            Color(red: 0.07, green: 0.08, blue: 0.13)
                .ignoresSafeArea()

            VStack(spacing: 0) {
                // Header
                HStack {
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Merhaba, \(state?.playerName ?? "")! 👋")
                            .font(.system(size: 24, weight: .bold))
                            .foregroundColor(.white)

                        Text(state?.slogan ?? "")
                            .font(.system(size: 13, weight: .medium))
                            .foregroundColor(Color(red: 0.48, green: 0.30, blue: 1.0))
                    }

                    Spacer()

                    Button(action: { onOpenProfile() }) {
                        ZStack {
                            Circle()
                                .fill(Color(red: 0.48, green: 0.30, blue: 1.0).opacity(0.3))
                                .frame(width: 46, height: 46)

                            Text(String((state?.playerName ?? "").prefix(1)).uppercased())
                                .font(.system(size: 22, weight: .black))
                                .foregroundColor(.white)
                        }
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
                .background(Color(red: 0.12, green: 0.13, blue: 0.21))

                ScrollView {
                    VStack(spacing: 16) {
                        if let season = state?.season {
                            // Season Progress Card
                            SeasonProgressCardView(seasonState: season)

                            // Section Title
                            HStack {
                                Text("Aylık Antrenman Takvimi")
                                    .font(.system(size: 18, weight: .bold))
                                    .foregroundColor(.white)
                                Spacer()
                            }
                            .padding(.horizontal, 4)
                            .padding(.top, 8)

                            // Ayın günleri
                            ForEach(season.days, id: \.dayNumber) { day in
                                DayCardView(
                                    daySummary: day,
                                    isToday: day.dayNumber == season.currentDayNumber,
                                    onStartClick: {
                                        onOpenDay(season.seasonKey, day.dayNumber)
                                    }
                                )
                            }
                        }
                    }
                    .padding(16)
                }
            }
        }
        .task {
            for await newState in holder.viewModel.state {
                state = newState
            }
        }
    }
}

struct SeasonProgressCardView: View {
    let seasonState: SeasonState

    var progress: Double {
        guard seasonState.totalDaysInMonth > 0 else { return 0 }
        return Double(seasonState.completedDaysCount) / Double(seasonState.totalDaysInMonth)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("🏆 \(seasonState.seasonName)")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.white)

                Spacer()

                Text("\(seasonState.completedDaysCount) / \(seasonState.totalDaysInMonth) Gün")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white.opacity(0.9))
            }

            GeometryReader { geometry in
                ZStack(alignment: .leading) {
                    RoundedRectangle(cornerRadius: 5)
                        .fill(Color.white.opacity(0.2))
                        .frame(height: 10)

                    RoundedRectangle(cornerRadius: 5)
                        .fill(Color.orange)
                        .frame(width: geometry.size.width * CGFloat(progress), height: 10)
                }
            }
            .frame(height: 10)

            Text("🌙 Her gece 00:00'da yeni günün 4 oyunu açılır.")
                .font(.system(size: 12))
                .foregroundColor(.white.opacity(0.8))
        }
        .padding(20)
        .background(Color(red: 0.19, green: 0.11, blue: 0.57))
        .cornerRadius(20)
    }
}

struct DayCardView: View {
    let daySummary: DaySummary
    let isToday: Bool
    var onStartClick: (() -> Void)? = nil

    var cardBackgroundColor: Color {
        switch daySummary.status {
        case .completed:
            return Color(red: 0.10, green: 0.22, blue: 0.17)
        case .available:
            return isToday ? Color(red: 0.16, green: 0.18, blue: 0.27) : Color(red: 0.12, green: 0.13, blue: 0.21)
        default:
            return Color(red: 0.12, green: 0.13, blue: 0.21).opacity(0.5)
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                HStack(spacing: 8) {
                    Text("Gün \(daySummary.dayNumber)")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.white)

                    if isToday {
                        Text("BUGÜN")
                            .font(.system(size: 10, weight: .black))
                            .foregroundColor(.black)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(Color.orange)
                            .cornerRadius(8)
                    }
                }

                Spacer()

                Text(daySummary.dateFormatted)
                    .font(.system(size: 13))
                    .foregroundColor(.white.opacity(0.6))
            }

            // Game Badges
            HStack(spacing: 8) {
                ForEach(daySummary.games, id: \.gameType) { dayGame in
                    HStack(spacing: 2) {
                        Text(dayGame.gameType.emoji)
                        if dayGame.isCompleted {
                            Text("✓").foregroundColor(.green)
                        }
                    }
                    .font(.system(size: 12))
                    .padding(.horizontal, 6)
                    .padding(.vertical, 4)
                    .background(dayGame.isCompleted ? Color.green.opacity(0.3) : Color.white.opacity(0.1))
                    .cornerRadius(8)
                }
            }

            // Action Status
            switch daySummary.status {
            case .completed:
                Text("✅ Gün Tamamlandı! ⭐ \(daySummary.score) Puan")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(Color(red: 0.51, green: 0.78, blue: 0.52))

            case .available:
                Button(action: { onStartClick?() }) {
                    Text(isToday ? "Antrenmanı Başlat (4 Oyun) ▶" : "Eksik Günü Oyna 🔄")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 44)
                        .background(isToday ? Color(red: 0.48, green: 0.30, blue: 1.0) : Color.orange)
                        .cornerRadius(10)
                }

            default:
                Text("🔒 Gece 00:00'da açılacak")
                    .font(.system(size: 13))
                    .foregroundColor(.white.opacity(0.4))
            }
        }
        .padding(16)
        .background(cardBackgroundColor)
        .cornerRadius(16)
    }
}
