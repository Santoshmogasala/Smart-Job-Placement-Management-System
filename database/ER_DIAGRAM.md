# Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| STUDENT_PROFILES : "has (STUDENT)"
    USERS ||--o| RECRUITER_PROFILES : "has (RECRUITER)"
    USERS ||--o{ JOBS : "posts (recruiter)"
    USERS ||--o{ APPLICATIONS : "submits (student)"
    JOBS  ||--o{ APPLICATIONS : "receives"
    APPLICATIONS ||--o{ INTERVIEWS : "scheduled for"
    TESTS ||--o{ TEST_QUESTIONS : contains
    QUESTIONS ||--o{ TEST_QUESTIONS : "used in"
    TESTS ||--o{ TEST_ATTEMPTS : "attempted as"
    USERS ||--o{ TEST_ATTEMPTS : takes
    TEST_ATTEMPTS ||--o{ TEST_ANSWERS : records
    QUESTIONS ||--o{ TEST_ANSWERS : "answered in"
    USERS ||--o{ NOTIFICATIONS : receives
```

## Key constraints
- `users.email` UNIQUE; passwords stored as BCrypt hashes.
- `applications (student_id, job_id)` UNIQUE – a student can apply to a job only once.
- `test_questions (test_id, question_id)` UNIQUE.
- `student_profiles.user_id` / `recruiter_profiles.user_id` UNIQUE (one profile per user).
- Status columns are constrained to the allowed workflow values.

## Application status workflow
`APPLIED → SHORTLISTED → INTERVIEW → SELECTED`, and `REJECTED` from any non-final stage.
