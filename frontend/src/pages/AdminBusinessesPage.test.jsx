import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import AdminBusinessesPage from "./AdminBusinessesPage";
import { changeAdminBusinessStatus, fetchAdminBusinesses } from "../services/adminApi";

vi.mock("../services/adminApi", () => ({
  changeAdminBusinessStatus: vi.fn(),
  fetchAdminBusinesses: vi.fn(),
}));

describe("AdminBusinessesPage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchAdminBusinesses.mockResolvedValue({
      content: [{
        id: "b1",
        name: "Campus Bites",
        status: "PENDING",
        description: "Cafe",
        categorySlug: "restaurants",
        address: { city: "Chennai" },
      }],
    });
  });

  it("marks the rejection reason as required", async () => {
    const user = userEvent.setup();
    render(<AdminBusinessesPage />, { wrapper: MemoryRouter });

    await user.click(await screen.findByRole("button", { name: "Reject" }));
    expect(screen.getByLabelText("Rejection reason")).toBeRequired();
    await user.click(screen.getByRole("button", { name: "Confirm rejection" }));

    expect(changeAdminBusinessStatus).not.toHaveBeenCalled();
  });

  it("sends a reason for rejection and reloads the queue", async () => {
    const user = userEvent.setup();
    changeAdminBusinessStatus.mockResolvedValue({});
    render(<AdminBusinessesPage />, { wrapper: MemoryRouter });

    const card = (await screen.findByText("Campus Bites")).closest("li");
    await user.click(within(card).getByRole("button", { name: "Reject" }));
    await user.type(within(card).getByLabelText("Rejection reason"), "Incomplete listing");
    await user.click(within(card).getByRole("button", { name: "Confirm rejection" }));

    await waitFor(() => {
      expect(changeAdminBusinessStatus).toHaveBeenCalledWith("b1", "REJECTED", "Incomplete listing");
      expect(fetchAdminBusinesses).toHaveBeenCalledTimes(2);
    });
  });
});
