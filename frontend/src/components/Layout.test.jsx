import { act, render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import Layout from "./Layout";

const { get } = vi.hoisted(() => ({ get: vi.fn() }));

vi.mock("../services/api", () => ({ default: { get } }));
vi.mock("../hooks/useAuth", () => ({
  default: () => ({ user: null, isLoggedIn: false, signOut: vi.fn() }),
}));

function renderLayout() {
  return render(
    <MemoryRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<p>Directory page</p>} />
        </Route>
      </Routes>
    </MemoryRouter>
  );
}

describe("Layout server wake-up message", () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  afterEach(() => {
    vi.useRealTimers();
    get.mockReset();
  });

  it("shows a banner for a slow health check and hides it when the check finishes", async () => {
    let resolveHealth;
    get.mockReturnValue(new Promise((resolve) => {
      resolveHealth = resolve;
    }));

    renderLayout();

    expect(get).toHaveBeenCalledWith("/health", { timeout: 90000 });
    expect(screen.queryByRole("status")).not.toBeInTheDocument();

    await act(async () => {
      await vi.advanceTimersByTimeAsync(4000);
    });

    expect(screen.getByRole("status")).toHaveTextContent(
      "Waking up the server. This can take up to a minute the first time..."
    );

    await act(async () => {
      resolveHealth({ data: { status: "UP" } });
    });

    expect(screen.queryByRole("status")).not.toBeInTheDocument();
  });

  it("does not show the banner when the health check fails before the delay", async () => {
    get.mockRejectedValue(new Error("Server unavailable"));

    renderLayout();
    await act(async () => {});

    await act(async () => {
      await vi.advanceTimersByTimeAsync(4000);
    });

    expect(screen.queryByRole("status")).not.toBeInTheDocument();
  });
});
