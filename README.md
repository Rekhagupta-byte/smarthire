# SmartHire

SmartHire is a recruitment and applicant tracking system (ATS) with separate candidate, recruiter, and administrator experiences. The application uses a Spring Boot REST API, a React web client, and MySQL persistence.

## Features

- **Authentication:** Candidate and recruiter registration, JWT login, BCrypt password storage, password reset, and role-protected API routes.
- **Candidate portal:** Profile and resume management, job search and filters, applications, status history, and interview tracking.
- **Recruiter portal:** Company profile, job management, applicant pipeline, resume access, interview scheduling and feedback, and recruitment metrics.
- **Notifications:** In-app notifications and optional SMTP email delivery.
- **Administrator portal:** Platform metrics and tools to manage accounts, companies, jobs, and applications.
- **Resume uploads:** PDF validation by file signature and a 5 MB limit. Local files are stored outside application resources.

## Screenshots

| Administrator dashboard | Company directory |
| --- | --- |
| ![Administrator dashboard](docs/screenshots/01-admin-dashboard.png) | ![Registered companies](docs/screenshots/02-admin-companies.png) |

| Recruiter dashboard | Recruiter job management |
| --- | --- |
| ![Recruiter dashboard](docs/screenshots/03-recruiter-dashboard.png) | ![Recruiter job management](docs/screenshots/04-recruiter-jobs.png) |

| Candidate applications | Candidate interviews |
| --- | --- |
| ![Candidate applications](docs/screenshots/05-candidate-applications.png) | ![Candidate interviews](docs/screenshots/06-candidate-interviews.png) |

| Administrator platform jobs | Candidate job search |
| --- | --- |
| ![Administrator platform jobs](docs/screenshots/07-admin-platform-jobs.png) | ![Candidate job search empty state](docs/screenshots/08-candidate-job-search.png) |

| Candidate notifications | Account registration |
| --- | --- |
| ![Candidate notifications](docs/screenshots/09-candidate-notifications.png) | ![Account registration](docs/screenshots/10-registration.png) |

| Recruiter company profile | Recruiter interview management |
| --- | --- |
| ![Recruiter company profile](docs/screenshots/11-recruiter-company-profile.png) | ![Recruiter interview management with email hidden](docs/screenshots/12-recruiter-interviews.png) |
## Technology

| Area | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Bean Validation |
| Database | MySQL 8, Flyway |
| Frontend | React 18, Vite, Tailwind CSS, Axios |
| API docs | OpenAPI / Swagger UI |
| Operations | Docker Compose, Actuator |
| Tests | JUnit 5, Mockito, MockMvc, Spring Security Test |

## Architecture

```text
React + Vite
   │ REST JSON + Bearer JWT
   ▼
Spring Security → Controllers and DTOs → Services → Spring Data JPA → MySQL
                                        ├─ PDF resume storage
                                        └─ Optional SMTP email
```

The backend is organized by domain (`auth`, `candidate`, `recruiter`, `job`, `application`, `interview`, `notification`, and `admin`). Flyway owns schema changes; Hibernate runs with schema validation.

The application schema is created by `smarthire-backend/src/main/resources/db/migration/V1__init_schema.sql`. The SQL files in `database/` are provided for inspection and development queries; don’t run `database/01_schema.sql` against a database already initialized by Flyway.

## Local setup (Windows)

### Prerequisites

- Docker Desktop with Docker Compose
- JDK 21, Maven, Node.js, and npm for running the test and build commands below

### Docker Compose setup

From the repository root:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace `DB_PASSWORD`, `JWT_SECRET`, and `ADMIN_PASSWORD` with local values. Then start the services:

```powershell
docker compose up --build -d
```

Check service output with `docker compose ps` and `docker compose logs -f backend`. The frontend is served at `http://localhost:5173`, the API at `http://localhost:8080`, and Swagger UI at `http://localhost:8080/swagger-ui.html`.

## Demo flow

1. Register a recruiter and create a company profile.
2. Post a job and review the applicant pipeline.
3. Register a candidate, complete the profile, upload a PDF resume, and apply for a job.
4. Schedule and track an interview from recruiter and candidate views.
5. Configure `ADMIN_EMAIL` and `ADMIN_PASSWORD` before startup to use the administrator account.

No demo passwords are published here. Use local-only credentials and do not reuse them in a deployed environment.

## Tests and production build

Backend tests:

```powershell
cd D:\smarthire\smarthire-backend
mvn test
```

Frontend lint and build:

```powershell
cd D:\smarthire\smarthire-frontend
npm install
npm run lint
npm run build
```

## Configuration and security

The root `.env.example` documents variables used by Docker Compose and the application. It contains placeholders, not working secrets. Docker Compose reads the root `.env` file; for local processes, set required variables in the shell or your IDE run configuration. Keep `.env`, SMTP credentials, database passwords, JWT signing secrets, and admin credentials out of Git.

Production settings are in `smarthire-backend/src/main/resources/application-prod.properties`. Set `SPRING_PROFILES_ACTIVE=prod`, provide strong secrets and the production database connection, and configure SMTP if email delivery is needed. Resume files are persisted in the `smarthire_resumes` Docker volume when using Compose.

## Repository layout

```text
smarthire-backend/   Spring Boot API, Flyway migration, backend tests
smarthire-frontend/  React application and Docker/Nginx configuration
database/            SQL reference, seed, and test-query scripts
docker-compose.yml   MySQL, backend, and frontend services
.env.example         Local configuration template
```
