-- =====================================================================
-- Smart Job & Placement Management System  -  MySQL 8 schema
-- Use this OR let Hibernate create tables (spring.jpa.hibernate.ddl-auto=update).
-- If you run this script, set spring.jpa.hibernate.ddl-auto=none.
-- All timestamps are stored in UTC.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS placement_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_db;

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,              -- BCrypt hash only
    role          VARCHAR(20)  NOT NULL,              -- STUDENT | RECRUITER | ADMIN
    active        BIT(1)       NOT NULL DEFAULT 1,
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('STUDENT','RECRUITER','ADMIN'))
) ENGINE=InnoDB;

CREATE TABLE student_profiles (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    phone           VARCHAR(255),
    college         VARCHAR(255),
    degree          VARCHAR(255),
    graduation_year INT,
    skills          VARCHAR(500),                      -- comma separated (v1)
    resume_path     VARCHAR(500),
    CONSTRAINT uk_student_user UNIQUE (user_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE recruiter_profiles (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT NOT NULL,
    company_name  VARCHAR(255),
    contact_phone VARCHAR(255),
    CONSTRAINT uk_recruiter_user UNIQUE (user_id),
    CONSTRAINT fk_recruiter_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE jobs (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id     BIGINT       NOT NULL,
    title            VARCHAR(255) NOT NULL,
    company_name     VARCHAR(255),
    description      TEXT,
    location         VARCHAR(255),
    salary_min       DOUBLE,                           -- LPA
    salary_max       DOUBLE,
    experience_level VARCHAR(255),                     -- e.g. Fresher, 1-3 years
    job_type         VARCHAR(20),                      -- FULL_TIME | PART_TIME | INTERNSHIP | CONTRACT
    skills           VARCHAR(500),
    last_date        DATE,
    status           VARCHAR(20)  NOT NULL DEFAULT 'OPEN',   -- OPEN | CLOSED
    created_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_jobs_recruiter FOREIGN KEY (recruiter_id) REFERENCES users(id),
    CONSTRAINT ck_jobs_status CHECK (status IN ('OPEN','CLOSED')),
    CONSTRAINT ck_jobs_salary CHECK (salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max)
) ENGINE=InnoDB;
CREATE INDEX idx_jobs_status   ON jobs(status);
CREATE INDEX idx_jobs_location ON jobs(location);
CREATE INDEX idx_jobs_recruiter ON jobs(recruiter_id);

CREATE TABLE applications (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id  BIGINT      NOT NULL,
    job_id      BIGINT      NOT NULL,
    applied_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    status      VARCHAR(20) NOT NULL DEFAULT 'APPLIED',  -- APPLIED|SHORTLISTED|INTERVIEW|SELECTED|REJECTED
    resume_path VARCHAR(500),
    CONSTRAINT uk_application_student_job UNIQUE (student_id, job_id),   -- apply only once
    CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_app_job     FOREIGN KEY (job_id)     REFERENCES jobs(id),
    CONSTRAINT ck_app_status CHECK (status IN ('APPLIED','SHORTLISTED','INTERVIEW','SELECTED','REJECTED'))
) ENGINE=InnoDB;
CREATE INDEX idx_app_job ON applications(job_id);

CREATE TABLE questions (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_text  TEXT         NOT NULL,
    option_a       VARCHAR(255) NOT NULL,
    option_b       VARCHAR(255) NOT NULL,
    option_c       VARCHAR(255) NOT NULL,
    option_d       VARCHAR(255) NOT NULL,
    correct_option CHAR(1)      NOT NULL,
    category       VARCHAR(255),                       -- Quantitative, Logical Reasoning, Verbal, Java, SQL
    difficulty     VARCHAR(255),
    CONSTRAINT ck_question_correct CHECK (correct_option IN ('A','B','C','D'))
) ENGINE=InnoDB;

CREATE TABLE tests (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(255) NOT NULL,
    description      VARCHAR(1000),
    duration_minutes INT          NOT NULL DEFAULT 30,
    active           BIT(1)       NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE test_questions (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id     BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    marks       INT    NOT NULL DEFAULT 1,
    CONSTRAINT uk_test_question UNIQUE (test_id, question_id),
    CONSTRAINT fk_tq_test     FOREIGN KEY (test_id)     REFERENCES tests(id) ON DELETE CASCADE,
    CONSTRAINT fk_tq_question FOREIGN KEY (question_id) REFERENCES questions(id)
) ENGINE=InnoDB;

CREATE TABLE test_attempts (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id      BIGINT      NOT NULL,
    student_id   BIGINT      NOT NULL,
    started_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    submitted_at DATETIME(6),
    score        INT         NOT NULL DEFAULT 0,
    total_marks  INT         NOT NULL DEFAULT 0,
    status       VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',   -- IN_PROGRESS | SUBMITTED
    CONSTRAINT fk_attempt_test    FOREIGN KEY (test_id)    REFERENCES tests(id),
    CONSTRAINT fk_attempt_student FOREIGN KEY (student_id) REFERENCES users(id)
) ENGINE=InnoDB;
CREATE INDEX idx_attempt_student ON test_attempts(student_id);

CREATE TABLE test_answers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id      BIGINT  NOT NULL,
    question_id     BIGINT  NOT NULL,
    selected_option CHAR(1),
    is_correct      BIT(1)  NOT NULL,
    CONSTRAINT fk_answer_attempt  FOREIGN KEY (attempt_id)  REFERENCES test_attempts(id) ON DELETE CASCADE,
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES questions(id)
) ENGINE=InnoDB;

CREATE TABLE interviews (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT      NOT NULL,
    scheduled_at   DATETIME(6) NOT NULL,
    interview_type VARCHAR(50),                        -- Technical, HR, ...
    meeting_link   VARCHAR(500),
    status         VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',   -- SCHEDULED | COMPLETED | CANCELLED
    CONSTRAINT fk_interview_application FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    message    VARCHAR(500) NOT NULL,
    type       VARCHAR(40),
    read_at    DATETIME(6),
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
CREATE INDEX idx_notifications_user ON notifications(user_id);
