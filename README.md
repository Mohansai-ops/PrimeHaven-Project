# PrimeHaven

PrimeHaven is a full-stack real-estate platform for discovering properties, submitting inquiries, scheduling visits, and managing listings through a role-based administration experience.

## Features

- Public property catalog with search and property details
- Customer registration and JWT authentication
- Role-based access for customers and administrators
- Property publishing, editing, and deletion
- Customer inquiry management
- Independent Spring Cloud microservices
- Responsive React interface

## Architecture

| Component | Technology | Default port |
| --- | --- | --- |
| React frontend | React, Vite | 5173 |
| API gateway | Spring Cloud Gateway | 8080 |
| Service discovery | Netflix Eureka | 8761 |
| Property service | Spring Boot, Spring Data JPA | 8081 |
| Visit service | Spring Boot, Spring Data JPA | 8082 |
| Inquiry service | Spring Boot, Spring Data JPA | 8083 |
| Authentication store | Spring Boot, JPA, MySQL | Shared gateway database |

## Prerequisites

- Java 21
- Maven 3.9+
- MySQL 8
- Node.js 20+ with npm

## Database setup

Create the application databases:

```sql
CREATE DATABASE primehaven_auth;
CREATE DATABASE primehaven_property;
CREATE DATABASE primehaven_visit;
CREATE DATABASE primehaven_inquiry;
```

## Environment

Configure secrets as environment variables rather than committing credentials:

| Variable | Purpose |
| --- | --- |
| `PRIMEHAVEN_DB_USER` | MySQL username |
| `PRIMEHAVEN_DB_PASSWORD` | MySQL password |
| `PRIMEHAVEN_ADMIN_PASSWORD` | Initial administrator password |
| `PRIMEHAVEN_JWT_SECRET` | Shared JWT signing secret (32+ characters) |
| `VITE_API_BASE_URL` | Frontend API base URL; defaults to `http://localhost:8080` |

The default administrator email is `admin@primehaven.com`. New public registrations are assigned the customer role.

## Run locally

Build the backend modules:

```bash
cd backend
mvn clean package
```

Start services in separate terminals:

```bash
cd backend/eureka-server && mvn spring-boot:run
cd backend/property-service && mvn spring-boot:run
cd backend/visit-service && mvn spring-boot:run
cd backend/inquiry-service && mvn spring-boot:run
cd backend/api-gateway && mvn spring-boot:run
```

On Windows, the repository includes `start-primehaven.ps1` and `start-primehaven.cmd` helpers.

Start the frontend:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Verify registered services at `http://localhost:8761`.

## Tests

Run backend tests and the frontend production build:

```bash
cd backend && mvn test
cd frontend && npm run build
```

## Security notes

- Do not commit database passwords or JWT secrets.
- Gateway and service-level authorization validate signed tokens.
- Property browsing is public; mutations require authentication and appropriate roles.
- Replace the development JPA `update` strategy with versioned migrations before production.
- Review `docs/NEXT-STEPS.md` for the production-readiness backlog.

## Project structure

```text
backend/
  api-gateway/
  auth-common/
  eureka-server/
  inquiry-service/
  property-service/
  visit-service/
frontend/
docs/
```

## Contributing

Please keep changes focused, document public behavior, and run the available test and build checks before opening a pull request.
