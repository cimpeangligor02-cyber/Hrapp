# HR Employee Profile (Single-page app served by Spring Boot)

A **single IntelliJ-importable Spring Boot Maven project** that serves a small **single-page app** (plain HTML/JS)
from `src/main/resources/static/` and exposes a REST API secured by **JWT**.

## Run (IntelliJ)
1. Open the folder in IntelliJ as a Maven project.
2. Run `com.example.hr.HrApplication`.
3. Open: http://localhost:8080

## Demo users
- `manager` / `pass` (role: MANAGER)
- `alice` / `pass` (role: EMPLOYEE)
- `bob` / `pass` (role: EMPLOYEE)

## Optional: AI feedback polish (HuggingFace)
Set environment variable:
- `HF_TOKEN` (your HuggingFace Inference API token)

Optional model:
- `HF_MODEL` (default: `google/flan-t5-small`)

If no token is set, polishing is a safe no-op.

## Endpoints
- `POST /api/auth/login` -> JWT
- `GET /api/employees` -> directory (non-sensitive)
- `GET /api/employees/{id}` -> full for owner/manager, non-sensitive for coworker
- `PUT /api/employees/{id}` -> owner/manager only
- `POST /api/employees/{id}/feedback` -> coworker can leave feedback (optionally AI-polish)
- `GET /api/employees/{id}/feedback` -> owner/manager only
- `POST /api/absences` -> employee requests absence for self
- `GET /api/absences/mine` -> employee's absences
