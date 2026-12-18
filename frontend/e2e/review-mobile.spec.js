import { expect, test } from "@playwright/test";

test("review form and actions fit a 360px viewport", async ({ page }) => {
  await page.addInitScript(() => {
    localStorage.setItem("lbd_auth", JSON.stringify({
      token: "test-token",
      user: { id: "user-1", name: "Meena", role: "USER" },
    }));
  });

  await page.route("**/api/v1/**", async (route) => {
    const url = new URL(route.request().url());
    const path = url.pathname.replace("/api/v1", "");

    if (path === "/businesses/b1") {
      await route.fulfill({
        json: {
          id: "b1",
          name: "Campus Bites",
          categorySlug: "restaurants",
          tags: [],
          address: {},
          hours: [],
          averageRating: 0,
          reviewCount: 0,
          studentDiscount: false,
          priceRange: 0,
        },
      });
    } else if (path === "/businesses/b1/offers") {
      await route.fulfill({ json: [] });
    } else if (path === "/businesses/b1/reviews/mine") {
      await route.fulfill({
        status: 404,
        contentType: "application/json",
        body: JSON.stringify({ message: "You have not reviewed this business" }),
      });
    } else if (path === "/businesses/b1/reviews") {
      await route.fulfill({
        json: { content: [], page: 0, size: 10, totalElements: 0, totalPages: 0 },
      });
    } else {
      await route.fulfill({ status: 404, json: { message: "Not found" } });
    }
  });

  await page.goto("/businesses/b1");
  await expect(page.getByRole("heading", { name: "Campus Bites" })).toBeVisible();
  await expect(page.getByLabel("Comment (optional)")).toBeVisible();

  const metrics = await page.evaluate(() => ({
    viewport: document.documentElement.clientWidth,
    document: document.documentElement.scrollWidth,
  }));
  expect(metrics.viewport).toBe(360);
  expect(metrics.document).toBeLessThanOrEqual(metrics.viewport);
  await expect(page.locator(".form-actions").first()).toHaveCSS("flex-wrap", "wrap");
});
