# 1. Build the React frontend
FROM node:26-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. Build the Spring Boot jar with the frontend inside
FROM eclipse-temurin:21-jdk-alpine AS backend
WORKDIR /app
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle gradle
COPY frontend/build.gradle.kts frontend/
COPY backend/build.gradle.kts backend/
RUN ./gradlew --no-daemon :backend:dependencies > /dev/null
COPY backend/src backend/src
COPY --from=frontend /app/frontend/dist frontend/dist
RUN ./gradlew --no-daemon :backend:bootJar -PskipFrontendBuild

# 3. Run it
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=backend /app/backend/build/libs/backend-1.0-SNAPSHOT.jar app.jar
EXPOSE 8090
ENTRYPOINT ["java", "-jar", "app.jar"]
