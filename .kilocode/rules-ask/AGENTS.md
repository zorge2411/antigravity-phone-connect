# AGENTS.md - Ask Mode

This file provides guidance to agents when answering questions about this repository.

## Project Context

Antigravity Phone Connect is a **Node.js web server** that provides mobile remote access to Antigravity AI sessions. It's not a standalone mobile app - it's a web interface that runs in a browser on your phone.

### Key Architecture Points

- **Headless Mirror**: The system mirrors Antigravity's desktop session to mobile via Chrome DevTools Protocol (CDP)
- **Phone-as-Master**: Mobile scroll position syncs to Desktop (not bidirectional)
- **Snapshot Polling**: Server polls CDP every 1 second for UI changes
- **Delta Detection**: 36-char hash of HTML determines if broadcast is needed

## Counterintuitive File Organization

### `public/` Directory

- Contains the **web frontend** that runs in mobile browser
- NOT the source code for a native mobile app
- `index.html` is the main mobile interface
- `js/app.js` is client-side JavaScript running in browser

### `launcher.py`

- Python script that manages the Node.js server as a child process
- Handles ngrok tunnel creation and cleanup
- Auto-generates QR codes for easy mobile connection
- NOT the main application - it's just a launcher

### `server.js`

- Main Node.js Express server
- Handles CDP connection to Antigravity
- Provides REST API and WebSocket for mobile frontend
- This is the core application logic

## Important Context Not Evident from File Structure

### Startup Sequence Matters

The order of operations is critical:

1. Start Antigravity with `--remote-debugging-port=9000`
2. Open or start a chat session in Antigravity
3. Run the server

If you skip step 2, the server will show "chat container not found" errors.

### Two Separate Systems

- **Desktop**: Antigravity AI editor (separate application)
- **Server**: This project (Node.js + Python launcher)
- **Mobile**: Web browser accessing the server

This project does NOT contain Antigravity itself - it connects to an existing Antigravity instance.

### Security Model

- **LAN Access**: Devices on same WiFi auto-exempt from password
- **Web Access**: External connections require `APP_PASSWORD` or Magic Link
- **SSL**: Self-signed certificates cause browser warning (normal)

## Misleading Folder Names

### `.agent/` Directory

- Contains workflow and skill definitions for AI agents
- NOT related to the mobile app or server functionality
- Used by the development workflow system

### `.snapshots/` Directory

- Gitignored directory for temporary snapshots
- NOT the snapshot capture mechanism (that's in `server.js`)
- May contain cached data during development

## Documentation References

### Primary Documentation

- `README.md` - Quick start guide and features
- `CODE_DOCUMENTATION.md` - Architecture, API endpoints, data flow
- `SECURITY.md` - HTTPS setup, certificate warnings
- `DESIGN_PHILOSOPHY.md` - Design principles and trade-offs

### Code Examples

- `server.js` - Best reference for CDP integration patterns
- `public/js/app.js` - Best reference for WebSocket usage and API calls
- `launcher.py` - Best reference for process management and ngrok integration

## Common Misconceptions

### "This is a mobile app"

No, it's a web server that provides a mobile-optimized web interface. The "app" runs in your phone's browser.

### "This contains Antigravity"

No, this project connects to an existing Antigravity instance running on your desktop.

### "I need to install Antigravity"

No, Antigravity is a separate application. This project assumes Antigravity is already installed and running.

### "The server runs on the phone"

No, the server runs on your desktop. Your phone connects to it via WiFi or internet.

## Technology Stack

### Backend

- Node.js (ES modules)
- Express (HTTP/HTTPS server)
- ws (WebSocket implementation)
- Chrome DevTools Protocol (CDP) - connects to Antigravity

### Frontend

- Vanilla HTML/CSS/JavaScript (no frameworks)
- WebSocket for real-time updates
- Fetch API for REST calls

### Launcher

- Python 3
- pyngrok (tunneling)
- python-dotenv (environment variables)
- qrcode (QR code generation)
