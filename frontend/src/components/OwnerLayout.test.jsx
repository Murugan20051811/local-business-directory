import { render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import OwnerLayout from "./OwnerLayout";

const { auth } = vi.hoisted(() => ({ auth: { user: null, isLoggedIn: false } }));

vi.mock("../hooks/useAuth", () => ({
  default: () => auth,
}));

function renderOwnerLayout(initialEntry = "/owner/listings") {
  return render(
    <MemoryRouter initialEntries={[initialEntry]}>
      <Routes>
        <Route path="/login" element={<h1>Login page</h1>} />
        <Route path="/" element={<h1>Directory</h1>} />
        <Route path="/owner" element={<OwnerLayout />}>
          <Route path="listings" element={<p>Owner listings content</p>} />
        </Route>
      </Routes>
    </MemoryRouter>
  );
}

describe("OwnerLayout", () => {
  it("redirects anonymous visitors to login", () => {
    auth.user = null;
    auth.isLoggedIn = false;
    renderOwnerLayout();

    expect(screen.getByRole("heading", { name: "Login page" })).toBeInTheDocument();
  });

  it.each(["USER", "ADMIN"])("denies access to %s accounts", (role) => {
    auth.user = { role };
    auth.isLoggedIn = true;
    renderOwnerLayout();

    expect(screen.getByRole("heading", { name: "Owner access required" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Return to the directory" })).toHaveAttribute("href", "/");
  });

  it("renders owner navigation and the requested page for owners", () => {
    auth.user = { role: "OWNER" };
    auth.isLoggedIn = true;
    renderOwnerLayout();

    expect(screen.getByRole("link", { name: "My listings" })).toHaveAttribute("href", "/owner/listings");
    expect(screen.getByText("Owner listings content")).toBeInTheDocument();
  });
});
