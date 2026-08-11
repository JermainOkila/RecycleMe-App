# Implementation Plan - Enhanced Communication Visibility & Notifications

Improve the communication system so users can see their sent messages immediately and receive visual alerts (badges) when the admin replies.

## User Review Required

> [!NOTE]
> I will be removing the server-side `orderBy` from the Firestore queries and sorting the messages in the app (memory). This ensures the app works perfectly even without manually creating composite indexes in the Firebase Console.

## Proposed Changes

### Data Model

#### [MODIFY] [Communication.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/models/Communication.kt)
- Add `hasUnreadReply: Boolean = false` to track if the admin has replied and the user hasn't seen it yet.

### ViewModel

#### [MODIFY] [CommunicationViewModel.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/data/CommunicationViewModel.kt)
- **Fix Visibility**: Remove `.orderBy()` from queries and use Kotlin's `sortByDescending` in the listener to ensure messages appear immediately without index errors.
- **Unread Tracking**: Add a `unreadCount` state variable.
- **Admin Update**: In `replyToMessage()`, set `hasUnreadReply = true`.
- **User Update**: Add `markMessagesAsRead()` to reset the count when the user opens the notification panel.

### UI Components

#### [MODIFY] [homescreen.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/ui/theme/screens/homescreen/homescreen.kt)
- Add a `BadgedBox` to the notification icon in the `TopAppBar`.
- Display the number of unread replies if the count is greater than zero.

#### [MODIFY] [CommunicationScreen.kt](file:///C:/Users/USER/StudioProjects/RecycleMe-App/app/src/main/java/com/jermain/recycleme/ui/theme/screens/communication/CommunicationScreen.kt)
- Call `viewModel.markMessagesAsRead()` in a `LaunchedEffect` when the screen is opened.
- Ensure the list updates instantly when a message is sent.

## Verification Plan

### Automated Tests
- None.

### Manual Verification
1. **Visibility Check**: Send a message as a resident. It should appear in the list immediately (as a "Pending" item).
2. **Notification Check**: Log in as admin, reply to the message.
3. **Badge Check**: Log in as resident. You should see a "1" on the bell icon in the Home Screen.
4. **Clearing Check**: Open the notifications. The badge should disappear when you return to the Home Screen.
