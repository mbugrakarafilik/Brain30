import SwiftUI
import SharedLogic

/// Ortak ViewModel'i ekranın ömrüne bağlar: ekran yok olunca ViewModel de kapanır.
/// Kullanım: `@StateObject private var holder = ViewModelHolder(IosDependencies.shared.dashboardViewModel())`
final class ViewModelHolder<VM: BaseViewModel>: ObservableObject {
    let viewModel: VM

    init(_ viewModel: VM) {
        self.viewModel = viewModel
    }

    deinit {
        IosDependencies.shared.dispose(viewModel: viewModel)
    }
}
