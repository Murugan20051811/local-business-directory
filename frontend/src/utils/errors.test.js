import { describe, expect, it } from "vitest";
import { errorMessage } from "./errors";

describe("errorMessage", () => {
  it("explains database outages reported by the health endpoint", () => {
    expect(errorMessage({ response: { status: 503, data: { database: "DOWN" } } }))
      .toBe("The service is temporarily unavailable because the database cannot be reached.");
  });

  it("explains expired authenticated sessions", () => {
    expect(errorMessage({
      response: { status: 401 },
      config: { headers: { Authorization: "Bearer expired-token" } },
    })).toBe("Your session has expired. Please sign in again.");
  });

  it("keeps the existing backend-down network message", () => {
    expect(errorMessage({ code: "ERR_NETWORK" }))
      .toBe("Cannot reach the server. Is the backend running?");
  });
});
