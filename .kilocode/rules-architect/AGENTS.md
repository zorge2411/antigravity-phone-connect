# AGENTS.md - Architect Mode

This file provides guidance to agents when planning or designing changes to this repository.

## Architectural Constraints

### CDP Dependency

- The entire system depends on Chrome DevTools Protocol (CDP) connection to Antigravity
- Antigravity MUST be running with `--remote-debugging-port=9000`
- Server scans ports 9000-9003 to find the CDP endpoint
- No fallback if CDP is unavailable - system is non-functional

### Phone-as-Master Architecture

- Scroll synchronization is strictly **Phone → Desktop** (unidirectional)
- This design prevents "sync-fighting" conflicts
- Desktop scroll changes do NOT sync to phone
- User scroll lock (3000ms) protects mobile viewport from auto-scroll

### State Synchronization

- **Mode/Model**: Desktop is source of truth, phone syncs via `/app-state`
- **Chat Content**: Phone polls `/snapshot` for updates
- **Scroll Position**: Phone sends to Desktop via `/remote-scroll`
- **History**: Phone scrapes Desktop history panel via `/chat-history`

### No Offline Capability

- System requires active connection to Desktop server
- No local caching of chat history or state
- WebSocket connection required for real-time updates
- If Desktop goes offline, phone shows connection error

## Hidden Coupling Between Components

### Launcher → Server Process

- `launcher.py` spawns `server.js` as child process
- Launcher monitors `server_log.txt` for CDP errors
- Launcher kills server and ngrok on Ctrl+C
- Server cannot run independently in web mode (ngrok managed by launcher)

### CDP Context Iteration

- All CDP calls iterate through `cdp.contexts` array
- Contexts can be created/destroyed dynamically
- Code must handle context failures gracefully
- No guarantee which context will work for a given operation

### WebSocket → Snapshot Polling

- WebSocket notifies clients of snapshot updates
- But clients still fetch snapshots via REST API
- WebSocket is just a notification mechanism, not data transport
- Removing WebSocket would break real-time updates but not basic functionality

## Undocumented Architectural Decisions

### DOM Cloning for Snapshot

- Snapshot clones DOM before modification to avoid affecting Desktop
- This is critical - modifying original DOM would interfere with user's session
- Clone is modified (interaction areas removed) before being sent to phone

### Text-Based UI Selection

- UI elements selected by text content, not CSS classes
- Antigravity classes change frequently, making class-based selectors brittle
- Traverses up from text node to find clickable container (max 4 levels)
- This makes the system more robust to Antigravity UI changes

### Optimistic Message Sending

- `POST /send` always returns 200 even if CDP fails
- Phone clears input immediately and refreshes to verify
- Better UX than waiting for CDP confirmation
- May show message as sent even if it failed

### Hash-Based Delta Detection

- 36-char SHA256 hash of HTML determines if broadcast is needed
- Only broadcasts WebSocket message if hash changes
- Minimizes processing and bandwidth
- Hash calculation happens on server, not client

## Performance Bottlenecks

### Snapshot Polling Overhead

- Server polls CDP every 1 second for snapshot changes
- Each poll involves DOM cloning, CSS extraction, and hash calculation
- Large chat histories increase processing time
- Consider adaptive polling rate based on activity

### CSS Injection Size

- Full CSS from Antigravity is sent with each snapshot
- Can be 100KB+ for complex themes
- Client-side CSS overrides add more size
- Consider CSS diffing or caching strategies

### WebSocket Message Broadcast

- All connected clients receive snapshot update notifications
- No filtering - all clients fetch full snapshot
- Could be optimized with incremental updates
- Current design prioritizes simplicity over efficiency

## Non-Standard Patterns

### Memory Leak Prevention in CDP

- CDP pending calls tracked in `pendingCalls` Map
- 30s timeout with centralized message handler
- Prevents never-resolved promises from accumulating
- Not a standard CDP pattern - custom implementation

### LAN Auto-Authorization

- Requests from local network IPs bypass password check
- Convenience feature for developer's primary workspace
- Security trade-off: assumes LAN is trusted
- Not documented in standard security practices

### Self-Signed SSL Generation

- Pure Node.js crypto implementation (no OpenSSL dependency)
- Auto-detects local IP addresses for certificate SANs
- Falls back to OpenSSL if available for better SAN support
- Hybrid approach unusual for SSL certificate generation

## Extension Points

### Adding New CDP Operations

- Pattern: Create async function that takes `cdp` parameter
- Iterate through `cdp.contexts` to find working context
- Use `cdp.call("Runtime.evaluate", { expression, contextId })`
- Return result or error object

### Adding New API Endpoints

- Add route to Express app in `createServer()`
- Use `fetchWithAuth()` wrapper for authentication
- Return JSON responses
- Consider WebSocket notification for real-time updates

### Adding New Mobile UI Features

- Add HTML elements to `public/index.html`
- Add CSS to `public/css/style.css`
- Add JavaScript logic to `public/js/app.js`
- Use WebSocket for real-time updates if needed

## Migration Considerations

### Breaking Changes to CDP

- Antigravity UI changes may break text-based selectors
- CDP API changes may require updating `captureSnapshot()`
- No versioning or compatibility layer
- System assumes Antigravity API is stable

### WebSocket Protocol Changes

- Changing message format requires updating both server and client
- No schema validation or versioning
- Clients must handle unknown message types gracefully
- Consider adding protocol version field

### SSL Certificate Rotation

- Certificates stored in `certs/` directory (gitignored)
- No automatic rotation or renewal
- Users must manually regenerate when certs expire
- Consider adding certificate expiration check
