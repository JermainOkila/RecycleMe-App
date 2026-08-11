# Walkthrough - Enhanced Communication Visibility & Notifications

I have improved the communication system to ensure instant feedback for users and added a notification badge system to alert users of admin replies.

## Changes Made

### Real-time Visibility Fix
- **[CommunicationViewModel.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/data/CommunicationViewModel.kt)**:
    - Removed `.orderBy()` from Firestore queries. Sorting is now done in memory using Kotlin's `sortedByDescending`.
    - This ensures that when a user sends a message, it appears in the list **immediately** without waiting for Firestore index generation or manual console configuration.

### Notification Badge System
- **[Communication.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/models/Communication.kt)**: Added `hasUnreadReply` field.
- **[CommunicationViewModel.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/data/CommunicationViewModel.kt)**:
    - Added `unreadCount` logic to calculate how many messages have unread replies.
    - Added `markMessagesAsRead()` to clear notifications when the user views their messages.
    - Updated `replyToMessage()` to set the `hasUnreadReply` flag to `true` on the server.
- **[HomeScreen.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/ui/theme/screens/homescreen/homescreen.kt)**: Added a dynamic `Badge` to the notification icon. It shows the number of unread replies (e.g., 🔴 1).

### Automatic Notification Clearing
- **[CommunicationScreen.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/ui/theme/screens/communication/CommunicationScreen.kt)**: The screen now automatically marks all replies as "read" the moment it is opened.

## How to Test

1. **Test Instant Visibility**:
    - Open the Notification panel.
    - Send a new message.
    - **Expected**: The message should appear at the top of the list instantly with a "Pending" status.
2. **Test Notification Badge**:
    - Log in as an admin and reply to a message.
    - Log back in as the resident.
    - **Expected**: You should see a red badge with the number "1" on the bell icon in the Home Screen.
3. **Test Clearing**:
    - Tap the bell icon to open the Notification Screen.
    - Go back to the Home Screen.
    - **Expected**: The badge should now be gone.

> [!IMPORTANT]
> The sorting is now handled safely in memory, so you won't encounter "Missing Index" errors in the logcat anymore!
