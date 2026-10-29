# Next steps: production readiness

JWT registration, login, and role-based API access are implemented. Accounts live in the `primehaven_auth` database; passwords are BCrypt-hashed, and the admin account is initialized from `PRIMEHAVEN_ADMIN_PASSWORD`. All services validate the same signed JWT secret.

Before production:

- Replace `ddl-auto: update` with versioned Flyway migrations.
- Use a managed secrets store and rotate database credentials and the JWT signing key.
- Use short-lived access tokens with a refresh/revocation strategy.
- Add rate limits and abuse protection to registration and login.
- Add integration tests for MySQL and service-to-service calls.

## Sample property

Create or update a property through the gateway using an admin JWT:

```json
POST http://localhost:8080/api/properties
{
  "title": "Modern 3 BHK Apartment",
  "description": "Bright apartment near the metro.",
  "price": 8500000,
  "type": "APARTMENT",
  "status": "AVAILABLE",
  "address": "12 Palm Avenue",
  "city": "Bengaluru",
  "bedrooms": 3,
  "bathrooms": 2,
  "areaSqFt": 1450,
  "imageUrl": "https://placehold.co/640x400?text=3+BHK",
  "ownerId": 1
}
```
