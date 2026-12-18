import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import ImageUploader from "./ImageUploader";
import { deleteOwnerBusinessImage, uploadOwnerBusinessImage } from "../services/ownerApi";

vi.mock("../services/ownerApi", () => ({
  deleteOwnerBusinessImage: vi.fn(),
  uploadOwnerBusinessImage: vi.fn(),
}));

describe("ImageUploader", () => {
  it("uploads a selected image and refreshes the gallery", async () => {
    const onChanged = vi.fn();
    uploadOwnerBusinessImage.mockResolvedValue({});
    render(<ImageUploader businessId="b1" businessName="Campus Bites" onChanged={onChanged} />);

    const image = new File(["image"], "cafe.png", { type: "image/png" });
    fireEvent.change(screen.getByLabelText(/Add an image/), { target: { files: [image] } });
    await waitFor(() => expect(screen.getByRole("button", { name: "Upload image" })).toBeEnabled());
    await userEvent.setup().click(screen.getByRole("button", { name: "Upload image" }));

    await waitFor(() => {
      expect(uploadOwnerBusinessImage).toHaveBeenCalledWith("b1", image);
      expect(onChanged).toHaveBeenCalledOnce();
    });
  });

  it("displays descriptive alt text and allows image removal", async () => {
    const user = userEvent.setup();
    const onChanged = vi.fn();
    deleteOwnerBusinessImage.mockResolvedValue();
    render(<ImageUploader businessId="b1" businessName="Campus Bites"
      images={[{ url: "https://cdn.example/cafe.png", publicId: "folder/cafe" }]} onChanged={onChanged} />);

    expect(screen.getByAltText("Photo of Campus Bites")).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: "Remove image" }));
    await waitFor(() => {
      expect(deleteOwnerBusinessImage).toHaveBeenCalledWith("b1", "folder/cafe");
      expect(onChanged).toHaveBeenCalledOnce();
    });
  });
});
