# Planning poker

Planning Poker is estimating technique designed as digital card game.
It helps development teams set sprint goals and estimate time through collaborative planning.
The key reason to use planning poker is to avoid the influence of the other team members.

> **Note**: This project is designed to be **stateless**. All data (rooms, tasks, votes) is stored in memory and will be lost upon application restart. This is by design for simple, ephemeral sessions.

## Getting Started

These instructions will get you a copy of the project up and running on your local machine for development and testing purposes.

Requirements: JDK 21+ and Node.js 22.22+.

Backend (Spring Boot 4, Kotlin):

```
$ ./gradlew clean build
$ ./gradlew bootRun
```

Frontend (React 19, Vite):

```
$ cd frontend
$ npm install
$ npm start
```

After these instructions you can check backend on port 8090 and frontend on 3000.