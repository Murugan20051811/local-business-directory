# Local Business Directory

A community-focused platform for discovering and managing local businesses.

**Stack:** React (Vite), Spring Boot 4, Java 21, MongoDB, Leaflet/OpenStreetMap.

> Work in progress. Documentation is added phase by phase.

## Local development

- Backend: set `MONGODB_URI`, `JWT_SECRET` (Base64 encoding of at least 32 random bytes), and `CLOUDINARY_URL`, then run `backend\\mvnw.cmd spring-boot:run`.
- Frontend: copy `frontend/.env.example` to `frontend/.env`, install packages with `npm ci`, then run `npm run dev`.
- The admin account is seeded only when `ADMIN_EMAIL` and a 12–72 character `ADMIN_PASSWORD` are configured.
- Image upload uses Cloudinary; use a test account URL and never commit credentials. Email notifications are disabled unless `MAIL_ENABLED=true`.

## Deployment

`backend/Dockerfile`, `render.yaml`, `frontend/vercel.json`, and the environment examples provide deployment scaffolding. Set secrets in Render/Vercel rather than committing them. Configure `APP_CORS_ALLOWED_ORIGINS` to the exact deployed frontend origin and `VITE_API_BASE_URL` to the deployed API base URL.

Local Docker validation requires Docker Desktop; hosted Atlas, Render, Vercel, Cloudinary, and SMTP verification require their respective user-owned accounts and credentials.

## Live mobile Lighthouse

| Date | Page | Performance | Accessibility | Best Practices | SEO |
|---|---|---:|---:|---:|---:|
| 2026-12-20 | [Deployed Home page](https://lbd-frontend.onrender.com/) | 93 | 100 | 100 | 100 |

Measured with Chrome Lighthouse 13.9.1 in mobile mode after the backend health endpoint was awake. Scores can vary with Render wake-up time and network conditions.