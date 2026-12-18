import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import ProfilePage from "./ProfilePage";
import { fetchProfile, updateProfile } from "../services/profileApi";

const { updateUser } = vi.hoisted(() => ({ updateUser: vi.fn() }));

vi.mock("../hooks/useAuth", () => ({
  default: () => ({ isLoggedIn: true, updateUser }),
}));

vi.mock("../services/profileApi", () => ({
  fetchProfile: vi.fn(),
  updateProfile: vi.fn(),
}));

describe("ProfilePage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchProfile.mockResolvedValue({
      id: "u1",
      name: "Asha",
      email: "asha@example.com",
      role: "USER",
    });
  });

  it("loads immutable account fields and submits only the updated name", async () => {
    updateProfile.mockResolvedValue({
      id: "u1",
      name: "Asha New",
      email: "asha@example.com",
      role: "USER",
    });
    render(<ProfilePage />);

    const name = await screen.findByLabelText("Name");
    expect(screen.getByText("asha@example.com")).toBeInTheDocument();
    expect(screen.getByText("USER")).toBeInTheDocument();

    fireEvent.change(name, { target: { value: "Asha New" } });
    fireEvent.click(screen.getByRole("button", { name: "Save profile" }));

    await waitFor(() => {
      expect(updateProfile).toHaveBeenCalledWith({ name: "Asha New" });
      expect(updateUser).toHaveBeenCalledWith({
        id: "u1",
        name: "Asha New",
        email: "asha@example.com",
        role: "USER",
      });
    });
    expect(await screen.findByRole("status")).toHaveTextContent("Profile updated.");
  });
});
