import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import BusinessForm from "./BusinessForm";
import { fetchCategories } from "../services/businessApi";

vi.mock("../services/businessApi", () => ({
  fetchCategories: vi.fn(),
}));

describe("BusinessForm", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchCategories.mockResolvedValue([{ slug: "restaurants", name: "Restaurants" }]);
  });

  it("shows critical-edit warning when an approved listing changes its name", async () => {
    const business = {
      id: "b1",
      name: "Campus Bites",
      categorySlug: "restaurants",
      address: { street: "1 Main St", city: "Chennai", postalCode: "600001" },
      latitude: 13,
      longitude: 80,
      status: "APPROVED",
    };
    render(<BusinessForm business={business} onSubmit={vi.fn()} />);

    await screen.findByRole("option", { name: "Restaurants" });
    fireEvent.change(screen.getByLabelText("Business name"), {
      target: { value: "New Campus Bites" },
    });

    expect(screen.getByRole("status")).toHaveTextContent("will require admin re-approval");
  });

  it("maps backend fieldErrors onto the matching fields", async () => {
    const onSubmit = vi.fn().mockRejectedValue({
      response: {
        data: {
          fieldErrors: {
            name: "Name is required",
            "address.street": "Street is required",
          },
        },
      },
    });
    render(<BusinessForm onSubmit={onSubmit} />);
    await screen.findByRole("option", { name: "Restaurants" });

    fireEvent.submit(screen.getByRole("button", { name: "Create listing" }).closest("form"));

    await waitFor(() => {
      expect(screen.getByLabelText("Business name")).toBeInvalid();
      expect(screen.getByText("Street is required")).toBeInTheDocument();
    });
  });
});
