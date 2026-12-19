import axios from "axios";
import { loadAuth } from "./authStorage";
import { warmUpServer } from "./serverWarmup";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 30000,
});

let onUnauthorized = null;

export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

api.interceptors.request.use((config) => {
  const auth = loadAuth();
  if (auth?.token) {
    config.headers.Authorization = `Bearer ${auth.token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const config = error.config;
    const noAnswer = error.code === "ECONNABORTED" || !error.response;
    if (config && noAnswer && config.method === "get" && !config._retried) {
      config._retried = true;
      if (await warmUpServer()) {
        return api(config);
      }
    }
    return Promise.reject(error);
  }
);

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const sentToken = Boolean(error.config?.headers?.Authorization);
    const isLogin = error.config?.url?.includes("/auth/login");
    if (error.response?.status === 401 && sentToken && !isLogin && onUnauthorized) {
      onUnauthorized();
    }
    return Promise.reject(error);
  }
);

export default api;