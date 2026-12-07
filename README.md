# CareSync — Hospital Management System

This folder contains the integrated CareSync project:

- `backend/hms-backend` — Java 21, Spring Boot REST API, Spring Security/JWT, Spring Data JPA and PostgreSQL.
- `frontend/caresync-frontend` — Next.js 15 frontend with landing page, login and live role-aware dashboards.

## Run the full project locally

### 1. Start the backend and database

Install Docker Desktop, then open a terminal in `backend/hms-backend` and run:

```bash
docker compose up --build -d
```

This starts PostgreSQL and the Spring Boot API. PostgreSQL data is stored in the named Docker volume `hms-postgres-data`, so it survives container restarts. The API should be available at <http://localhost:8080>.

Check the API:

```text
http://localhost:8080/api/health
```

### 2. Start the frontend

Open another terminal in `frontend/caresync-frontend`. Create `.env.local` from `.env.example` (or create it manually) with:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
```

Then run:

```bash
npm install
npm run dev
```

Open <http://localhost:3000>.

### 3. Sign in

The backend seeds these local demo accounts when `SEED_DEMO_DATA=true`:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@hospital.local` | `Admin123!` |
| Doctor | `doctor@hospital.local` | `Doctor123!` |
| Patient | `patient@hospital.local` | `Patient123!` |

These are local testing credentials only. Do not deploy them or keep demo seeding enabled in production.

## What is integrated

- JWT login and current-user session restoration.
- Bearer token attachment for authenticated API requests.
- Logout clears the locally stored token.
- Role-based dashboards fetch real Admin, Doctor, or Patient summary statistics.
- Dashboards fetch appointment lists from the matching protected endpoint.
- API/network/authorization errors are displayed to the user.

The backend also exposes CRUD endpoints for patients, doctors, departments, appointments, prescriptions and medical records. The supplied frontend is currently an integrated landing/login/dashboard experience; full CRUD screens for every module remain to be built.

## Configuration notes

Backend environment variables are documented in `backend/hms-backend/.env.example`. The default local Docker Compose configuration uses a persistent PostgreSQL named volume and allows the local frontend origin `http://localhost:3000`.

For deployment, set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, a fresh random `APP_JWT_SECRET`, `APP_JWT_EXPIRATION_MINUTES`, and `CORS_ALLOWED_ORIGINS`. Also set the frontend's `NEXT_PUBLIC_API_URL` to the deployed backend origin and rebuild the frontend. Do not use the bundled demo JWT secret or default database password in production.

## Authentication note

This API uses stateless JWT bearer authentication. The frontend stores the token in `localStorage` when “Remember me” is enabled and `sessionStorage` otherwise. This is convenient for a student project, but a production application should use a backend-for-frontend with HttpOnly Secure cookies and appropriate token rotation/revocation.
