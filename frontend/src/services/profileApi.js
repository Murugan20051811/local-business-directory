import api from "./api";

export async function fetchProfile(signal) {
  const { data } = await api.get("/users/me", { signal });
  return data;
}

export async function updateProfile(payload) {
  const { data } = await api.put("/users/me", payload);
  return data;
}
