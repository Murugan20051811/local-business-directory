import { afterEach, describe, expect, it, vi } from "vitest";

const { get } = vi.hoisted(() => ({ get: vi.fn() }));

vi.mock("axios", () => ({ default: { get } }));

afterEach(() => {
  get.mockReset();
  vi.resetModules();
});

describe("warmUpServer", () => {
  it("shares the in-flight health request", async () => {
    const { warmUpServer } = await import("./serverWarmup");
    let resolveRequest;
    get.mockReturnValue(new Promise((resolve) => {
      resolveRequest = resolve;
    }));

    const first = warmUpServer();
    const second = warmUpServer();

    expect(first).toBe(second);
    expect(get).toHaveBeenCalledOnce();
    expect(get).toHaveBeenCalledWith(expect.stringMatching(/\/health$/), { timeout: 120000 });

    resolveRequest({ status: 200 });
    await expect(first).resolves.toBe(true);
  });

  it("allows another warm-up attempt after a failed health request", async () => {
    const { warmUpServer } = await import("./serverWarmup");
    get.mockRejectedValueOnce(new Error("Server unavailable"));
    get.mockResolvedValueOnce({ status: 200 });

    await expect(warmUpServer()).resolves.toBe(false);
    await expect(warmUpServer()).resolves.toBe(true);
    expect(get).toHaveBeenCalledTimes(2);
  });
});
