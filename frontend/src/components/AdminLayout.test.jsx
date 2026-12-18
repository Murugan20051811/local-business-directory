import { render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import AdminLayout from "./AdminLayout";

const { auth } = vi.hoisted(() => ({ auth: { user: null, isLoggedIn: false } }));

vi.mock("../hooks/useAuth", () => ({
  default: () => auth,
}));

function renderAdminLayout(initialEntry = "/admin") {
  return render(
    <MemoryRouter initialEntries={[initialEntry]}>
      <Routes>
        <Route path="/login" element={<h1>Login page</h1>} />
        <Route path="/" element={<h1>Directory</h1>} />
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<p>Admin overview content</p>} />
        </Route>
      </Routes>
    </MemoryRouter>
  );
}

describe("AdminLayout", () => {
  it("redirects anonymous visitors to login", () => {
    auth.user = null;
    auth.isLoggedIn = false;
    renderAdminLayout();

    expect(screen.getByRole("heading", { name: "Login page" })).toBeInTheDocument();
  });

  it.each(["USER", "OWNER"])("redirects %s accounts to the directory", (role) => {
    auth.user = { role };
    auth.isLoggedIn = true;
    renderAdminLayout();

    expect(screen.getByRole("heading", { name: "Directory" })).toBeInTheDocument();
  });

  it("shows admin navigation and the requested page to admins", () => {
    auth.user = { role: "ADMIN" };
    auth.isLoggedIn = true;
    renderAdminLayout();

    expect(screen.getByRole("navigation", { name: "Admin" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Reports" })).toHaveAttribute("href", "/admin/reports");
    expect(screen.getByText("Admin overview content")).toBeInTheDocument();
  });
});
