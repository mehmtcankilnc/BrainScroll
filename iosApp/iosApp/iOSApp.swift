import SwiftUI
import Shared
import UserNotifications

/// iOS shows no notification while the app is in front. The reminder of the test panel is the only one that is allowed to show then
/// (so it can be seen without leaving the app); the real daily reminders are never shown over the app.
final class NotificationDelegate: NSObject, UNUserNotificationCenterDelegate {
    static let shared = NotificationDelegate()

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        if notification.request.identifier == "daily_reminder_test" {
            completionHandler([.banner, .sound])
        } else {
            completionHandler([])
        }
    }
}

@main
struct iOSApp: App {
    init() {
        UNUserNotificationCenter.current().delegate = NotificationDelegate.shared
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                // After Google signs the player in, Safari opens com.mehmtcan.brainscroll://login-callback?code=...
                // and iOS brings the app back with that link. The shared code finishes the sign-in with it.
                .onOpenURL { url in
                    DeepLinkInbox.shared.deliver(url: url.absoluteString)
                }
        }
    }
}
