import api from "./api";

export async function fetchMyReview(businessId, canWrite, userId, signal) {
  if (!canWrite || !userId) return null;

  try {
    const { data } = await api.get(`/businesses/${businessId}/reviews/mine`, { signal });
    return data;
  } catch (error) {
    if (error.response?.status === 404) return null;
    throw error;
  }
}

export async function fetchOwnedBusinessIds(role, userId, signal) {
  if (role !== "OWNER" || !userId) return [];

  const { data } = await api.get("/owner/businesses", {
    params: { page: 0, size: 50 },
    signal,
  });
  return data.content.map((business) => business.id);
}

export async function createReview(businessId, payload) {
  const { data } = await api.post(`/businesses/${businessId}/reviews`, payload);
  return data;
}

export async function updateReview(reviewId, payload) {
  const { data } = await api.put(`/reviews/${reviewId}`, payload);
  return data;
}

export async function deleteReview(reviewId) {
  await api.delete(`/reviews/${reviewId}`);
}

export async function replyToReview(reviewId, payload) {
  const { data } = await api.put(`/reviews/${reviewId}/reply`, payload);
  return data;
}
