import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import OwnerListingsPage from "./OwnerListingsPage";
import { fetchOwnerListings, setOwnerBusinessActive } from "../services/ownerApi";

vi.mock("../services/ownerApi", () => ({
  fetchOwnerListings: vi.fn(),
  setOwnerBusinessActive: vi.fn(),
}));

const listings = ["PENDING", "APPROVED", "REJECTED", "SUSPENDED"].map((status) => ({
  id: status.toLowerCase(),
  name: `${status} Business`,
  status,
  rejectionReason: status === "REJECTED" ? "Please update the address." : null,
  active: status !== "SUSPENDED",
  averageRating: 4.2,
  reviewCount: 2,
}));

describe("OwnerListingsPage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchOwnerListings.mockResolvedValue({ content: listings });
  });

  it("renders all four statuses and the rejection reason", async () => {
    render(<OwnerListingsPage />, { wrapper: MemoryRouter });

    for (const status of ["PENDING", "APPROVED", "REJECTED", "SUSPENDED"]) {
      expect(await screen.findByText(status, { selector: ".status-badge" })).toBeInTheDocument();
    }
    expect(screen.getByText("Please update the address.")).toBeInTheDocument();
  });

  it("toggles listing visibility and reloads the owner's listings", async () => {
    const user = userEvent.setup();
    setOwnerBusinessActive.mockResolvedValue({});
    render(<OwnerListingsPage />, { wrapper: MemoryRouter });

    const pendingListing = await screen.findByText("PENDING Business");
    const visibility = within(pendingListing.closest("li")).getByRole("checkbox");
    await user.click(visibility);

    await waitFor(() => {
      expect(setOwnerBusinessActive).toHaveBeenCalledWith("pending", false);
      expect(fetchOwnerListings).toHaveBeenCalledTimes(2);
    });
  });
});
