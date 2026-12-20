# Interview Notes

- **Modular monolith vs. microservices:** A single deployable keeps operations and data consistency simple at this scale, while feature packages preserve boundaries for later extraction.
- **GeoJSON order:** MongoDB GeoJSON points use `[longitude, latitude]`; the application converts incoming latitude/longitude into that order when persisting coordinates.
- **`$geoNear` vs. Haversine:** `$geoNear` uses MongoDB's 2dsphere index to filter and rank nearby records in the database; Haversine would require calculating distances over a candidate set in application code.
- **Unique indexes as final authority:** Service checks provide friendly errors, but unique database indexes prevent duplicates under concurrent requests and resolve check-then-insert races.
- **404 vs. 403:** An owner's request for another owner's resource returns 404 to avoid confirming that the resource ID exists.
- **Aggregation vs. `+1`:** Recompute average ratings from reviews after changes so edits and deletes cannot cause an incrementally maintained value to drift.
- **JWT in localStorage vs. an httpOnly cookie:** This SPA stores JWTs in localStorage for simple bearer-token requests; httpOnly, Secure, SameSite cookies reduce token exposure to JavaScript but require cookie/CSRF handling changes.
- **Spring Boot 4 surprises:** MongoDB configuration uses `spring.mongodb.*`; test dependencies are split into test starters, and test source package names must match the intended package to avoid test-discovery issues.
- **Cold starts:** The frontend retries a failed GET after probing the backend health endpoint; this helps wake a sleeping service, but free-plan idle sleep still dominates first-request latency.
