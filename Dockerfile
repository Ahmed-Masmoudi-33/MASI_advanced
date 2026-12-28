FROM node:22-alpine AS frontend

WORKDIR /frontend

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund

COPY frontend/build.mjs ./
COPY frontend/src ./src
RUN npm run build

FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
COPY --from=frontend /frontend/dist/react-app.js ./src/main/resources/static/js/react-app.js
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-alpine AS runtime

RUN apk add --no-cache curl \
    && addgroup -S spring \
    && adduser -S spring -G spring

WORKDIR /app

COPY --from=build --chown=spring:spring /workspace/target/gestion-stages-0.0.1-SNAPSHOT.jar app.jar

USER spring

EXPOSE 8089

ENTRYPOINT ["java", "-jar", "app.jar"]
