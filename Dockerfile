FROM node:22-alpine AS frontend-build
WORKDIR /build/demo/frontend

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /build/demo

COPY pom.xml ./
COPY src/ ./src/
COPY --from=frontend-build /build/demo/src/main/resources/static/ ./src/main/resources/static/

RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=backend-build /build/demo/target/demo-0.0.1-SNAPSHOT.jar /app/app.jar

ENV PORT=8081
EXPOSE 8081

CMD ["sh", "-c", "java -Dserver.port=${PORT:-8081} -jar /app/app.jar"]