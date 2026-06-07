# NexusPlay Gaming Studio Platform

A full-stack gaming studio platform built with React, Spring Boot, Supabase Postgres, and JWT authentication.

## Stack

- Frontend: React 18, Vite, React Router, Axios, Recharts, Lucide icons
- Backend: Spring Boot 3, Spring Security, Spring Data JPA, JWT
- Database: Supabase Postgres
- Realtime: Server-Sent Events leaderboard stream

## Project Structure

```text
gaming-studio-platform/
  backend/      Spring Boot REST API
  frontend/     React gaming dashboard
  database/     Supabase/Postgres schema and sample data
```

## Quick Start

1. For local development, start a Postgres database or use your Supabase project connection string.

```bash
docker compose up -d postgres
```

2. Run the backend:

```bash
cd backend
mvn spring-boot:run
```

3. Run the frontend:

```bash
cd frontend
npm install
npm run dev
```

Frontend: `http://localhost:5173`
Backend: `http://localhost:8080`

## Run Backend With Supabase

The backend can be deployed as a Docker service from [backend/Dockerfile](backend/Dockerfile) and connected to Supabase Postgres.

Required environment variables:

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

After deployment, point the frontend to the cloud API:

```text
VITE_API_URL=https://YOUR_BACKEND_DOMAIN/api
```

More details are in [deployment/README.md](deployment/README.md).

## Demo Accounts

- Admin: `admin@nexusplay.dev` / `Admin@123`
- Player: `nova@nexusplay.dev` / `Player@123`

## API Highlights

- `POST /api/auth/signup`
- `POST /api/auth/login`
- `POST /api/auth/forgot-password`
- `GET /api/profile/me`
- `PUT /api/profile/me`
- `GET /api/games`
- `GET /api/games/{id}`
- `POST /api/games/{id}/play`
- `GET /api/leaderboards/global`
- `GET /api/leaderboards/weekly`
- `GET /api/leaderboards/monthly`
- `GET /api/leaderboards/stream`
- `GET /api/admin/analytics`
- `POST /api/admin/users/{id}/ban`
- `POST /api/admin/users/{id}/unban`

## Notes

The backend seeds sample users, games, scores, leaderboard entries, and achievements on startup. Use the `supabase` Spring profile with your Supabase database credentials for cloud runs.
"# Gaming-portal" 
"# nexus-gaming-portal" 
