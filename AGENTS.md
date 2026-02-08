# AGENTS.md

This file provides guidance to agents when working with code in this repository.

## Project Overview

Antigravity Phone Connect is a Node.js web server that provides mobile remote access to Antigravity AI sessions via Chrome DevTools Protocol (CDP).

## Startup Sequence (Critical Order)

1. Start Antigravity with `--remote-debugging-port=9000` (or use context menu)
2. Open or start a chat session in Antigravity (required for snapshot capture)
3. Run the server - it auto-discovers CDP on ports 9000-9003

## Commands

- `npm start` or `node server.js` - Start the Node.js server
- `npm install` - Install Node.js dependencies
- `python launcher.py --mode local` - Local WiFi mode (auto-generates QR code)
- `python launcher.py --mode web` - Global web mode with ngrok tunnel
- `node generate_ssl.js` - Generate self-signed SSL certificates (creates `certs/` directory)

## Architecture Notes

- **CDP Connection**: Server connects to Antigravity via WebSocket on ports 9000-9003
- **Snapshot Polling**: Every 1 second, server captures HTML/CSS from Antigravity chat container
- **Delta Detection**: 36-char hash of HTML determines if broadcast is needed
- **Phone-as-Master**: Mobile scroll position syncs to Desktop (not bidirectional)
- **Scroll Lock**: 3000ms lock after user touch prevents auto-scroll interference

## Critical Patterns

- **Input Sanitization**: Always use `JSON.stringify(text)` for CDP injection (handles quotes, newlines, unicode)
- **Text-Based Selectors**: UI elements selected by text content, not classes (Antigravity classes change)
- **Context Iteration**: CDP calls iterate through all execution contexts to find the right one
- **Memory Leak Prevention**: CDP pending calls have 30s timeout with centralized message handler
- **DOM Cloning**: Snapshot clones DOM before modification to avoid affecting Desktop session

## Security Model

- LAN IPs auto-exempt from password checks (convenience)
- External tunnel connections require `APP_PASSWORD` or Magic Link (`?key=PASSWORD`)
- Uses signed `httpOnly` cookies for session management
- WebSocket verifies credentials during handshake

## Environment Variables (.env)

- `APP_PASSWORD` - Password for web mode access (auto-generated 6-digit if missing)
- `NGROK_AUTHTOKEN` - ngrok token for stable tunnels (prevents 1-hour limit)
- `PORT` - Server port (default: 3000)
- `XXX_API_KEY` - AI provider API keys (e.g., `GROQ_API_KEY`)

## File Structure

- `server.js` - Main Express server with CDP, WebSocket, and API endpoints
- `launcher.py` - Python launcher that spawns server and manages ngrok tunnel
- `public/` - Web frontend (HTML/CSS/JS)
- `certs/` - Auto-generated SSL certificates (gitignored)
- `.env` - Environment configuration (gitignored, auto-created from `.env.example`)

## API Endpoints

- `GET /snapshot` - Returns latest HTML/CSS snapshot
- `POST /send` - Sends message to Antigravity (optimistic, always returns 200)
- `POST /set-mode` - Changes mode (Fast/Planning)
- `POST /set-model` - Changes AI model
- `POST /stop` - Stops current generation
- `POST /new-chat` - Starts new chat session
- `GET /chat-history` - Returns conversation list from Antigravity
- `POST /select-chat` - Switches to selected conversation
- `POST /remote-scroll` - Syncs phone scroll to Desktop
- `POST /remote-click` - Triggers click on Desktop (for thought expansion)
- `GET /app-state` - Returns current Mode and Model
- `GET /health` - Server status and CDP connection state
- `POST /generate-ssl` - Generates SSL certificates via web UI

## Gotchas

- Server requires active chat session (`#conversation` or `#cascade` element) to capture snapshots
- CDP connection fails if Antigravity not started with debug port
- Self-signed certs cause browser warning on first visit (user must "Proceed to site")
- `killPortProcess()` automatically kills existing process on port 3000 before starting
- WebSocket uses `wss://` when HTTPS enabled, `ws://` otherwise
