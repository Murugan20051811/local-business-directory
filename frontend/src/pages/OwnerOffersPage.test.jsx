import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import OwnerOffersPage from "./OwnerOffersPage";
import {
  createOwnerOffer,
  fetchOwnerBusiness,
  fetchOwnerOffers,
  setOwnerOfferActive,
  deleteOwnerOffer,
} from "../services/ownerApi";

vi.mock("../services/ownerApi", () => ({
  createOwnerOffer: vi.fn(),
  deleteOwnerOffer: vi.fn(),
  fetchOwnerBusiness: vi.fn(),
  fetchOwnerOffers: vi.fn(),
  setOwnerOfferActive: vi.fn(),
  updateOwnerOffer: vi.fn(),
}));

function renderPage() {
  return render(
    <MemoryRouter initialEntries={["/owner/listings/b1/offers"]}>
      <Routes>
        <Route path="/owner/listings/:id/offers" element={<OwnerOffersPage />} />
      </Routes>
    </MemoryRouter>
  );
}

describe("OwnerOffersPage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchOwnerBusiness.mockResolvedValue({ id: "b1", name: "Campus Bites" });
    fetchOwnerOffers.mockResolvedValue([]);
  });

  it("creates an offer and refreshes the list", async () => {
    const user = userEvent.setup();
    createOwnerOffer.mockResolvedValue({ id: "o1" });
    renderPage();

    await user.click(await screen.findByRole("button", { name: "Add offer" }));
    await user.type(screen.getByLabelText("Title"), "Lunch special");
    await user.type(screen.getByLabelText("Starts"), "2026-12-18T10:00");
    await user.type(screen.getByLabelText("Ends"), "2026-12-19T10:00");
    await user.click(screen.getByRole("button", { name: "Create offer" }));

    await waitFor(() => {
      expect(createOwnerOffer).toHaveBeenCalledWith("b1", expect.objectContaining({
        title: "Lunch special",
        studentOnly: false,
      }));
      expect(fetchOwnerOffers).toHaveBeenCalledTimes(2);
    });
  });

  it("shows the 20-offer cap and hides the create action", async () => {
    fetchOwnerOffers.mockResolvedValue(Array.from({ length: 20 }, (_, index) => ({
      id: `o${index}`,
      title: `Offer ${index}`,
      active: true,
      studentOnly: false,
      state: "LIVE",
      startDate: "2026-12-18T10:00:00Z",
      endDate: "2026-12-19T10:00:00Z",
    })));
    renderPage();

    expect(await screen.findByText(/limit of 20 offers/)).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Add offer" })).not.toBeInTheDocument();
  });

  it("toggles an offer active state and confirms before deletion", async () => {
    const user = userEvent.setup();
    fetchOwnerOffers.mockResolvedValue([{
      id: "o1",
      title: "Lunch special",
      active: true,
      studentOnly: false,
      state: "LIVE",
      startDate: "2026-12-18T10:00:00Z",
      endDate: "2026-12-19T10:00:00Z",
    }]);
    setOwnerOfferActive.mockResolvedValue({});
    deleteOwnerOffer.mockResolvedValue({});
    renderPage();

    await user.click(await screen.findByRole("checkbox", { name: "Active" }));
    await waitFor(() => expect(setOwnerOfferActive).toHaveBeenCalledWith("o1", false));

    await user.click(screen.getByRole("button", { name: "Delete" }));
    expect(screen.getByText("Delete this offer?")).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: "Confirm delete" }));
    await waitFor(() => expect(deleteOwnerOffer).toHaveBeenCalledWith("o1"));
  });
});
