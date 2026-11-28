# Planning poker

Planning Poker is estimating technique designed as digital card game.
It helps development teams set sprint goals and estimate time through collaborative planning.
The key reason to use planning poker is to avoid the influence of the other team members.

> **Note**: This project is designed to be **stateless**. All data (rooms, tasks, votes) is stored in memory and will be lost upon application restart. This is by design for simple, ephemeral sessions.

## Getting Started

Requirements: JDK 21+ and Node.js 22.22+ (or just Docker).

### Run with Docker

```
docker build -t planning-poker .
docker run -p 8090:8090 planning-poker
```

Open http://localhost:8090.

### Run as a single jar

```
./gradlew :backend:bootJar
java -jar backend/build/libs/backend-1.0-SNAPSHOT.jar
```

The jar builds the frontend with npm and serves it on port 8090 together with the API (`/api/*`) and WebSocket (`/poker`).

### Development

Backend (Spring Boot 4, Kotlin) on port 8090:

```
./gradlew :backend:bootRun
```

Frontend (React 19, Vite) on port 3000, with hot reload. It proxies `/api` and `/poker` to the backend:

```
cd frontend
npm install
npm start
```

### Settings

Players who close the tab are shown as gone after `poker.leave-grace` (15s) and no longer block the round.
Empty rooms are removed `poker.room-ttl` (6h) after the last player left. Change them with arguments:

```
java -jar app.jar --poker.room-ttl=PT2H
docker run -p 8090:8090 planning-poker --poker.room-ttl=PT2H
```

Tests and lint:

```
./gradlew :backend:test
cd frontend && npm test && npm run lint
```
