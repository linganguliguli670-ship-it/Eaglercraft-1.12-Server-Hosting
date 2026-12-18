# Project memory

## Product intent & audience

- Self-hosted Minecraft server: Minecraft backend plus Eaglercraft web proxy so players join from a browser without installing the game.
- Aimed at testing/play with an in-browser client; not hardened for public use.

## Brand personality & voice

- Minimal landing page ("MC Server" title with a **Game** button); no broader branding yet.

## Visual design & UX direction

- Bolt preview now has its own dedicated web server (project web entry point) serving the "MC Server" landing page and Eaglercraft client on the preview's standard port — Bolt's preview runner starts it automatically.
- Single prominent **Game** button launches the client; game page includes a preconfigured public server list (Asspixel, ArchMC, Zentic, CreaCraft) so players connect directly from the in-game menu.
- Landing page serves only project-owned files.

## Decisions, constraints & rationale

- Environment: OpenJDK 17 installed (Java not preinstalled). Background processes do not survive between sessions — servers must be relaunched each session.
- Ports: backend on 25565; Eaglercraft proxy on 8081 (web client + game connections); dedicated preview server on the standard preview port. Readiness checks: HTTP 200 on landing/game pages, resource pack downloads, "Done!" in backend log, websocket upgrade test on 8081.
- Launch: `launch.sh` at project root starts both servers detached; each server must run from its own working directory (earlier `startup.sh` broke backend config loading; stray files cleaned).
- Networking: client builds `wss://` from page address but proxy speaks plain websocket; server-side websocket upgrade verified working. Remaining failure suspect is Bolt preview's secure-websocket forwarding.
- Removed hidden third-party script `addmask.com/main.js` from the game page (unknown purpose; reliability/security risk).
- Security: proxy runs `online_mode: false` (auth disabled) — acceptable for testing only; any future credentials belong in secure storage, never in code or memory.

## Open questions & assumptions

- Does Bolt's preview forward secure websockets reliably end-to-end for in-game joining? (Server side verified; awaiting user confirmation of actual join via the new preview server.)
- Is `online_mode: false` acceptable long-term, or should authentication be enabled before wider sharing?
- Public third-party servers (Asspixel etc.) may go offline; users should fall back to other entries in the list.