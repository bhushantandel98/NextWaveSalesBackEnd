# SmashCourt POS — Spring Boot Backend

Spring Boot 4.2 (Java 17) REST API for the **Pickleball Facility Counter** Flutter app, configured for **PostgreSQL** and ready for **Supabase**.

## 1. Supabase PostgreSQL Setup
1. Open your project in the **Supabase Dashboard**.
2. Go to **Project Settings → Database → Connection String → JDBC**.
3. Copy the **Transaction Pooler (port 6543)** or **Session Pooler (port 5432)** JDBC URL.
4. Set environment variables (see `.env.example`):

```powershell
$env:DB_URL="jdbc:postgresql://aws-0-ap-south-1.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0"
$env:DB_USERNAME="postgres.YOUR_PROJECT_REF"
$env:DB_PASSWORD="YOUR_SUPABASE_DB_PASSWORD"
$env:JWT_SECRET="your-32-char-random-secret-key"
```

5. Run the backend:

```powershell
.\mvnw.cmd spring-boot:run
```

Tables (`users`, `products`, `customer_cards`, `customer_card_items`, `transactions`, `transaction_items`, `approval_requests`, `day_closings`, `facility_settings`) are auto-created by Hibernate (`ddl-auto=update`), and `DataSeeder` seeds initial Admin (`ADM-001` / `admin123`), Employee (`EMP-104` / `1234`), and products on first boot.

## 2. Endpoints
- `GET /api/health`
- `POST /api/auth/login`, `POST /api/auth/quick-login`
- `GET/POST/PUT /api/counter/**` (`EMPLOYEE` or `ADMIN`)
- `GET/POST/PUT/PATCH /api/admin/**` (`ADMIN` only)

## 3. Deploy with Docker
Use the included `Dockerfile` on Render, Railway, Fly.io, or Cloud Run with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` set to your Supabase project.
