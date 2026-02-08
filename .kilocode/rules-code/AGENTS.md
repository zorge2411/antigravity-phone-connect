# AGENTS.md - Code Mode

This file provides guidance to agents when working with code in this repository.

## Critical Coding Patterns

### CDP Injection Safety

- **ALWAYS** use `JSON.stringify(text)` for any user input injected via CDP
- This handles quotes, newlines, backticks, unicode, and other special characters
- Example: `const safeText = JSON.stringify(text);` then inject `safeText` into expression

### Text-Based Selectors (Not Class-Based)

- Antigravity UI classes change frequently - never rely on them
- Select elements by text content: `el.textContent.trim() === 'Fast'`
- Traverse up from text node to find clickable container (max 4 levels)
- Check for `cursor: pointer` or `tagName === 'BUTTON'` to identify interactive elements

### Context Iteration Pattern

- CDP calls must iterate through ALL execution contexts to find the right one
- Use `cdp.contexts` array and try each `contextId`
- Continue on exception, return first successful result
- Pattern: `for (const ctx of cdp.contexts) { try { ... } catch (e) { } }`

### Memory Leak Prevention

- CDP pending calls MUST have 30s timeout with centralized message handler
- Use `pendingCalls` Map to track calls by ID
- Clear timeout and delete from Map when response received
- Pattern: `const timeoutId = setTimeout(() => { pendingCalls.delete(id); reject(...) }, 30000);`

### DOM Cloning Before Modification

- Snapshot MUST clone DOM before capturing to avoid affecting Desktop session
- Pattern: `const clone = cascade.cloneNode(true);`
- Modify the clone, not the original element
- Return `clone.outerHTML` for the snapshot

### WebSocket Protocol Detection

- Use `window.location.protocol === 'https:'` to determine WebSocket protocol
- HTTPS → `wss://`, HTTP → `ws://`
- Pattern: `const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';`

### Scroll Lock Pattern

- User scroll lock lasts 3000ms after touch interaction
- Store `userScrollLockUntil = Date.now() + 3000`
- Check `Date.now() < userScrollLockUntil` before auto-scrolling
- This prevents auto-scroll from interfering with user navigation

### Hash-Based Delta Detection

- Calculate 36-char hash of HTML to determine if broadcast is needed
- Only broadcast if hash changes (minimizes processing)
- Pattern: `const hash = crypto.createHash('sha256').update(html).digest('hex').substring(0, 36);`

## File-Specific Notes

### server.js

- `killPortProcess()` automatically kills existing process on port 3000 before starting
- `getLocalIP()` prefers 192.168.x.x over 172.x.x.x (WSL/Docker virtual adapters)
- `discoverCDP()` scans ports 9000-9003, prioritizes Workbench over Jetski/Launchpad
- `captureSnapshot()` removes interaction areas and context bars before returning HTML
- `injectMessage()` is optimistic - always returns 200 even if CDP fails

### public/js/app.js

- `fetchWithAuth()` adds `ngrok-skip-browser-warning` header to all requests
- Redirects to `/login.html` on 401 response
- `loadSnapshot()` captures scroll state BEFORE updating content
- Smart scroll: preserves position if user scrolled, auto-scrolls if near bottom

### launcher.py

- Auto-creates `.env` from `.env.example` if missing
- Generates 6-digit passcode if `APP_PASSWORD` not set
- Monitors `server_log.txt` for "CDP not found" errors and displays helpful message
- Kills ngrok tunnel and node process on Ctrl+C

## Environment Variables

- `.env` is gitignored - use `.env.example` as template
- `APP_PASSWORD` - Required for web mode, auto-generated if missing
- `NGROK_AUTHTOKEN` - Prevents 1-hour ngrok session limit
- `PORT` - Server port (default: 3000)
