# CareSync Frontend

Responsive Next.js 15 App Router frontend for the CareSync Hospital Management System.

## What is connected

- Login calls the Spring Boot `POST /api/auth/login` endpoint.
- The returned JWT is sent on protected requests as `Authorization: Bearer <token>`.
- The current-user check calls `GET /api/auth/me` when the app loads.
- Logout removes the browser-stored JWT (the backend uses stateless JWTs and does not expose a token-revocation endpoint).
- The Patient, Doctor, and Admin dashboards load their own live statistics and appointment rows from the Spring Boot API.
- API errors are shown in the interface instead of replacing real data with mock values.

## Requirements

- Node.js 20.9 or newer
- npm
- The CareSync Spring Boot API and PostgreSQL database running

## Configure and run

Create `.env.local` from `.env.example` and set the backend origin. Do not add `/api` to the end:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
```

Then run:

```bash
npm install
npm run dev
```

Open <http://localhost:3000>.

## Demo accounts

These accounts are created by the backend when `SEED_DEMO_DATA=true`:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@hospital.local` | `Admin123!` |
| Doctor | `doctor@hospital.local` | `Doctor123!` |
| Patient | `patient@hospital.local` | `Patient123!` |

Use these credentials only for local development.

## Build

```bash
npm run build
npm start
```

## Notes

- The `Remember me` option chooses `localStorage` (remembered) or `sessionStorage` (current browser tab/session) for the returned JWT. The backend token expires after the configured JWT expiry (24 hours by default). For production, prefer a backend-for-frontend with an HttpOnly Secure cookie and token revocation/refresh handling.
- The dashboards currently provide live summary data and recent appointments. The API includes CRUD endpoints for patients, doctors, departments, appointments, prescriptions and medical records, but this frontend package does not yet include full CRUD management screens for every module.
- The landing/login artwork uses CSS placeholders; no external image assets are required for the app to run.
