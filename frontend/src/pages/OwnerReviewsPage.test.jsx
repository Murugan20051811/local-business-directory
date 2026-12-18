import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import OwnerReviewsPage from "./OwnerReviewsPage";
import { replyToReview } from "../services/reviewApi";
import { fetchOwnerBusiness, fetchOwnerReviews } from "../services/ownerApi";

vi.mock("../services/ownerApi", () => ({
  fetchOwnerBusiness: vi.fn(),
  fetchOwnerReviews: vi.fn(),
}));

vi.mock("../services/reviewApi", () => ({
  replyToReview: vi.fn(),
}));

function renderPage() {
  return render(
    <MemoryRouter initialEntries={["/owner/listings/b1/reviews"]}>
      <Routes>
        <Route path="/owner/listings/:id/reviews" element={<OwnerReviewsPage />} />
      </Routes>
    </MemoryRouter>
  );
}

describe("OwnerReviewsPage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchOwnerBusiness.mockResolvedValue({ id: "b1", name: "Campus Bites" });
    fetchOwnerReviews.mockResolvedValue({
      content: [{
        id: "r1",
        userName: "Meena",
        rating: 5,
        comment: "Great food",
        createdAt: "2026-12-17T10:00:00Z",
        ownerReply: null,
      }],
      page: 0,
      size: 20,
      totalElements: 1,
      totalPages: 1,
    });
  });

  it("shows owner reviews and posts a reply", async () => {
    const user = userEvent.setup();
    replyToReview.mockResolvedValue({});
    renderPage();

    expect(await screen.findByText("Great food")).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: "Reply" }));
    await user.type(screen.getByLabelText("Your reply"), "Thanks!");
    await user.click(screen.getByRole("button", { name: "Post reply" }));

    await waitFor(() => {
      expect(replyToReview).toHaveBeenCalledWith("r1", { text: "Thanks!" });
      expect(fetchOwnerReviews).toHaveBeenCalledTimes(2);
    });
  });

  it("shows the saved reply in edit mode", async () => {
    const user = userEvent.setup();
    fetchOwnerReviews.mockResolvedValue({
      content: [{
        id: "r1",
        userName: "Meena",
        rating: 5,
        comment: "Great food",
        createdAt: "2026-12-17T10:00:00Z",
        ownerReply: { text: "Thanks for visiting!" },
      }],
      page: 0,
      size: 20,
      totalElements: 1,
      totalPages: 1,
    });
    renderPage();

    await user.click(await screen.findByRole("button", { name: "Edit reply" }));
    expect(screen.getByLabelText("Edit your reply")).toHaveValue("Thanks for visiting!");
  });
});
