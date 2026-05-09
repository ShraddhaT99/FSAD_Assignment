# School Equipment Lending Portal

A full-stack web application for managing school equipment borrowing, approvals, issuing, and returns.

## Stack

- Backend: Java 8, Spring Boot 2.7, Spring Data JPA, H2 database
- Frontend: React, Vite, React Router
- Persistence: H2 file database in `backend/data/equipment-lending`

## Run Backend

```bash
cd backend
mvn spring-boot:run
```

The API runs at `http://localhost:8080/api`.

If your Maven settings point to an unavailable private repository, use the included settings file:

```bash
cd backend
mvn -s maven-central-settings.xml spring-boot:run
```

If H2 says the database file is already in use, run the demo profile:

```bash
cd backend
mvn -s maven-central-settings.xml spring-boot:run -Dspring-boot.run.profiles=demo
```

The demo profile uses an in-memory H2 database and seeds fresh demo data on every start.

H2 console: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:file:./data/equipment-lending`
- User: `sa`
- Password: blank

## Run Frontend

```bash
cd frontend
npm install
npm run dev
```

The UI runs at `http://localhost:5173`.

## Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| Admin | admin@school.edu | password |
| Staff | staff@school.edu | password |
| Student | student@school.edu | password |

## Features

- Signup and login with simulated token-based authentication
- Role-based dashboard for students, staff, and admins
- Admin equipment CRUD
- Equipment search and filtering
- Borrow requests with approval/rejection workflow
- Issue and return tracking
- Booking overlap prevention based on requested dates and quantity
- Dashboard statistics


## Verification

```bash
cd backend
mvn -s maven-central-settings.xml test
```
