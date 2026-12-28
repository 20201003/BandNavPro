import Foundation
import UserNotifications

final class BandNotificationManager: NSObject, UNUserNotificationCenterDelegate, ObservableObject {
    static let shared = BandNotificationManager()

    @Published var isAuthorized: Bool = false

    private let primaryId = "bandnav_pro_turn_primary"
    private let doublePingId = "bandnav_pro_turn_double"

    private override init() {
        super.init()
        UNUserNotificationCenter.current().delegate = self
        refreshAuthorizationStatus()
    }

    func requestAuthorization() {
        UNUserNotificationCenter.current().requestAuthorization(
            options: [.alert, .sound, .badge]
        ) { [weak self] granted, _ in
            DispatchQueue.main.async {
                self?.isAuthorized = granted
            }
        }
    }

    func refreshAuthorizationStatus() {
        UNUserNotificationCenter.current().getNotificationSettings { [weak self] settings in
            DispatchQueue.main.async {
                self?.isAuthorized = settings.authorizationStatus == .authorized ||
                    settings.authorizationStatus == .provisional
            }
        }
    }

    func dispatch(
        instruction: NavigationInstruction,
        settings: BandNavSettings,
        forceDoubleVibrate: Bool = false
    ) {
        let center = UNUserNotificationCenter.current()
        let content = makeContent(instruction: instruction, settings: settings)

        // Remove stale banner so ANCS forwards a fresh alert to Huawei Band 8
        center.removeDeliveredNotifications(withIdentifiers: [primaryId, doublePingId])

        let request = UNNotificationRequest(identifier: primaryId, content: content, trigger: nil)
        center.add(request)

        let shouldDouble = forceDoubleVibrate || (
            settings.doubleVibrateNearTurn &&
            (instruction.distanceMeters != nil && (instruction.distanceMeters ?? 999) <= 100)
        )

        if shouldDouble {
            let secondContent = makeContent(instruction: instruction, settings: settings)
            let trigger = UNTimeIntervalNotificationTrigger(timeInterval: 0.75, repeats: false)
            let secondRequest = UNNotificationRequest(
                identifier: doublePingId,
                content: secondContent,
                trigger: trigger
            )
            center.add(secondRequest)
        }
    }

    private func makeContent(
        instruction: NavigationInstruction,
        settings: BandNavSettings
    ) -> UNMutableNotificationContent {
        let content = UNMutableNotificationContent()
        content.title = instruction.headerLine
        content.body = ArrowArtEngine.formatNotificationBody(instruction: instruction, settings: settings)
        content.sound = .default
        if #available(iOS 15.0, *) {
            content.interruptionLevel = .timeSensitive
        }
        return content
    }

    // Deliver banner & forward to Huawei Band 8 even when app is open in foreground
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .sound, .list])
    }
}
