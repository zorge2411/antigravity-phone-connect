# Phase 3 Research: Chat Interface

## Visual Styling (CSS Injection)

The Antigravity desktop snapshot is designed for a large screen. To make it usable on mobile, we need to inject CSS that:

1. Hides the sidebar, header, and footer.
2. Adjusts message bubble widths to 100%.
3. Fixes font sizes for mobile readability.
4. Removes conflicting scroll behaviors.

## Scroll Synchronization

We will use a `JavascriptInterface` called `AndroidInterface` to receive scroll events from the WebView.

- **Upstream:** `window.scrollY` from WebView -> `ChatViewModel.remoteScroll`.
- **Downstream:** `ChatViewModel` receives snapshot updates.
- **Smart Scroll:** Lock auto-scroll when the user is manually "scrolled up" to prevent jitter.

## Components Needed

1. **CSS Asset:** A string or file containing the mobile overrides.
2. **Scroll Bridge:** A class to handle the bridge between JS and Kotlin.
3. **UI Refinements:** Loading states and better error visualization in `ChatScreen`.
