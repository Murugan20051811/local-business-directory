import api from "./api";

export async function fetchAdminBusinesses(status = "PENDING", signal) {
  const { data } = await api.get("/admin/businesses", {
    params: { status, page: 0, size: 50 },
    signal,
  });
  return data;
}

export async function changeAdminBusinessStatus(id, status, reason = "") {
  const { data } = await api.patch(`/admin/businesses/${id}/status`, { status, reason });
  return data;
}

export async function fetchAdminStats(signal) {
  const { data } = await api.get("/admin/stats", { signal });
  return data;
}

export async function fetchAdminUsers(signal) {
  const { data } = await api.get("/admin/users", { params: { page: 0, size: 100 }, signal });
  return data;
}

export async function setAdminUserEnabled(id, enabled) {
  const { data } = await api.patch(`/admin/users/${id}/enabled`, { enabled });
  return data;
}

export async function fetchAdminCategories(signal) {
  const { data } = await api.get("/admin/categories", { signal });
  return data;
}

export async function saveAdminCategory(id, payload) {
  const { data } = id
    ? await api.put(`/admin/categories/${id}`, payload)
    : await api.post("/admin/categories", payload);
  return data;
}

export async function setAdminCategoryActive(id, active) {
  const { data } = await api.patch(`/admin/categories/${id}/active`, { active });
  return data;
}

export async function fetchAdminReviews(hidden, signal) {
  const { data } = await api.get("/admin/reviews", { params: { hidden, page: 0, size: 100 }, signal });
  return data;
}

export async function setAdminReviewHidden(id, hidden) {
  const { data } = await api.patch(`/admin/reviews/${id}/hidden`, { hidden });
  return data;
}

export async function fetchAdminReports(status, signal) {
  const { data } = await api.get("/admin/reports", { params: { status, page: 0, size: 100 }, signal });
  return data;
}

export async function setAdminReportStatus(id, status) {
  const { data } = await api.patch(`/admin/reports/${id}`, { status });
  return data;
}

export async function createReport(payload) {
  const { data } = await api.post("/reports", payload);
  return data;
}
