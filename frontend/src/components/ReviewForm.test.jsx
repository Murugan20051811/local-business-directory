import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import ReviewForm from "./ReviewForm";
import { createReview } from "../services/reviewApi";

vi.mock("../services/reviewApi", () => ({
  createReview: vi.fn(),
  updateReview: vi.fn(),
}));

describe("ReviewForm", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("requires a rating before submitting", async () => {
    const user = userEvent.setup();
    render(<ReviewForm businessId="b1" onSaved={vi.fn()} />);

    await user.click(screen.getByRole("button", { name: "Post review" }));

    expect(screen.getByRole("alert")).toHaveTextContent("Please choose a rating from 1 to 5.");
    expect(createReview).not.toHaveBeenCalled();
  });

  it("limits comments to 1000 characters and submits the selected rating", async () => {
    const user = userEvent.setup();
    createReview.mockResolvedValue({ id: "r1" });
    render(<ReviewForm businessId="b1" onSaved={vi.fn()} />);

    const comment = screen.getByLabelText("Comment (optional)");
    expect(comment).toHaveProperty("maxLength", 1000);
    fireEvent.change(comment, { target: { value: "x".repeat(1000) } });
    await user.click(screen.getByRole("button", { name: "4 stars" }));
    await user.click(screen.getByRole("button", { name: "Post review" }));

    await waitFor(() => {
      expect(createReview).toHaveBeenCalledWith("b1", {
        rating: 4,
        comment: "x".repeat(1000),
      });
    });
  });

  it("shows a server error without clearing the entered review", async () => {
    const user = userEvent.setup();
    createReview.mockRejectedValue(new Error("Review could not be saved"));
    render(<ReviewForm businessId="b1" onSaved={vi.fn()} />);

    await user.click(screen.getByRole("button", { name: "5 stars" }));
    await user.type(screen.getByLabelText("Comment (optional)"), "My comment");
    await user.click(screen.getByRole("button", { name: "Post review" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Review could not be saved");
    expect(screen.getByLabelText("Comment (optional)")).toHaveValue("My comment");
  });
});
