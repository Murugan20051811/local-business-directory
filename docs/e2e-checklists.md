# End-to-end verification checklists

These are repeatable manual checks for a locally running backend and frontend. Use test accounts and a local/test MongoDB database; never use production credentials or data.

## Results from this implementation run

| Area | Result | Evidence |
|---|---|---|
| Backend suite and admin, image, report, profile and owner flows | PASS | Backend `mvn clean verify`, 180 tests passed |
| Image validation, owner checks, image cap and delete behavior | PASS | Backend `BusinessImageServiceTest` and `BusinessImageControllerTest` |
| Frontend role guard, approval queue, image upload and review/profile flows | PASS | Vitest suite, 32 tests passed |
| Frontend lint and production build | PASS | `npm run lint`, `npm run build` |
| Backend instruction coverage | PASS | JaCoCo: 79.7% (5,352 / 6,713 instructions) |
| Real admin stats endpoint and Mongo aggregation | PASS | `AdminStatsLiveTest` against an isolated local database |
| Live Cloudinary account upload/delete | NOT RUN | Requires a user-provided Cloudinary account URL |
| Live email delivery | NOT RUN | Requires configured SMTP service |
| Production Atlas/Render/Vercel workflows | NOT RUN | Requires deployment accounts and production settings; see [deployment guide](./deployment.md) |
| Docker image build/run | PASS | Built `local-business-directory-api:validation` and ran it as the non-root `app` user with temporary MongoDB 8.0; `/api/v1/health` returned `{"status":"UP","database":"UP"}` |

## User flows

| Role | Check | Expected result | Result |
|---|---|---|---|
| USER | Register, log in, search businesses, open a detail page | Public details and reviews load | Manual |
| USER | Add, edit and delete own review | Rating and average update; another user's review is inaccessible | Automated backend and frontend tests; manual |
| USER | Report a business or review twice | First report is created; repeat returns 409 and a visible message | Backend service tests; manual |
| OWNER | Open owner dashboard and listings | Counts are owner-scoped; each listing status and rejection reason is shown | Backend/frontend tests |
| OWNER | Add/edit a listing and manage offers/replies | Validation errors are visible; offer cap and ownership rules apply | Backend/frontend tests |
| OWNER | Upload/delete business images | Only owned business images change; unsupported/oversized files are rejected | Service/controller tests; live Cloudinary not run |
| ADMIN | Open dashboard and approval queue | Stats aggregate; approve/reject/suspend transitions enforce reasons and conflicts | Backend/frontend tests; stats endpoint live-tested |
| ADMIN | Manage users, categories, reviews and reports | Safe user fields, self-disable protection, uniqueness and moderation rules hold | Backend service/controller tests; manual |
| USER or OWNER | Visit admin routes/API | Frontend redirects and backend returns 403 | Role guard and controller tests |
| USER | Call `/api/v1/admin/stats` with a USER token | API returns 403 | Reported live API check; not independently re-run in this implementation |
| OWNER | Request another owner's business ID | API returns 404, hiding resource ownership | Reported live API check; not independently re-run in this implementation |
| Unauthenticated | Call `/api/v1/owner/businesses` | API returns 401 | Independently verified against the live API on 2026-12-20 |

## Design-limit decisions

| Limit | Decision | Rationale / follow-up |
|---|---|---|
| Keyword search inside a radius uses an unindexed contains-regex | Document and monitor | The geographic radius narrows candidates, while a general contains search is not served by a normal MongoDB text index. Profile query latency and consider a dedicated search index if usage grows. |
| `rejectionReason` also stores suspension reasons | Document for now | This field is already used by the business responses and persisted records. Splitting it needs an API/schema migration; retain the shared field until that migration is designed. |
| Upcoming student offers counted toward the discount flag | Fixed | Student-discount aggregation now excludes offers whose start date is in the future. |
| The 22 m pin-move tolerance allows slow cumulative moves | Document as a known integrity risk | Each edit is compared with the current pin, so repeated small changes can move a listing without triggering review. A durable original-location anchor and migration are needed to prevent cumulative movement safely. |
| Login had no brute-force limit | Fixed, with a lockout trade-off | Login now permits five failed attempts per normalized email in a rolling 15-minute window, then returns HTTP 429. A successful login clears the failures, and the login form displays the server's 429 message. Anyone can intentionally lock an account, including an admin, until failures expire. The counter is process-local and resets on restart; use shared storage before scaling to multiple backend instances. |

## Failure scenarios

| Scenario | Expected message/behavior | Result |
|---|---|---|
| Backend unavailable | UI shows “Cannot reach the server. Is the backend running?” | Automated error-message test |
| MongoDB/Atlas unavailable | Health endpoint returns 503 with database DOWN; UI explains database connectivity outage | Backend health behavior and frontend error-message test |
| Expired token | Session is cleared and UI explains that sign-in is required again | Auth interceptor and error-message test |
| Duplicate report/category slug | API returns 409; UI displays the server message | Backend tests; manual |
| Image exceeds configured upload limit | API returns 400 with “Image must be no larger than 5 MB” | Exception mapping implemented; oversized multipart request remains to be verified |
| Mail server unavailable | Status transition remains successful; mail error is logged | Notifier unit test |

## Manual browser checklist

- [ ] Test at 360 px width and verify there is no horizontal overflow.
- [ ] Test keyboard navigation and visible focus outlines on the review and admin forms.
- [ ] Configure a test Cloudinary account and verify real upload, gallery display and deletion.
- [ ] Stop the backend during a form submission and verify the user-entered values remain visible.
