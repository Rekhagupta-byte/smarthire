# SmartHire — Enterprise Recruitment & Applicant Tracking System

SmartHire is a full-stack Recruitment and Applicant Tracking System (ATS) built with **Java 21**, **Spring Boot 3**, **Spring Security + JWT**, **MySQL 8**, **Flyway**, **React (Vite)**, **Tailwind CSS**, and **Docker**.

## Features
- **Authentication & RBAC:** Candidate/Recruiter registration, BCrypt password hashing, stateless JWT login, SHA-256 hashed forgot/reset password flow, and role-based endpoints (`CANDIDATE`, `RECRUITER`, `ADMIN`).
- **Candidate Portal:** Profile management (skills, education, experience), PDF resume upload (`%PDF` magic-byte validated, max 5MB), job search/filtering/sorting/pagination, one-click apply, application withdrawal, chronological status history, and interview tracking.
- **Recruiter ATS:** Company profile setup, job CRUD/closure/deadline expiration, applicant pipeline management (`APPLIED → UNDER_REVIEW → SHORTLISTED → INTERVIEW_SCHEDULED → SELECTED / REJECTED`), resume downloads, interview scheduling/rescheduling/cancellation/feedback, and recruitment metrics.
- **Notifications:** Persisted in-app notification center + SMTP email alerts via `JavaMailSender`.
- **Administrator Portal:** Platform analytics, user account activation/suspension, company directory, and job/application monitoring.

## Architecture
```text
React (Vite + Tailwind + Axios)
        │  REST JSON + Bearer JWT
        ▼
Spring Security (CorsFilter → JwtAuthenticationFilter → RBAC)
        │
        ▼
Thin Controllers (@Valid DTOs) → @Transactional Services → Spring Data JPA → MySQL 8
                                        │
                                        ├── Local Disk PDF Storage (/uploads/resumes)
                                        └── SMTP Email (JavaMailSender)
```

## Database Schema (12 Normalized Tables)
1. `users`
2. `companies`
3. `candidates` (1:1 with `users`)
4. `recruiters` (1:1 with `users`, N:1 with `companies`)
5. `jobs`
6. `job_skills` (1:N with `jobs`)
7. `resumes` (1:N with `candidates`)
8. `applications` (M:N junction with `UNIQUE(job_id, candidate_id)`)
9. `application_status_history` (audit log)
10. `interviews`
11. `notifications`
12. `password_reset_tokens`

SQL scripts for manual inspection live in `database/`: `01_schema.sql`, `02_seed_data.sql`, and `03_test_queries.sql`.

## Local Setup

### 1. Database
Run `database/01_schema.sql` in MySQL 8 (or let Flyway create tables automatically inside `smarthire_db`).

### 2. Backend (`smarthire-backend/`)
1. Copy `smarthire-backend/.env.example` to `.env` or set environment variables (`DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`).
2. Import `smarthire-backend` into **Eclipse Enterprise** (`File → Import → Maven → Existing Maven Projects`) or run:
   ```bash
   cd smarthire-backend
   mvn spring-boot:run
   ```
3. Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Frontend (`smarthire-frontend/`)
1. Copy `smarthire-frontend/.env.example` to `.env`.
2. Install and run:
   ```bash
   cd smarthire-frontend
   npm install
   npm run dev
   ```
3. Open `http://localhost:5173`.

## Docker Deployment
1. Copy `.env.example` to `.env` at `d:\smarthire\.env` and fill in `DB_PASSWORD`, `JWT_SECRET`, and `ADMIN_PASSWORD`.
2. Start the full stack:
   ```bash
   docker compose up --build -d
   ```

## Demo Workflow
1. **Admin:** Log in with `ADMIN_EMAIL` / `ADMIN_PASSWORD` from `.env` → `/admin/dashboard`.
2. **Recruiter:** Register at `/register` → Create Company → Post a Job → Review Applicants → Schedule Interview.
3. **Candidate:** Register at `/register` → Complete Profile & Upload PDF Resume → Search & Apply → Track Status & Interviews.

## Running Backend Tests
```bash
cd smarthire-backend
mvn test
```

## Future Enhancements
- Cloud S3 object storage for resumes
- Refresh token rotation & Redis rate limiting
- Real-time WebSocket notifications
