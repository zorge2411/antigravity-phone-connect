# AGENTS.md - Debug Mode

This file provides guidance to agents when debugging code in this repository.

## Debugging CDP Connection Issues

### Common CDP Errors

- **"CDP not found"**: Antigravity not running with `--remote-debugging-port=9000`
  - Solution: Start Antigravity with debug flag or use context menu
  - Check ports 9000-9003 are accessible
- **"chat container not found"**: No active chat session in Antigravity
  - Solution: Open or start a chat before running server
  - Server needs `#conversation` or `#cascade` element to capture snapshots

### CDP Context Debugging

- CDP calls iterate through all execution contexts - failures are silent
- Add console logs in context iteration to see which context works:

  ```javascript
  for (const ctx of cdp.contexts) {
      console.log(`Trying context ${ctx.id} (${ctx.name || ctx.origin})...`);
      // ... rest of code
  }
  ```

### WebSocket Connection Debugging

- WebSocket uses `wss://` when HTTPS enabled, `ws://` otherwise
- Check browser console for WebSocket connection errors
- Verify credentials are being sent in handshake for external connections

## Log Locations

### Server Logs

- `server_log.txt` - Main server output (created by launcher.py)
- Launcher monitors this file for "CDP not found" errors
- Check for CDP connection failures, snapshot capture errors

### Browser Console

- Open browser DevTools (F12) on mobile view
- Check Console tab for WebSocket errors
- Check Network tab for failed API requests

### Launcher Output

- Launcher prints QR codes and connection URLs to terminal
- Shows helpful error messages when CDP not detected
- Displays passcode for web mode

## Silent Failures to Watch For

### Memory Leaks in CDP

- CDP pending calls without timeout cause memory leaks
- Check `pendingCalls` Map size grows indefinitely
- All CDP calls must have 30s timeout with cleanup

### Context Iteration Failures

- CDP calls fail silently if wrong context is used
- All contexts are tried, but only first success is returned
- Add logging to see which context succeeds

### Optimistic API Calls

- `POST /send` always returns 200 even if CDP fails
- Check server logs for actual injection success/failure
- Message may appear sent but not reach Antigravity

## Debugging Tools

### UI Inspector Endpoint

- `GET /debug-ui` - Returns serialized UI tree for debugging
- `GET /ui-inspect` - Returns detailed button and icon metadata
- `GET /cdp-targets` - Lists available CDP discovery targets

### Health Check

- `GET /health` - Returns server status, CDP connection state, and uptime
- Use to verify server is running and CDP is connected

## Environment-Specific Debugging

### Local WiFi Mode

- LAN IPs auto-exempt from password checks
- Check phone is on same network as PC
- Verify firewall allows port 3000

### Web Mode (ngrok)

- Requires `NGROK_AUTHTOKEN` for stable tunnels
- Without token, tunnels expire after 1 hour
- Magic Link (`?key=PASSWORD`) bypasses manual password entry

### HTTPS/SSL Debugging

- Self-signed certs cause browser warning on first visit
- Check `certs/` directory exists and contains `server.key` and `server.cert`
- Server auto-detects SSL and switches to HTTPS

## Common Gotchas

### Port Conflicts

- `killPortProcess()` kills existing process on port 3000
- If server fails to start, check if another process is using port 3000
- Use `netstat -ano | findstr :3000` (Windows) or `lsof -ti:3000` (Linux/Mac)

### Snapshot Not Updating

- Hash-based delta detection may prevent updates if HTML unchanged
- Check if hash calculation is working correctly
- Verify `captureSnapshot()` is returning valid HTML

### Scroll Sync Issues

- User scroll lock lasts 3000ms after touch
- Check `userScrollLockUntil` timestamp is being set correctly
- Auto-scroll only happens when `Date.now() >= userScrollLockUntil`
