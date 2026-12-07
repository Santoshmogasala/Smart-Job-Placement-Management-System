# Smart Job & Placement Management System

React.js · Spring Boot 3 (Java 17) · Spring Security + JWT · Spring Data JPA/Hibernate · MySQL 8

```
smart-job-placement/
├── backend/    Spring Boot REST API  (controller / service / repository / entity / dto / security / exception / config)
├── frontend/   React (Vite) app      (components / pages / services / context / routes)
└── database/   schema.sql + ER_DIAGRAM.md
```

## 1. Database
Install MySQL 8. The backend creates the `placement_db` database and tables automatically on first start
(`spring.jpa.hibernate.ddl-auto=update`).
To create tables manually instead, run `database/schema.sql` and set `spring.jpa.hibernate.ddl-auto=none`.

## 2. Backend
```bash
cd backend
# set your MySQL credentials (or edit src/main/resources/application.properties)
export DB_USER=root DB_PASSWORD=yourpassword
export JWT_SECRET="a-long-random-secret-of-at-least-32-characters"
mvn spring-boot:run          # http://localhost:8080
mvn test                     # integration test of the whole flow (uses in-memory H2)
```
On first start an admin and a sample aptitude test are seeded:
**admin@placement.com / Admin@123** (change it in `application.properties`).

## 3. Frontend
```bash
cd frontend
npm install
npm run dev                  # http://localhost:5173
```
API URL is in `frontend/.env` (`VITE_API_URL`). CORS origins are in `app.cors.allowed-origins`.

## Roles & features
| Role | Can do |
|------|--------|
| Student | register/profile, search & filter jobs, apply once per job, track status, take timed aptitude tests, view interviews & notifications |
| Recruiter | post/edit/close jobs, view applicants, shortlist/reject/select, schedule interviews, manage questions & tests |
| Admin | everything recruiters can + user activate/deactivate + platform stats |

Application workflow: `APPLIED → SHORTLISTED → INTERVIEW → SELECTED`, `REJECTED` from any non-final stage
(invalid transitions are rejected by the server).

## REST API
| Method | Endpoint | Role |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | public |
| GET | /api/auth/me | any |
| GET/PUT | /api/profile/student, /api/profile/recruiter | student / recruiter |
| GET | /api/jobs?q&location&experience&jobType&skills&minSalary&page&size | any |
| GET | /api/jobs/{id} · /api/jobs/mine | any · recruiter/admin |
| POST/PUT/DELETE | /api/jobs, /api/jobs/{id} (DELETE closes), PATCH /api/jobs/{id}/reopen | recruiter/admin (owner) |
| POST | /api/jobs/{id}/applications | student |
| GET | /api/jobs/{id}/applications | owner recruiter/admin |
| GET | /api/applications/me | student |
| PATCH | /api/applications/{id}/status | owner recruiter/admin |
| POST | /api/applications/{id}/interviews · GET /api/interviews/me | recruiter/admin · any |
| GET/POST/PUT/DELETE | /api/questions | recruiter/admin |
| GET/POST/PUT | /api/tests | list: any; write: recruiter/admin |
| POST | /api/tests/{id}/attempts · /api/attempts/{id}/submit · GET /api/attempts/me | student |
| GET | /api/notifications/me, /me/unread-count · PATCH /{id}/read, /read-all | any |
| GET | /api/dashboard/me | any |
| GET/PATCH | /api/admin/users, /api/admin/users/{id}/active | admin |

## Security notes
BCrypt password hashes · stateless JWT · role checks with `@PreAuthorize` · ownership checks in services ·
correct test answers are never sent to the browser before submission · server-side validation + unified JSON errors.
Resumes are stored as links (file upload is a natural next step).
