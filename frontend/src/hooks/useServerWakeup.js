import { useEffect, useState } from "react";
import api from "../services/api";

export default function useServerWakeup() {
  const [status, setStatus] = useState("checking");

  useEffect(() => {
    let cancelled = false;
    const slowTimer = setTimeout(() => {
      if (!cancelled) setStatus((current) => (current === "checking" ? "waking" : current));
    }, 4000);

    api.get("/health", { timeout: 90000 })
      .catch(() => {})
      .finally(() => {
        clearTimeout(slowTimer);
        if (!cancelled) setStatus("ready");
      });

    return () => {
      cancelled = true;
      clearTimeout(slowTimer);
    };
  }, []);

  return status;
}
