# Task Manager — Spring Boot + Tests + Docker + Jenkins

A small REST API project designed for learning a GitHub-to-Jenkins CI pipeline.

## What is included

- Java 17, Spring Boot, Maven, Spring Data JPA and H2 in-memory database
- Four REST endpoints
- Service unit tests (Mockito) and controller integration tests (MockMvc)
- Multi-stage Dockerfile
- Jenkins declarative pipeline (`Jenkinsfile`)

## REST APIs

Base URL: `http://localhost:8080`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get one task |
| DELETE | `/api/tasks/{id}` | Delete a task |

Example request:

```json
{ "title": "Learn Jenkins CI/CD" }
```

Example using curl:

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Jenkins CI/CD"}'

curl http://localhost:8080/api/tasks
curl http://localhost:8080/api/tasks/1
curl -X DELETE http://localhost:8080/api/tasks/1
```

The H2 database is in-memory. Data is reset when the application restarts.
H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:tasksdb`, user: `sa`, blank password).

## Run locally

Requirements: JDK 17 and Maven 3.9+.

```bash
mvn clean test
mvn spring-boot:run
```

Or build and run the jar:

```bash
mvn clean package
java -jar target/task-manager-0.0.1-SNAPSHOT.jar
```

## Run with Docker

Requirements: Docker Engine/Desktop.

```bash
docker build -t task-manager:local .
docker run --rm -p 8080:8080 task-manager:local
```

Then call `http://localhost:8080/api/tasks`.

## Push the project to GitHub

1. Create an empty GitHub repository, for example `springboot-cicd-task-manager`.
2. Extract this ZIP and open a terminal in the extracted project directory.
3. Run:

```bash
git init
git add .
git commit -m "Initial Spring Boot task manager application"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/springboot-cicd-task-manager.git
git push -u origin main
```

Replace `YOUR_USERNAME` with your GitHub username.

## Jenkins pipeline setup

### 1. Prepare the Jenkins machine/agent

Install/configure:
- JDK 17
- Maven 3.9+
- Git
- Docker, with permission for the Jenkins agent user to run `docker` commands

For a Linux Jenkins agent, verify these commands work as the same user that runs the Jenkins agent:

```bash
java -version
mvn -version
git --version
docker version
```

### 2. Configure Jenkins tools

Go to **Manage Jenkins → Tools** and configure:
- JDK installation name: `jdk17`
- Maven installation name: `maven3`

These names must match the `tools` section in the Jenkinsfile. If your Jenkins installation uses different names, change the Jenkinsfile to match.

### 3. Create a Pipeline job

1. Select **New Item → Pipeline**.
2. Choose **Pipeline script from SCM**.
3. SCM: **Git**.
4. Repository URL: your GitHub repository URL.
5. Branch: `*/main`.
6. Script Path: `Jenkinsfile`.
7. Save and click **Build Now**.

For a private GitHub repository, add a GitHub credential in Jenkins and select it in the SCM configuration.

### 4. What the pipeline does

1. Checkout: gets the latest code from GitHub.
2. Test: runs `mvn clean test` and publishes JUnit test reports.
3. Package: creates the executable Spring Boot JAR and archives it.
4. Docker build: creates a versioned image and a `latest` local tag.

The Docker build stage requires Docker to be installed and usable by the Jenkins agent. The pipeline does not push to Docker Hub by default, so you can learn and verify CI safely before adding a registry.

### 5. Make Jenkins build automatically after a GitHub push

For a beginner setup, configure a GitHub webhook pointing to:

`http://YOUR_JENKINS_URL/github-webhook/`

In Jenkins, enable **GitHub hook trigger for GITScm polling** in the job's Build Triggers. Your Jenkins server must be reachable by GitHub. For a local-only Jenkins instance, use polling or a properly secured public webhook endpoint.

## Suggested learning sequence

1. Run the application locally and test all four APIs.
2. Run `mvn clean test` and inspect the test results.
3. Build and run the Docker image.
4. Push the source code to GitHub.
5. Create the Jenkins Pipeline job and run it once manually.
6. Change a small piece of code, commit and push; confirm Jenkins checks out and tests the new commit.
7. Only after that, add a Docker Hub push stage and deployment stage.

## Important notes

- This is a learning project, not a production-ready deployment template.
- H2 is in-memory; use PostgreSQL/MySQL and persistent configuration for a real deployment.
- The Jenkinsfile uses Linux shell (`sh`) commands. For a Windows Jenkins agent, use `bat` steps or run a Linux agent.
- Never commit registry passwords or tokens. Store them in Jenkins Credentials.
