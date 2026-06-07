# Render Deployment

This project includes a Render Blueprint at `render.yaml`.

## Service

- Name: `nexusplay-api`
- Runtime: Docker
- Root directory: `backend`
- Health check: `/api/games`
- Supabase project ref: `ljcjnssuvhndzdcsqzpl`
- Supabase region: `ap-northeast-1`

## Secret To Enter In Render

When Render prompts for `SUPABASE_DB_PASSWORD`, enter your Supabase database password.

Do not commit the password to this repo.

## Manual Render Settings

If creating the service manually instead of using the Blueprint:

```text
Runtime: Docker
Root Directory: backend
Dockerfile Path: ./Dockerfile
Health Check Path: /api/games
```

Environment variables:

```text
PORT=8080
SPRING_PROFILES_ACTIVE=supabase
SUPABASE_JDBC_URL=jdbc:postgresql://aws-0-ap-northeast-1.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0
SUPABASE_DB_USER=postgres.ljcjnssuvhndzdcsqzpl
SUPABASE_DB_PASSWORD=<your Supabase DB password>
JWT_SECRET=<Render can generate this in Blueprint, or paste a long random secret>
JWT_EXPIRATION_MS=86400000
CORS_ALLOWED_ORIGINS=http://localhost:5173,https://YOUR_FRONTEND_DOMAIN
```

After deploy, your backend URL will look like:

```text
https://nexusplay-api.onrender.com
```

Set the frontend API URL to:

```text
VITE_API_URL=https://nexusplay-api.onrender.com/api
```
