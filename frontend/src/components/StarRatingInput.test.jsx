import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import StarRatingInput from "./StarRatingInput";

describe("StarRatingInput", () => {
  it("selects a rating and exposes the selected value accessibly", async () => {
    const user = userEvent.setup();
    const onChange = vi.fn();
    const { rerender } = render(<StarRatingInput value={0} onChange={onChange} />);

    await user.click(screen.getByRole("button", { name: "3 stars" }));
    expect(onChange).toHaveBeenCalledWith(3);

    rerender(<StarRatingInput value={3} onChange={onChange} />);
    expect(screen.getByRole("button", { name: "3 stars" })).toHaveAttribute("aria-pressed", "true");
    expect(screen.getByText("3 out of 5")).toBeInTheDocument();
  });

  it("supports keyboard selection", async () => {
    const user = userEvent.setup();
    const onChange = vi.fn();
    render(<StarRatingInput value={0} onChange={onChange} />);

    screen.getByRole("button", { name: "2 stars" }).focus();
    await user.keyboard("{Enter}");

    expect(onChange).toHaveBeenCalledWith(2);
  });
});
