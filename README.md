# Local Business Directory

A community-focused platform where people find trustworthy local businesses (including student discounts), owners manage verified listings, and admins keep the platform trustworthy.

- **Live demo:** https://lbd-frontend.onrender.com
- **API health:** https://lbd-backend.onrender.com/api/v1/health

> Hosted on a free plan: the first load after idle can take up to about a minute while the server wakes up.

![Home page](docs/screenshots/home.png)
![Map page](docs/screenshots/map.png)

## Features

- Search by keyword, category, price, rating and student discount
- Map and "near me" search with distance in metres (MongoDB `$geoNear`)
- Reviews: one per user per business, owner replies, admin moderation, self-healing average rating
- Offers with validity dates, computed state (live, upcoming, expired), student discount filter
- Roles: USER, OWNER, ADMIN, with backend-enforced authorization
- Moderation: new listings start PENDING, admins approve, reject or suspend
- Owner dashboard and admin dashboard

## Tech stack

React 19 + Vite 8 | Spring Boot 4.2 (Java 21) | MongoDB Atlas | Leaflet / OpenStreetMap | JWT (jjwt) | Cloudinary | Docker | Render

## Architecture

Modular monolith, package by feature, layered inside each feature (controller -> service -> repository). DTOs everywhere, one error format, stateless JWT auth.

```mermaid
flowchart LR
  Browser[React SPA<br/>USER / OWNER / ADMIN] -->|REST JSON + JWT| SpringAPI
  subgraph SpringAPI[Spring Boot modular monolith]
    Security[Spring Security + JWT]
    Auth[Auth and users]
    Business[Business search and listings]
    Reviews[Reviews and moderation]
    Offers[Offers and student discounts]
    Admin[Admin, reports and categories]
    Services[Controllers -> services -> repositories]
    Security --> Services
    Auth --> Services
    Business --> Services
    Reviews --> Services
    Offers --> Services
    Admin --> Services
  end
  Services --> Mongo[(MongoDB Atlas<br/>2dsphere and unique indexes)]
  Services --> Cloudinary[Cloudinary image storage]
  Services --> SMTP[SMTP notifications]
  Browser -->|Leaflet map tiles| OSM[OpenStreetMap]
```

## Key decisions

- Location stored as GeoJSON `[longitude, latitude]` with a 2dsphere index
- Unique indexes enforce one review per user per business, and unique emails
- Another user's resource returns 404, not 403, so ids can't be probed
- Average rating is recomputed by aggregation after every change, so it can't drift
- Login is rate limited per email (5 failures per 15 minutes, HTTP 429)

## Run locally

Requirements: JDK 21, Node 22+, a MongoDB Atlas cluster.

Backend (`backend/`): set `MONGODB_URI`, `MONGODB_DATABASE`, `JWT_SECRET`, `APP_CORS_ALLOWED_ORIGINS`, `CLOUDINARY_URL`, optionally `ADMIN_EMAIL` and `ADMIN_PASSWORD` (first start only). From the repository root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Frontend (`frontend/`): copy `.env.example` to `.env`, then run:

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

## Tests

From `backend/`: `./mvnw clean verify` (186 tests). From `frontend/`: `npm test` and `npm run lint`.

Live mobile Lighthouse on the Home page (2026-12-20): Performance 93 | Accessibility 100 | Best Practices 100 | SEO 100. Scores vary with Render wake-up time and network conditions.

## Demo accounts

- User: No public throwaway account is configured; register a test USER account.
- Owner: No public throwaway account is configured; register a test OWNER account.

## Known limits

Login limiting is per process and can temporarily lock an account after repeated failures; keyword search inside a radius uses an unindexed regex; the free plan has cold starts.
