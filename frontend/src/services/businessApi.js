import api from "./api";

/** params: { q, category, studentDiscount, page, size }. Undefined values are not sent. */
export async function searchBusinesses(params, signal) {
  const { data } = await api.get("/businesses", { params, signal });
  return data;
}

export async function fetchCategories() {
  const { data } = await api.get("/categories");
  return data;
}
export async function fetchBusiness(id, signal) {
  const { data } = await api.get(`/businesses/${id}`, { signal });
  return data;
}

export async function fetchOffers(id, signal) {
  const { data } = await api.get(`/businesses/${id}/offers`, { signal });
  return data;
}

export async function fetchReviews(id, page, signal) {
  const { data } = await api.get(`/businesses/${id}/reviews`, {
    params: { page, size: 10 },
    signal,
  });
  return data;
}