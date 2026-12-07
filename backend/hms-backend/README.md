# Hospital Management System — Backend

A Java 21 + Spring Boot + PostgreSQL REST API for the Hospital Management System course project. The code is organized into controllers, services, repositories, entities, DTOs, security, and exception handling.

## What is included

- Patient, Doctor, and Admin accounts using JPA inheritance (`User` is the base class; the three role classes extend it).
- JWT login, BCrypt password hashing, role-based route permissions, and configurable CORS.
- PostgreSQL persistence using Spring Data JPA / Hibernate.
- Patient and doctor profiles, departments, appointments, prescriptions, and medical records.
- Appointment time-conflict checks and status transitions.
- Soft deactivation for users, departments, prescriptions, and medical records rather than indiscriminate deletion.
- Admin dashboard counts.
- Demo-account seeding for local development.
- A small Next.js API helper example in `frontend-example/hms-api.ts`.

## Requirements

- Java 21
- Maven 3.9+
- Docker Desktop (or a local PostgreSQL 16/17 installation)

## 1. Start PostgreSQL

From the backend directory, the easiest way to start both PostgreSQL and the Spring Boot API is:

```bash
docker compose up --build
```

This creates a local database named `hospital_db` with local-only credentials `hms` / `hms_local_password`, builds the API image, waits for PostgreSQL to become healthy, and starts the backend on `http://localhost:8080`. Data is stored in the named Docker volume `hms-postgres-data`, so stopping or rebuilding containers does not remove the database.

To start only PostgreSQL and run Spring Boot from your IDE or Maven, use:

```bash
docker compose up -d postgres
```

## 2. Configure environment variables

Copy `.env.example` to `.env` as a reference. Spring Boot does not automatically load a `.env` file, so either set the variables in your terminal/IDE run configuration or use the defaults in `application.yml` for local development.

Default local database settings:

```text
DB_URL=jdbc:postgresql://localhost:5432/hospital_db
DB_USERNAME=hms
DB_PASSWORD=hms_local_password
```

The included JWT key and demo credentials are for local testing only. Replace them before deployment. Generate a new JWT key with:

```bash
openssl rand -base64 32
```

Set the output as `APP_JWT_SECRET`.

## 3. Run the backend

When running PostgreSQL in Docker and the backend on your computer:

```bash
mvn spring-boot:run
```

Or use `docker compose up --build` from Step 1 to run both services in containers. The API starts at `http://localhost:8080`. The first startup creates/updates the database tables through Hibernate and inserts demo data if `SEED_DEMO_DATA=true`.

Health check:

```text
GET http://localhost:8080/api/health
```

This simple application health endpoint does not require authentication.

## 4. Demo login accounts

These accounts are inserted only when `SEED_DEMO_DATA=true` and the email does not already exist.

| Role | Email | Password |
|---|---|---|
| Admin | `admin@hospital.local` | `Admin123!` |
| Doctor | `doctor@hospital.local` | `Doctor123!` |
| Patient | `patient@hospital.local` | `Patient123!` |

Do not use these credentials in a real deployment. Do not enable demo seeding in production.

## 5. Connect the Next.js frontend

The supplied CareSync frontend is already wired to this API. In `frontend/caresync-frontend/.env.local`, set the backend origin (do not append `/api`):

```text
NEXT_PUBLIC_API_URL=http://localhost:8080
```

The frontend sends the JWT returned from `POST /api/auth/login` on protected requests:

```text
Authorization: Bearer <token>
```

The backend allows `http://localhost:3000` by default. To allow another frontend origin, set `CORS_ALLOWED_ORIGINS` to its exact origin, for example:

```text
CORS_ALLOWED_ORIGINS=https://your-frontend.vercel.app
```

For multiple origins, separate them with commas. The frontend currently connects login/current-user checks, role-specific dashboard statistics, and appointments. Other CRUD routes are available in the API, but complete management screens for every entity are not included in this frontend yet.

The API is stateless: frontend logout clears the browser's stored JWT. It does not revoke a token already issued; that token remains valid until its configured expiry.

## 6. Main API routes

All protected routes require a valid Bearer token unless stated otherwise.

