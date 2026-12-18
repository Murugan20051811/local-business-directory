import { useEffect, useState } from "react";
import { errorMessage } from "../utils/errors";

/**
 * Runs fetcher(...args, signal). The fetcher must be a stable function (defined at module level),
 * and args must be plain values, so a changed argument starts a new request and cancels the old one.
 */
export default function useApiData(fetcher, args, refreshKey = 0) {
  const key = JSON.stringify([args, refreshKey]);
  const [result, setResult] = useState({ key: null, data: null, error: "", status: null });

  useEffect(() => {
    const controller = new AbortController();
    const [requestArgs] = JSON.parse(key);
    fetcher(...requestArgs, controller.signal)
      .then((data) => setResult({ key, data, error: "", status: 200 }))
      .catch((err) => {
        if (err.code === "ERR_CANCELED") return;
        setResult({ key, data: null, error: errorMessage(err), status: err.response?.status ?? null });
      });
    return () => controller.abort();
  }, [fetcher, key]);

  const current = result.key === key;
  return {
    loading: !current,
    data: current ? result.data : null,
    error: current ? result.error : "",
    status: current ? result.status : null,
  };
}