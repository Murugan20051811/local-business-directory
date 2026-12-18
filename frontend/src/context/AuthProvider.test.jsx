import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import AuthProvider from "./AuthProvider";
import useAuth from "../hooks/useAuth";
import { login } from "../services/authApi";

vi.mock("../services/authApi", () => ({
  login: vi.fn(),
}));

function AuthControls() {
  const { user, isLoggedIn, signIn, signOut } = useAuth();
  return (
    <>
      <p>{isLoggedIn ? `Signed in as ${user.name}` : "Signed out"}</p>
      <button type="button" onClick={() => signIn("user@example.test", "password")}>Sign in</button>
      <button type="button" onClick={signOut}>Sign out</button>
    </>
  );
}

describe("AuthProvider", () => {
  it("persists sign-in and clears the session on sign-out", async () => {
    localStorage.clear();
    login.mockResolvedValue({
      token: "session-token",
      user: { id: "u1", name: "Meena", role: "USER" },
    });
    render(<AuthProvider><AuthControls /></AuthProvider>);

    fireEvent.click(screen.getByRole("button", { name: "Sign in" }));
    expect(await screen.findByText("Signed in as Meena")).toBeInTheDocument();
    expect(JSON.parse(localStorage.getItem("lbd_auth"))).toMatchObject({
      token: "session-token",
      user: { id: "u1", role: "USER" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Sign out" }));
    expect(screen.getByText("Signed out")).toBeInTheDocument();
    expect(localStorage.getItem("lbd_auth")).toBeNull();
  });
});
