export function priceSymbols(priceRange) {
  return priceRange > 0 ? "₹".repeat(priceRange) : "";
}

export function prettyCategory(slug) {
  if (!slug) return "";
  const text = slug.replace(/-/g, " ");
  return text.charAt(0).toUpperCase() + text.slice(1);
}
export function ratingText(business) {
  return business.reviewCount > 0
    ? `★ ${business.averageRating.toFixed(1)} (${business.reviewCount})`
    : "No reviews yet";
}