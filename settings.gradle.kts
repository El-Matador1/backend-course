dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "backend-course"

include(
    ":lab01-environment",
    ":lab02-calculator",
    ":lab03-task-manager",
    ":lab04-ktor-hello-api",
    ":lab05-ktor-books-api",
    ":lab06-spring-task-api",
    ":lab07-ktor-postgres-tasks",
    ":lab08-coroutines-dashboard",
    ":lab09-task-api-tests",
    ":lab10-ktor-jwt-auth",
    ":lab11-docker-deploy",
    ":lab12-microservice-caching",
    ":final-project"
)
