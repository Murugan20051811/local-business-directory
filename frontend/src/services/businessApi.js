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