import { afterEach, describe, expect, it, vi } from "vitest";
import api from "./api";

const { warmUpServer } = vi.hoisted(() => ({ warmUpServer: vi.fn() }));

vi.mock("./serverWarmup", () => ({ warmUpServer }));

afterEach(() => {
  warmUpServer.mockReset();
});

describe("API GET warm-up retry", () => {
  it("retries a GET once after the warm-up succeeds", async () => {
    warmUpServer.mockResolvedValue(true);
    let attempts = 0;
    const response = await api.get("/businesses", {
      adapter: (config) => {
        attempts += 1;
        if (attempts === 1) {
          return Promise.reject(Object.assign(new Error("Network timeout"), {
            code: "ECONNABORTED",
            config,
          }));
        }
        return Promise.resolve({
          data: ["business"],
          status: 200,
          statusText: "OK",
          headers: {},
          config,
        });
      },
    });

    expect(response.data).toEqual(["business"]);
    expect(attempts).toBe(2);
    expect(warmUpServer).toHaveBeenCalledOnce();
  });

  it("does not retry a GET more than once", async () => {
    warmUpServer.mockResolvedValue(true);
    let attempts = 0;
    await expect(api.get("/businesses", {
      adapter: (config) => {
        attempts += 1;
        return Promise.reject(Object.assign(new Error("Network timeout"), {
          code: "ECONNABORTED",
          config,
        }));
      },
    })).rejects.toThrow("Network timeout");

    expect(attempts).toBe(2);
    expect(warmUpServer).toHaveBeenCalledOnce();
  });

  it("does not warm up or retry a non-GET request", async () => {
    let attempts = 0;
    await expect(api.post("/businesses", {}, {
      adapter: (config) => {
        attempts += 1;
        return Promise.reject(Object.assign(new Error("Network failure"), { config }));
      },
    })).rejects.toThrow("Network failure");

    expect(attempts).toBe(1);
    expect(warmUpServer).not.toHaveBeenCalled();
  });
});
