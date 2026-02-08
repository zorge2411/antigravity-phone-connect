# Phase 5 Research: Refinement & Mobile Native

## Share Intent Integration

To allow users to send text/links from other apps to Antigravity:

- **Intent Filter:** Add `android.intent.action.SEND` to `MainActivity` in `AndroidManifest.xml`.
- **Handling:** In `MainActivity.onCreate` (and `onNewIntent`), extract the shared text.
- **Routing:** Pass the shared text into the `ChatViewModel` (likely via a shared navigation argument or a global event).

## Notifications

The app already has `FOREGROUND_SERVICE` and `POST_NOTIFICATIONS` permissions.

- **Goal:** Notify the user when an AI generation completes or if the server requires attention.
- **Service:** Refine `ChatForegroundService` to handle status updates and trigger notifications.

## UI Polish

- **Theme Consistency:** Ensure all native components (Dialogs, Bars) match the Antigravity "dark/glass" aesthetic.
- **Adaptive Padding:** Fine-tune spacing for different screen sizes (Foldables, small screens).
