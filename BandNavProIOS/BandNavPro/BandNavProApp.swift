import SwiftUI

@main
struct BandNavProApp: App {
    @StateObject private var store = BandNavStore()
    @StateObject private var navEngine = NavigationEngine()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(store)
                .environmentObject(navEngine)
                .preferredColorScheme(.dark)
                .onAppear {
                    BandNotificationManager.shared.requestAuthorization()
                    navEngine.attachStore(store)
                }
        }
    }
}
