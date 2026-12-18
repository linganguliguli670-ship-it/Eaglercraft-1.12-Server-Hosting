# Project memory

## Product intent & audience

- Self-hosted Minecraft backend plus Eaglercraft web proxy; user's actual goal shifted: they don't need to join their own server — they want to play public Eaglercraft servers from the browser preview.
- Personal/testing use; not hardened for public use.

## Brand personality & voice

- Minimal landing page ("MC Server" title with a **Game** button); no broader branding.

## Visual design & UX direction

- Web entry point: `bungee/web/index.html` (Bungee/Eaglercraft proxy on 8081); single **Game** button launches the client.
- In-game server list now contains public Eaglercraft servers (Asspixel Network, ArchMC, Zentic Network, CreaCraft), Asspixel first. Local "Potato Server" removed from the list.

## Decisions, constraints & rationale

- Environment: OpenJDK 17; background processes don't survive sessions — relaunch servers each session.
- Ports: backend 25565; Eaglercraft proxy 8081. Readiness checks: HTTP 200 on landing/game pages, "Done!" in backend log, websocket upgrade test on 8081.
- Launch: `launch.sh` at project root starts both servers detached; each runs from its own working directory.
- Server list points at third-party public servers whose addresses change often and uptime varies (Asspixel flaky); connections go directly browser→public server, so no server-side join setup needed.
- Removed hidden third-party script `addmask.com/main.js` from `bungee/web/index.html` (unknown purpose; reliability/security risk).
- Backend still runs (`online_mode: false`, auth disabled — testing only); any future credentials belong in secure storage, never in code or memory.

## Open questions & assumptions

- The earlier secure-websocket join failure is moot for public servers (browser connects directly); only relevant if the local server is re-added.
- Should the local "Potato Server" ever be restored as an extra list entry alongside the public ones?
- Public server addresses may need refreshing over time if they go offline.