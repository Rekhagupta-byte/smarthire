-- =============================================================================
-- SmartHire ATS - Sample Seed Data for Testing & Verification
-- File: d:\smarthire\database\02_seed_data.sql
-- Note: Password hash below is a sample BCrypt hash (never store plain text!).
-- =============================================================================

USE smarthire_db;

-- Run inside a transaction so either all seed records succeed or none do
START TRANSACTION;

-- 1. Users (1 Admin, 2 Recruiters, 3 Candidates)
INSERT INTO users (id, full_name, email, password_hash, role, is_active) VALUES
(1, 'Platform Admin', 'admin@smarthire.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L/J7B9P2R6F4X8bO9zM3n1Q2W3eK', 'ADMIN', TRUE),
(2, 'Ananya Sharma', 'ananya.sharma@technova.in', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L/J7B9P2R6F4X8bO9zM3n1Q2W3eK', 'RECRUITER', TRUE),
(3, 'Vikram Nair', 'vikram.nair@cloudpulse.io', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L/J7B9P2R6F4X8bO9zM3n1Q2W3eK', 'RECRUITER', TRUE),
(4, 'Rohan Verma', 'rohan.verma@gmail.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L/J7B9P2R6F4X8bO9zM3n1Q2W3eK', 'CANDIDATE', TRUE),
(5, 'Priya Iyer', 'priya.iyer@gmail.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L/J7B9P2R6F4X8bO9zM3n1Q2W3eK', 'CANDIDATE', TRUE),
(6, 'Arjun Mehta', 'arjun.mehta@gmail.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5L/J7B9P2R6F4X8bO9zM3n1Q2W3eK', 'CANDIDATE', TRUE);

-- 2. Companies
INSERT INTO companies (id, name, industry, website, location, company_size, description, is_verified) VALUES
(1, 'TechNova Solutions', 'Software & SaaS', 'https://technova.example.com', 'Bengaluru, India', '201-500', 'Enterprise cloud and Java backend engineering firm.', TRUE),
(2, 'CloudPulse Systems', 'FinTech', 'https://cloudpulse.example.com', 'Pune, India', '51-200', 'Modern payment infrastructure and analytics platform.', TRUE);

-- 3. Recruiters
INSERT INTO recruiters (id, user_id, company_id, designation, phone) VALUES
(1, 2, 1, 'Senior Technical Recruiter', '+91-9876500001'),
(2, 3, 2, 'Talent Acquisition Lead', '+91-9876500002');

-- 4. Candidates
INSERT INTO candidates (
    id, user_id, phone, location, headline, summary, total_experience_years,
    skills, education, work_experience, linkedin_url, github_url
) VALUES
(
    1, 4, '+91-9811111111', 'Bengaluru, India',
    'Java Full Stack Developer | Spring Boot & React',
    'Built REST APIs using Spring Boot 3, JPA, MySQL, and React dashboards.',
    1.5,
    JSON_ARRAY('Java', 'Spring Boot', 'MySQL', 'React', 'Docker'),
    JSON_ARRAY(JSON_OBJECT('degree', 'B.Tech Computer Science', 'institution', 'VTU', 'year', 2024)),
    JSON_ARRAY(JSON_OBJECT('company', 'CodeCraft Labs', 'role', 'Junior Java Developer', 'years', '2024-2026')),
    'https://linkedin.com/in/rohanverma',
    'https://github.com/rohanverma'
),
(
    2, 5, '+91-9822222222', 'Pune, India',
    'Backend Java Engineer | Hibernate & SQL',
    'Focused on scalable REST services, Spring Security, and unit testing.',
    2.0,
    JSON_ARRAY('Java', 'Spring Security', 'Hibernate', 'MySQL', 'JUnit 5'),
    JSON_ARRAY(JSON_OBJECT('degree', 'MCA', 'institution', 'Pune University', 'year', 2023)),
    JSON_ARRAY(JSON_OBJECT('company', 'FinEdge Tech', 'role', 'Associate Software Engineer', 'years', '2024-2026')),
    'https://linkedin.com/in/priyaiyer',
    'https://github.com/priyaiyer'
),
(
    3, 6, '+91-9833333333', 'Mumbai, India',
    'Fresher Java Full Stack Learner',
    'Strong fundamentals in Core Java, JDBC, SQL, and React.',
    0.0,
    JSON_ARRAY('Java', 'SQL', 'HTML', 'CSS', 'React'),
    JSON_ARRAY(JSON_OBJECT('degree', 'B.Sc IT', 'institution', 'Mumbai University', 'year', 2026)),
    JSON_ARRAY(),
    'https://linkedin.com/in/arjunmehta',
    'https://github.com/arjunmehta'
);

-- 5. Jobs
INSERT INTO jobs (
    id, company_id, recruiter_id, title, description, location, employment_type,
    min_experience, max_experience, min_salary, max_salary, vacancies, application_deadline, status
) VALUES
(
    1, 1, 1,
    'Java Full Stack Developer',
    'Develop and maintain enterprise recruitment APIs with Spring Boot 3, MySQL 8, and React.',
    'Bengaluru, India', 'FULL_TIME', 0, 3, 500000.00, 900000.00, 3, '2027-03-31', 'OPEN'
),
(
    2, 1, 1,
    'Backend Java Engineer',
    'Design secure REST microservices and optimize MySQL database queries.',
    'Remote', 'REMOTE', 1, 4, 700000.00, 1200000.00, 2, '2027-02-28', 'OPEN'
),
(
    3, 2, 2,
    'Junior Spring Boot Intern',
    '6-month paid internship building internal financial reporting tools.',
    'Pune, India', 'INTERNSHIP', 0, 1, 240000.00, 360000.00, 4, '2027-01-31', 'OPEN'
);

-- 6. Job Skills
INSERT INTO job_skills (job_id, skill_name) VALUES
(1, 'Java'),
(1, 'Spring Boot'),
(1, 'MySQL'),
(1, 'React'),
(2, 'Java'),
(2, 'Spring Security'),
(2, 'Hibernate'),
(2, 'Docker'),
(3, 'Java'),
(3, 'SQL');

-- 7. Resumes
INSERT INTO resumes (id, candidate_id, original_file_name, stored_file_name, file_path, content_type, file_size_bytes, is_active) VALUES
(1, 1, 'Rohan_Verma_Java_Resume.pdf', 'c1-a91f4d20-rohan.pdf', '/uploads/resumes/c1-a91f4d20-rohan.pdf', 'application/pdf', 245760, TRUE),
(2, 2, 'Priya_Iyer_Backend_CV.pdf', 'c2-b82e1c11-priya.pdf', '/uploads/resumes/c2-b82e1c11-priya.pdf', 'application/pdf', 312400, TRUE);

-- 8. Applications
INSERT INTO applications (id, job_id, candidate_id, resume_id, status, cover_letter) VALUES
(1, 1, 1, 1, 'INTERVIEW_SCHEDULED', 'Excited to contribute my Spring Boot and React experience to TechNova.'),
(2, 1, 2, 2, 'SHORTLISTED', 'I have 2 years of experience building secure Java and Hibernate APIs.'),
(3, 3, 1, 1, 'APPLIED', 'Interested in learning financial domain systems.');

-- 9. Application Status History
INSERT INTO application_status_history (application_id, previous_status, new_status, changed_by_user_id, remarks) VALUES
(1, NULL, 'APPLIED', 4, 'Candidate submitted application'),
(1, 'APPLIED', 'UNDER_REVIEW', 2, 'Profile matches Java & React requirements'),
(1, 'UNDER_REVIEW', 'SHORTLISTED', 2, 'Strong project portfolio'),
(1, 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 2, 'Technical round scheduled'),
(2, NULL, 'APPLIED', 5, 'Candidate submitted application'),
(2, 'APPLIED', 'SHORTLISTED', 2, 'Good backend and testing experience'),
(3, NULL, 'APPLIED', 4, 'Candidate submitted application');

-- 10. Interviews
INSERT INTO interviews (
    id, application_id, scheduled_by_recruiter_id, scheduled_at, duration_minutes,
    interview_type, meeting_details, status, feedback, result
) VALUES
(
    1, 1, 1, '2026-12-22 11:00:00.000000', 45,
    'ONLINE', 'https://meet.google.com/abc-defg-hij', 'SCHEDULED', NULL, 'PENDING'
);

-- 11. Notifications
INSERT INTO notifications (user_id, type, title, message, is_read, email_sent) VALUES
(4, 'APPLICATION_SUBMITTED', 'Application Received', 'Your application for Java Full Stack Developer at TechNova Solutions was submitted.', TRUE, TRUE),
(4, 'INTERVIEW_SCHEDULED', 'Interview Scheduled', 'Your ONLINE interview for Java Full Stack Developer is scheduled on 2026-12-22 at 11:00 AM.', FALSE, TRUE),
(5, 'STATUS_UPDATED', 'Application Shortlisted', 'Your application for Java Full Stack Developer has been shortlisted.', FALSE, TRUE);

-- 12. Password Reset Token (Example expired/unused record)
INSERT INTO password_reset_tokens (user_id, token_hash, expires_at, is_used) VALUES
(6, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', '2026-12-16 22:00:00.000000', FALSE);

COMMIT;
