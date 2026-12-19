# Deployment guide

## MongoDB Atlas

1. Create a dedicated database user for this application with access limited to the application database. Do not use an Atlas organization or project administrator account.
2. Store the connection string as the Render `MONGODB_URI` secret and set `MONGODB_DATABASE` to the intended database name.
3. Configure Atlas network access for the Render service. Render outbound IP addresses can change; review Render's current networking options and select an access-list strategy supported by your plan. Avoid opening Atlas to all IP addresses unless there is no safer supported option, and document the resulting risk.
4. Keep production credentials outside source control. Configure `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `CLOUDINARY_URL`, and `APP_CORS_ALLOWED_ORIGINS` as Render environment variables.

## Render API

The root `render.yaml` defines the backend Docker service and health path. Set the secret values in the Render dashboard before deploying. `MAIL_ENABLED` defaults to false; SMTP settings are only needed if email notifications are enabled.

Verify `/api/v1/health` reports the service as healthy after deployment. The first request on a free instance may be delayed while the service starts.

## Vercel frontend

Create a Vercel project using `frontend` as its root directory. Set `VITE_API_BASE_URL` to the deployed API base URL. The `frontend/vercel.json` rewrite supports refreshing nested frontend routes.

Set `APP_CORS_ALLOWED_ORIGINS` on Render to the exact deployed Vercel origin, then redeploy the API.

## Hosted deployment verification still required

The Docker image was built and run locally against a temporary MongoDB 8.0 container; `/api/v1/health` reported both the service and database as `UP`. This local check does not verify external accounts or hosted infrastructure. Before production use, verify Atlas connectivity, Render health, Vercel deep-link refresh, CORS, registration/login, search, map, reviews, and owner/admin flows using non-production test accounts.
