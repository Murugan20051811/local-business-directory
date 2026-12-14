import api from "./api";

export async function fetchNearby({ lat, lng, radiusKm = 5, q, category, page = 0, size = 20 }) {
  const params = { lat, lng, radiusKm, page, size };
  if (q) params.q = q;
  if (category) params.category = category;
  const response = await api.get("/businesses/nearby", { params });
  return response.data;
}
