# Planning Poker

[![CI](https://github.com/svobnick/planning-poker/actions/workflows/ci.yml/badge.svg)](https://github.com/svobnick/planning-poker/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

A simple real-time planning poker for development teams. Create a room, send the link,
and estimate tasks together. Everyone votes in secret, so nobody anchors on the first number said out loud.

![Two players estimating a task in one room](docs/demo.webp)

[Watch in full quality, 60 fps (mp4)](docs/demo.mp4)

## Features

- **No sign-up.** Enter a name, create a room and share the invite link.
- **Live room.** Players, the task description and votes update for everyone instantly over WebSocket.
- **Secret voting.** Others see only who has voted, not what. Cards open when the last player votes,
  or when anyone presses Stop.
- **Results.** The average rounded up to the nearest card, time spent and who picked what.
- **Fibonacci cards:** ½, 1, 2, 3, 5, 8, 13, 21, 34, 55.
- **Players who leave don't block the round.** A closed tab is shown as gone after 15 seconds;
  a page refresh doesn't count as leaving.
- **Nothing to clean up.** Everything lives in memory, and empty rooms are removed after 6 hours.
  A restart clears all rooms.

## Run it

With Docker:

```
docker build -t planning-poker .
docker run -p 8090:8090 planning-poker
```

Or download `planning-poker.jar` from [Releases](https://github.com/svobnick/planning-poker/releases)
and run it with Java 21+:

```
java -jar planning-poker.jar
```

To build the jar yourself (needs JDK 21+ and Node.js 22.22+):

```
./gradlew :backend:bootJar
java -jar backend/build/libs/planning-poker.jar
```

Then open http://localhost:8090.

### Settings

| Property | Default | Meaning |
|---|---|---|
| `server.port` | `8090` | HTTP port |
| `poker.leave-grace` | `PT15S` | How long a closed tab waits before the player is shown as gone |
| `poker.room-ttl` | `PT6H` | How long an empty room is kept |
| `poker.cleanup-interval` | `PT10M` | How often empty rooms are removed |
| `poker.max-rooms` | `1000` | Most rooms at once, new ones are refused above it |

Pass them as arguments, for example `java -jar planning-poker.jar --poker.room-ttl=PT2H`
or `docker run -p 8090:8090 planning-poker --poker.room-ttl=PT2H`.

## Development

Backend (Spring Boot 4, Kotlin) on port 8090:

```
./gradlew :backend:bootRun
```

Frontend (React 19, Vite) on port 3000 with hot reload. It proxies `/api` and `/poker` to the backend:

```
cd frontend
npm install
npm start
```

Tests and lint:

```
./gradlew :backend:test
cd frontend && npm test && npm run lint
```

### How it works

- The backend keeps rooms in memory. `RoomService` holds all room logic; every change to a room
  runs under that room's lock, so players acting at the same moment don't lose each other's votes.
- Changes are broadcast over STOMP (`/poker` endpoint) to `/task/{players,name,result,new}/{roomId}`.
  The REST API lives under `/api`.
- The frontend is bundled into the jar and served by the backend, so the app runs on one port.

## License

[MIT](LICENSE)