| Method | Route | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a patient and return a JWT |
| POST | `/api/auth/login` | Public | Login and return a JWT |
| GET | `/api/auth/me` | Authenticated | Current user's basic information |
| GET | `/api/doctors` | Public | List active doctors; optional `search` and `departmentId` |
| GET | `/api/doctors/{id}` | Public | Doctor details |
| GET/POST/PUT/DELETE | `/api/doctors` | Admin for writes | Doctor management (delete is soft deactivation) |
| GET | `/api/departments` | Public | List active departments |
| POST/PUT/DELETE | `/api/departments` | Admin | Department management (delete is soft deactivation) |
| GET/POST/PUT/DELETE | `/api/patients` | Admin | Patient management (delete is soft deactivation) |
| GET/PUT | `/api/patients/me` | Patient | Patient profile |
| GET | `/api/patients/dashboard` | Patient | Patient dashboard statistics |
| POST | `/api/appointments` | Patient | Book an appointment |
| GET | `/api/appointments/me` | Patient/Doctor/Admin | Role-filtered appointments |
| GET | `/api/appointments` | Admin | All appointments |
| PATCH | `/api/appointments/{id}/status` | Assigned Doctor/Admin | Change appointment status |
| PATCH | `/api/appointments/{id}/cancel` | Patient/Admin | Cancel appointment |
| GET/POST/PUT/DELETE | `/api/prescriptions` | Authenticated; writes Doctor/Admin | Prescription management; delete is soft |
| GET/POST/PUT/DELETE | `/api/medical-records` | Authenticated; writes Doctor/Admin | Medical-record management; delete is soft |
| GET | `/api/admin/dashboard` | Admin | Hospital statistics |
| GET | `/api/doctors/dashboard` | Doctor | Doctor dashboard statistics |

`POST /api/medical-records` expects `patientId`, `title`, `recordType`, and `description`; admins must also provide `doctorId` so the record is attributed accurately.

The `/api/patients/dashboard` and `/api/doctors/dashboard` endpoints return role-specific dashboard counts. The collections use `/me` for the signed-in user's role-filtered data. The individual prescription/record responses are DTOs; JPA entities and password hashes are never returned to the frontend.

### Example login request

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "patient@hospital.local",
  "password": "Patient123!"
}
```

### Example appointment request

```http
POST /api/appointments
Authorization: Bearer <token>
Content-Type: application/json

{
  "doctorId": 2,
  "appointmentTime": "2027-01-15T10:30:00",
  "reason": "General check-up"
}
```

## 7. Database design

Hibernate creates these tables from the JPA entities:

- `users` — common account properties
- `patients`, `doctors`, `admins` — subtype tables joined to `users`
- `departments`
- `appointments`
- `prescriptions`
- `medical_records`

Foreign keys connect appointments to patients/doctors, doctors to departments, prescriptions to appointments/patients/doctors, and medical records to patients/doctors. `Appointment` also has a version column for optimistic locking.

For a production database, use the `prod` profile and set the database connection variables, `APP_JWT_SECRET`, and `CORS_ALLOWED_ORIGINS`. The production profile currently uses `ddl-auto: update` so the first deployment can create the tables automatically. For a long-lived production system, switch to versioned Flyway migrations and `ddl-auto: validate` before making schema changes to an existing database.

## 8. Deployment notes

- Build the container with `docker build -t hms-api .`.
- Deploy the container to a Java/Docker host such as Render.
- Create a managed PostgreSQL instance (for example Neon or Render PostgreSQL) and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` using the provider's JDBC connection details.
- Set `SPRING_PROFILES_ACTIVE=prod`, `SEED_DEMO_DATA=false`, `APP_JWT_SECRET`, and the deployed frontend URL in `CORS_ALLOWED_ORIGINS`.
- In Vercel, set `NEXT_PUBLIC_API_URL` to the deployed backend origin only (for example, `https://your-api.example.com`, without `/api`).

Do not commit `.env` files, live database credentials, or production JWT keys.

## 9. Important course/OOP points

- **Encapsulation:** private entity fields, controlled setters, DTO validation, and service-managed state changes.
- **Inheritance:** abstract `User` is extended by `Patient`, `Doctor`, and `Admin`; JPA uses the `JOINED` strategy.
- **Polymorphism:** `User.getRole()` is overridden by each subtype; Spring Security obtains role authorities through the base `User` type.
- **Abstraction:** controllers depend on service classes and repositories rather than embedding database operations in HTTP handlers. A future improvement is to extract service interfaces for each service if the course rubric specifically requires interface-based service contracts.

This is an academic project foundation, not a certified clinical system. Do not store real patient health information in a public demo deployment.
