-- =============================================================================
-- SmartHire ATS - Verification & Practice SQL Queries
-- File: d:\smarthire\database\03_test_queries.sql
-- =============================================================================

USE smarthire_db;

-- 1. Verify all 12 tables and row counts
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'companies', COUNT(*) FROM companies
UNION ALL SELECT 'recruiters', COUNT(*) FROM recruiters
UNION ALL SELECT 'candidates', COUNT(*) FROM candidates
UNION ALL SELECT 'jobs', COUNT(*) FROM jobs
UNION ALL SELECT 'job_skills', COUNT(*) FROM job_skills
UNION ALL SELECT 'resumes', COUNT(*) FROM resumes
UNION ALL SELECT 'applications', COUNT(*) FROM applications
UNION ALL SELECT 'application_status_history', COUNT(*) FROM application_status_history
UNION ALL SELECT 'interviews', COUNT(*) FROM interviews
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications
UNION ALL SELECT 'password_reset_tokens', COUNT(*) FROM password_reset_tokens;

-- 2. Search OPEN jobs with company name and required skills aggregated
SELECT
    j.id AS job_id,
    j.title,
    c.name AS company_name,
    j.location,
    j.employment_type,
    j.min_salary,
    j.max_salary,
    GROUP_CONCAT(js.skill_name ORDER BY js.skill_name SEPARATOR ', ') AS required_skills
FROM jobs j
INNER JOIN companies c ON j.company_id = c.id
LEFT JOIN job_skills js ON j.id = js.job_id
WHERE j.status = 'OPEN'
  AND j.application_deadline >= CURDATE()
GROUP BY j.id, j.title, c.name, j.location, j.employment_type, j.min_salary, j.max_salary
ORDER BY j.posted_at DESC;

-- 3. Filter jobs requiring a specific skill (e.g., 'React')
SELECT DISTINCT j.id, j.title, c.name AS company_name, j.location
FROM jobs j
INNER JOIN companies c ON j.company_id = c.id
INNER JOIN job_skills js ON j.id = js.job_id
WHERE js.skill_name = 'React'
  AND j.status = 'OPEN';

-- 4. View all applicants for Job #1 with their resume and current status
SELECT
    a.id AS application_id,
    u.full_name AS candidate_name,
    u.email AS candidate_email,
    ca.total_experience_years,
    r.original_file_name AS submitted_resume,
    a.status,
    a.applied_at
FROM applications a
INNER JOIN candidates ca ON a.candidate_id = ca.id
INNER JOIN users u ON ca.user_id = u.id
INNER JOIN resumes r ON a.resume_id = r.id
WHERE a.job_id = 1
ORDER BY a.applied_at DESC;

-- 5. Audit trail for Application #1 (who changed each status and when)
SELECT
    h.id,
    h.previous_status,
    h.new_status,
    u.full_name AS changed_by,
    u.role AS changed_by_role,
    h.remarks,
    h.changed_at
FROM application_status_history h
INNER JOIN users u ON h.changed_by_user_id = u.id
WHERE h.application_id = 1
ORDER BY h.changed_at ASC;

-- 6. Recruiter dashboard summary: application counts grouped by status
SELECT
    j.title AS job_title,
    a.status,
    COUNT(a.id) AS total_applications
FROM jobs j
LEFT JOIN applications a ON j.id = a.job_id
WHERE j.recruiter_id = 1
GROUP BY j.id, j.title, a.status;

-- 7. Candidate upcoming interviews view
SELECT
    i.id AS interview_id,
    j.title AS job_title,
    c.name AS company_name,
    i.scheduled_at,
    i.duration_minutes,
    i.interview_type,
    i.meeting_details,
    i.status
FROM interviews i
INNER JOIN applications a ON i.application_id = a.id
INNER JOIN jobs j ON a.job_id = j.id
INNER JOIN companies c ON j.company_id = c.id
WHERE a.candidate_id = 1
ORDER BY i.scheduled_at ASC;

-- 8. Constraint Test (Run manually to verify database safety - SHOULD FAIL!)
-- Uncomment the line below to confirm MySQL rejects duplicate applications:
-- INSERT INTO applications (job_id, candidate_id, resume_id, status) VALUES (1, 1, 1, 'APPLIED');
-- Expected Error: Duplicate entry '1-1' for key 'applications.uk_app_job_candidate'
