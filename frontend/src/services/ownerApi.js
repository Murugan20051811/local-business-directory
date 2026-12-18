import api from "./api";

export async function fetchOwnerDashboard(signal) {
  const { data } = await api.get("/owner/dashboard", { signal });
  return data;
}

export async function fetchOwnerListings(signal) {
  const { data } = await api.get("/owner/businesses", {
    params: { page: 0, size: 50 },
    signal,
  });
  return data;
}

export async function fetchOwnerBusiness(id, signal) {
  const { data } = await api.get(`/owner/businesses/${id}`, { signal });
  return data;
}

export async function createOwnerBusiness(payload) {
  const { data } = await api.post("/owner/businesses", payload);
  return data;
}

export async function updateOwnerBusiness(id, payload) {
  const { data } = await api.put(`/owner/businesses/${id}`, payload);
  return data;
}

export async function setOwnerBusinessActive(id, active) {
  const { data } = await api.patch(`/owner/businesses/${id}/active`, { active });
  return data;
}

export async function fetchOwnerOffers(businessId, signal) {
  const { data } = await api.get(`/owner/businesses/${businessId}/offers`, { signal });
  return data;
}

export async function createOwnerOffer(businessId, payload) {
  const { data } = await api.post(`/owner/businesses/${businessId}/offers`, payload);
  return data;
}

export async function updateOwnerOffer(offerId, payload) {
  const { data } = await api.put(`/owner/offers/${offerId}`, payload);
  return data;
}

export async function setOwnerOfferActive(offerId, active) {
  const { data } = await api.patch(`/owner/offers/${offerId}/active`, { active });
  return data;
}

export async function deleteOwnerOffer(offerId) {
  await api.delete(`/owner/offers/${offerId}`);
}

export async function fetchOwnerReviews(businessId, page = 0, signal) {
  const { data } = await api.get(`/owner/businesses/${businessId}/reviews`, {
    params: { page, size: 20 },
    signal,
  });
  return data;
}

export async function uploadOwnerBusinessImage(businessId, file) {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post(`/owner/businesses/${businessId}/images`, formData);
  return data;
}

export async function deleteOwnerBusinessImage(businessId, publicId) {
  await api.delete(`/owner/businesses/${businessId}/images`, { params: { publicId } });
}
