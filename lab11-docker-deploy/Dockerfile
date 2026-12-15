# Build from repository root: docker build -f lab11-docker-deploy/Dockerfile -t lab11-task-manager .
FROM gradle:9.6.0-jdk25 AS build
WORKDIR /app
COPY . .
RUN gradle :lab11-docker-deploy:jar --no-daemon

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/lab11-docker-deploy/build/libs/lab11-docker-deploy.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
