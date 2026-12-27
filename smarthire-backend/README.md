# SmartHire Backend

Spring Boot 3.3 + Java 21 REST API for the SmartHire ATS.

## Run Locally
Configure environment variables (see `.env.example`):
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET` (32+ characters)
- `FRONTEND_URL` (default `http://localhost:5173`)

Run tests:
```bash
mvn test
```

Run server:
```bash
mvn spring-boot:run
```
