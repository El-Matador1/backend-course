# Multi-stage Dockerfile for Kotlin Backend Course (Final Project & Deployable Modules)
# Build from repository root:
#   docker build -t library-microservice .
#   docker build --build-arg GRADLE_TASK=:lab11-docker-deploy:jar --build-arg JAR_PATH=lab11-docker-deploy/build/libs/lab11-docker-deploy.jar -t lab11-app .

FROM gradle:9.6.0-jdk25 AS build
WORKDIR /app

COPY . .

ARG GRADLE_TASK=:final-project:jar
ARG JAR_PATH=final-project/build/libs/final-project.jar

RUN gradle ${GRADLE_TASK} --no-daemon

FROM eclipse-temurin:25-jre
WORKDIR /app

ARG JAR_PATH=final-project/build/libs/final-project.jar
COPY --from=build /app/${JAR_PATH} app.jar

EXPOSE 8080
ENV PORT=8080
ENTRYPOINT ["java", "-jar", "app.jar"]
