import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import ReplyForm from "./ReplyForm";
import { replyToReview } from "../services/reviewApi";

vi.mock("../services/reviewApi", () => ({
  replyToReview: vi.fn(),
}));

describe("ReplyForm", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("limits replies to 1000 characters and submits the trimmed reply", async () => {
    const user = userEvent.setup();
    replyToReview.mockResolvedValue({});
    render(<ReplyForm review={{ id: "r1" }} onSaved={vi.fn()} onCancel={vi.fn()} />);

    const textarea = screen.getByLabelText("Your reply");
    expect(textarea).toHaveProperty("maxLength", 1000);
    fireEvent.change(textarea, { target: { value: " Thanks " } });
    await user.click(screen.getByRole("button", { name: "Post reply" }));

    await waitFor(() => {
      expect(replyToReview).toHaveBeenCalledWith("r1", { text: "Thanks" });
    });
  });
});
