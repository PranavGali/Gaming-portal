# Backend Cloud Deployment With Supabase

The backend is ready to deploy as a Docker service from `backend/Dockerfile` and connect to Supabase Postgres.

Run `database/supabase-schema.sql` in the Supabase SQL Editor if you want to create the tables manually. The Spring Boot app also has `ddl-auto=update`, so it can create/update tables on startup when the database user has permission.

## Required Cloud Settings

Set the service root/build context to:

```text
backend
```

Use these environment variables:

```text
PORT=8080
SPRING_PROFILES_ACTIVE=supabase
SUPABASE_JDBC_URL=jdbc:postgresql://aws-0-ap-northeast-1.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0
SUPABASE_DB_USER=postgres.ljcjnssuvhndzdcsqzpl
SUPABASE_DB_PASSWORD=YOUR_SUPABASE_DATABASE_PASSWORD
JWT_SECRET=replace-with-a-long-random-secret-at-least-64-characters-long
JWT_EXPIRATION_MS=86400000
CORS_ALLOWED_ORIGINS=http://localhost:5173,https://YOUR_FRONTEND_DOMAIN
```

In Supabase, find the connection values under Project Settings -> Database -> Connection string. For cloud deployments, the pooler connection is usually the easiest because it is IPv4-compatible. Use the JDBC URL format shown above.

For Render specifically, use the root-level `render.yaml` Blueprint. Render will prompt for `SUPABASE_DB_PASSWORD` and generate `JWT_SECRET`.

## Docker Commands

Build locally:

```bash
docker build -t nexusplay-api ./backend
```

Run with environment variables:

```bash
docker run --env-file deployment/backend-cloud.env.example -p 8080:8080 nexusplay-api
```

## Frontend API URL

After the cloud backend is live, set the frontend environment variable:

```text
VITE_API_URL=https://YOUR_BACKEND_DOMAIN/api
```
