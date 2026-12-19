import axios from "axios";

let warmup = null;

export function warmUpServer() {
  if (!warmup) {
    const request = axios
      .get(`${import.meta.env.VITE_API_BASE_URL}/health`, { timeout: 120000 })
      .then(() => true)
      .catch(() => false);
    warmup = request.then((available) => {
      if (!available) warmup = null;
      return available;
    });
  }
  return warmup;
}
