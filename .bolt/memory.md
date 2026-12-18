# Project memory

## Product intent & audience

- Self-hosted Minecraft server project: a Minecraft backend plus an Eaglercraft web proxy so players can join from a browser without installing the game.
- Aimed at testing/play with an in-browser client (Eaglercraft 1.12.2); not yet hardened for public use.

## Brand personality & voice

- Not yet evident; landing page is minimal ("MC Server" title with a **Game** button).

## Visual design & UX direction

- Web entry point: `bungee/web/index.html`, served by the Bungee/Eaglercraft proxy; simple page with a single prominent **Game** button launching the client.
- Server list is preconfigured with one entry ("Potato Server") pointing at the host so players can join directly from the in-game menu.

## Decisions, constraints & rationale

- Environment: Java is not preinstalled; OpenJDK 17 was installed to run the servers.
- Ports: Minecraft backend on 25565; Eaglercraft proxy listens on 8081 (serves both the web client and game connections). Verify open ports: 25565, 8081, web page HTTP 200; backend readiness shown by "Done!" in its log.
- Launch: `launch.sh` at project root starts both servers, detached so they survive command timeouts; each server must be launched from its own working directory (the original `startup.sh` ran them from the wrong folder, breaking backend config loading — stray files it created were cleaned up).
- Networking gotcha: the client builds a secure websocket (`wss://`) from the page address, but the proxy speaks plain websocket — join failures in preview may come from websocket upgrade not passing through the preview proxy.
- Security: proxy runs `online_mode: false` (auth disabled); fine for testing, must be revisited before public sharing. Keep any future credentials in secure storage, not in code or memory.

## Open questions & assumptions

- Should the hidden third-party script `addmask.com/main.js` loaded by `bungee/web/index.html` be removed? (Flagged to user as unknown-purpose external code; awaiting confirmation.)
- Is `online_mode: false` acceptable long-term, or should authentication be enabled before wider sharing?
- Does the preview environment reliably pass websocket upgrades so in-game joining works end-to-end?