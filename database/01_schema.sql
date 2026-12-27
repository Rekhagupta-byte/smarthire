-- =============================================================================
-- SmartHire ATS - Complete MySQL 8 Database Schema
-- File: d:\smarthire\database\01_schema.sql
-- =============================================================================

CREATE DATABASE IF NOT EXISTS smarthire_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smarthire_db;

-- -----------------------------------------------------------------------------
-- 1. users: Central authentication & role table for Candidate, Recruiter, Admin
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('CANDIDATE', 'RECRUITER', 'ADMIN'))
) ENGINE=InnoDB;

CREATE INDEX idx_users_role ON users (role);
CREATE INDEX idx_users_active ON users (is_active);

-- -----------------------------------------------------------------------------
-- 2. companies: Employer organizations managed by recruiters
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    industry VARCHAR(100) NULL,
    website VARCHAR(255) NULL,
    location VARCHAR(150) NOT NULL,
    company_size VARCHAR(50) NULL,
    description TEXT NULL,
    is_verified BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_companies PRIMARY KEY (id),
    CONSTRAINT uk_companies_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE INDEX idx_companies_location ON companies (location);

-- -----------------------------------------------------------------------------
-- 3. candidates: 1-to-1 profile details for users with role = CANDIDATE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS candidates (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    phone VARCHAR(20) NULL,
    location VARCHAR(120) NULL,
    headline VARCHAR(200) NULL,
    summary TEXT NULL,
    total_experience_years DECIMAL(4,1) NOT NULL DEFAULT 0.0,
    skills JSON NULL,
    education JSON NULL,
    work_experience JSON NULL,
    linkedin_url VARCHAR(255) NULL,
    github_url VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_candidates PRIMARY KEY (id),
    CONSTRAINT uk_candidates_user_id UNIQUE (user_id),
    CONSTRAINT chk_candidates_exp CHECK (total_experience_years >= 0.0),
    CONSTRAINT fk_candidates_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_candidates_location ON candidates (location);

-- -----------------------------------------------------------------------------
-- 4. recruiters: 1-to-1 profile for RECRUITER users, linked N-to-1 to companies
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS recruiters (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    company_id BIGINT NULL,
    designation VARCHAR(100) NULL,
    phone VARCHAR(20) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_recruiters PRIMARY KEY (id),
    CONSTRAINT uk_recruiters_user_id UNIQUE (user_id),
    CONSTRAINT fk_recruiters_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_recruiters_company FOREIGN KEY (company_id)
        REFERENCES companies (id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_recruiters_company_id ON recruiters (company_id);

-- -----------------------------------------------------------------------------
-- 5. jobs: Job postings published by recruiters for a company
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    recruiter_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(120) NOT NULL,
    employment_type VARCHAR(30) NOT NULL,
    min_experience INT NOT NULL DEFAULT 0,
    max_experience INT NOT NULL,
    min_salary DECIMAL(12,2) NULL,
    max_salary DECIMAL(12,2) NULL,
    vacancies INT NOT NULL DEFAULT 1,
    application_deadline DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    posted_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_jobs PRIMARY KEY (id),
    CONSTRAINT chk_jobs_emp_type CHECK (employment_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP', 'REMOTE')),
    CONSTRAINT chk_jobs_status CHECK (status IN ('OPEN', 'CLOSED', 'EXPIRED')),
    CONSTRAINT chk_jobs_exp CHECK (min_experience >= 0 AND max_experience >= min_experience),
    CONSTRAINT chk_jobs_salary CHECK (
        (min_salary IS NULL OR min_salary >= 0) AND
        (max_salary IS NULL OR min_salary IS NULL OR max_salary >= min_salary)
    ),
    CONSTRAINT chk_jobs_vacancies CHECK (vacancies >= 1),
    CONSTRAINT fk_jobs_company FOREIGN KEY (company_id)
        REFERENCES companies (id) ON DELETE RESTRICT,
    CONSTRAINT fk_jobs_recruiter FOREIGN KEY (recruiter_id)
        REFERENCES recruiters (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_jobs_company_id ON jobs (company_id);
CREATE INDEX idx_jobs_recruiter_id ON jobs (recruiter_id);
CREATE INDEX idx_jobs_title ON jobs (title);
CREATE INDEX idx_jobs_location ON jobs (location);
CREATE INDEX idx_jobs_emp_type ON jobs (employment_type);
CREATE INDEX idx_jobs_exp ON jobs (min_experience, max_experience);
CREATE INDEX idx_jobs_salary ON jobs (min_salary, max_salary);
CREATE INDEX idx_jobs_deadline ON jobs (application_deadline);
CREATE INDEX idx_jobs_status ON jobs (status);
CREATE INDEX idx_jobs_posted_at ON jobs (posted_at);

-- -----------------------------------------------------------------------------
-- 6. job_skills: Atomic required skills per job (1NF normalization)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS job_skills (
    id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    skill_name VARCHAR(80) NOT NULL,

    CONSTRAINT pk_job_skills PRIMARY KEY (id),
    CONSTRAINT uk_job_skill UNIQUE (job_id, skill_name),
    CONSTRAINT fk_job_skills_job FOREIGN KEY (job_id)
        REFERENCES jobs (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_job_skills_name ON job_skills (skill_name);

-- -----------------------------------------------------------------------------
-- 7. resumes: PDF resume metadata stored per candidate (supports versioning)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS resumes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    candidate_id BIGINT NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL DEFAULT 'application/pdf',
    file_size_bytes BIGINT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_resumes PRIMARY KEY (id),
    CONSTRAINT uk_resumes_stored_name UNIQUE (stored_file_name),
    CONSTRAINT chk_resumes_size CHECK (file_size_bytes > 0),
    CONSTRAINT fk_resumes_candidate FOREIGN KEY (candidate_id)
        REFERENCES candidates (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_resumes_candidate_id ON resumes (candidate_id);
CREATE INDEX idx_resumes_active ON resumes (candidate_id, is_active);

-- -----------------------------------------------------------------------------
-- 8. applications: Resolves Candidate <-> Job M:N relationship
--    Unique constraint uk_app_job_candidate prevents duplicate applications.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    candidate_id BIGINT NOT NULL,
    resume_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    cover_letter TEXT NULL,
    applied_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_applications PRIMARY KEY (id),
    CONSTRAINT uk_app_job_candidate UNIQUE (job_id, candidate_id),
    CONSTRAINT chk_apps_status CHECK (status IN (
        'APPLIED',
        'UNDER_REVIEW',
        'SHORTLISTED',
        'INTERVIEW_SCHEDULED',
        'SELECTED',
        'REJECTED',
        'WITHDRAWN'
    )),
    CONSTRAINT fk_apps_job FOREIGN KEY (job_id)
        REFERENCES jobs (id) ON DELETE RESTRICT,
    CONSTRAINT fk_apps_candidate FOREIGN KEY (candidate_id)
        REFERENCES candidates (id) ON DELETE RESTRICT,
    CONSTRAINT fk_apps_resume FOREIGN KEY (resume_id)
        REFERENCES resumes (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_apps_job_id ON applications (job_id);
CREATE INDEX idx_apps_candidate_id ON applications (candidate_id);
CREATE INDEX idx_apps_status ON applications (status);
CREATE INDEX idx_apps_applied_at ON applications (applied_at);

-- -----------------------------------------------------------------------------
-- 9. application_status_history: Full audit trail of every status transition
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS application_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    previous_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    changed_by_user_id BIGINT NOT NULL,
    remarks VARCHAR(500) NULL,
    changed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_app_status_history PRIMARY KEY (id),
    CONSTRAINT fk_hist_application FOREIGN KEY (application_id)
        REFERENCES applications (id) ON DELETE CASCADE,
    CONSTRAINT fk_hist_changed_by FOREIGN KEY (changed_by_user_id)
        REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_hist_app_id ON application_status_history (application_id);
CREATE INDEX idx_hist_changed_by ON application_status_history (changed_by_user_id);
CREATE INDEX idx_hist_changed_at ON application_status_history (changed_at);

-- -----------------------------------------------------------------------------
-- 10. interviews: Scheduled interviews linked to an application & recruiter
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS interviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    scheduled_by_recruiter_id BIGINT NOT NULL,
    scheduled_at DATETIME(6) NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 45,
    interview_type VARCHAR(30) NOT NULL,
    meeting_details VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    feedback TEXT NULL,
    result VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_interviews PRIMARY KEY (id),
    CONSTRAINT chk_interviews_duration CHECK (duration_minutes >= 15 AND duration_minutes <= 480),
    CONSTRAINT chk_interviews_type CHECK (interview_type IN ('ONLINE', 'IN_PERSON', 'PHONE')),
    CONSTRAINT chk_interviews_status CHECK (status IN ('SCHEDULED', 'RESCHEDULED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_interviews_result CHECK (result IN ('PENDING', 'PASSED', 'FAILED')),
    CONSTRAINT fk_interviews_application FOREIGN KEY (application_id)
        REFERENCES applications (id) ON DELETE CASCADE,
    CONSTRAINT fk_interviews_recruiter FOREIGN KEY (scheduled_by_recruiter_id)
        REFERENCES recruiters (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_interviews_app_id ON interviews (application_id);
CREATE INDEX idx_interviews_recruiter_id ON interviews (scheduled_by_recruiter_id);
CREATE INDEX idx_interviews_scheduled_at ON interviews (scheduled_at);
CREATE INDEX idx_interviews_status ON interviews (status);

-- -----------------------------------------------------------------------------
-- 11. notifications: In-app + email tracking notifications for users
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(40) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    email_sent BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_notifications PRIMARY KEY (id),
    CONSTRAINT chk_notifications_type CHECK (type IN (
        'APPLICATION_SUBMITTED',
        'STATUS_UPDATED',
        'INTERVIEW_SCHEDULED',
        'INTERVIEW_RESCHEDULED',
        'INTERVIEW_CANCELLED'
    )),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_notif_user_read ON notifications (user_id, is_read);
CREATE INDEX idx_notif_created_at ON notifications (created_at);

-- -----------------------------------------------------------------------------
-- 12. password_reset_tokens: Single-use hashed tokens for password recovery
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    is_used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_password_reset_tokens PRIMARY KEY (id),
    CONSTRAINT uk_prt_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_prt_user_id ON password_reset_tokens (user_id);
CREATE INDEX idx_prt_expires_at ON password_reset_tokens (expires_at);
