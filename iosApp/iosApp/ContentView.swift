import SwiftUI
import SharedLogic

struct ContentView: View {
    @StateObject private var holder = ViewModelHolder(IosDependencies.shared.rootViewModel())
    @State private var screen: RootScreen = .loading

    var body: some View {
        Group {
            if screen == .home {
                HomeView()
            } else if screen == .onboarding {
                OnboardingView()
            } else {
                ProgressView()
            }
        }
        .task {
            for await newScreen in holder.viewModel.state {
                screen = newScreen
            }
        }
    }
}

/// Panel, profil ve oyun ekranları arasındaki geçiş.
private struct HomeView: View {
    private enum Route {
        case dashboard
        case profile
        case dayPlay(seasonKey: String, dayNumber: Int32)
    }

    @State private var route: Route = .dashboard

    var body: some View {
        switch route {
        case .dashboard:
            DashboardView(
                onOpenDay: { seasonKey, dayNumber in
                    route = .dayPlay(seasonKey: seasonKey, dayNumber: dayNumber)
                },
                onOpenProfile: { route = .profile }
            )
        case .profile:
            ProfileView(onCloseClick: { route = .dashboard })
        case .dayPlay(let seasonKey, let dayNumber):
            DayPlayView(
                seasonKey: seasonKey,
                dayNumber: dayNumber,
                onClose: { route = .dashboard }
            )
        }
    }
}
