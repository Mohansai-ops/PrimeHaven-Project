# PrimeHaven starter workspace

This is a beginner-friendly starting point for the PrimeHaven real-estate platform. It is a Java 21 / Spring Boot backend and a React frontend.

## Before running

Install Java 21, Maven, MySQL 8 and Node.js LTS. Create these databases:

```sql
CREATE DATABASE primehaven_property;
CREATE DATABASE primehaven_visit;
CREATE DATABASE primehaven_inquiry;
CREATE DATABASE primehaven_auth;
```

Set `PRIMEHAVEN_DB_USER` and `PRIMEHAVEN_DB_PASSWORD` for MySQL. Set `PRIMEHAVEN_ADMIN_PASSWORD` to the initial admin password and `PRIMEHAVEN_JWT_SECRET` to a random secret of at least 32 characters. Keep these values outside source control. The admin account is `admin@primehaven.com`; new registrations are always customer accounts.

Gateway accounts are stored in the `primehaven_auth` MySQL database with BCrypt password hashes. Property browsing is public; creating inquiries and visits requires a signed-in account; property management and inquiry/visit administration require the admin role. Services also validate tokens when called directly, not just through the gateway.

## Run order

1. Open `backend` in VS Code and run `mvn clean package`.
2. Start `eureka-server` (port 8761).
3. Start `property-service` (8081), `inquiry-service` (8083), and `visit-service` (8082).
4. Check that all services appear at http://localhost:8761.
5. Start `api-gateway` (8080).
6. From `frontend`, run `npm install` once, then `npm run dev`.

The frontend calls the gateway at `http://localhost:8080`. Register a customer account in the app, or sign in with the configured admin account.
"# prime-haven--full-project" 
