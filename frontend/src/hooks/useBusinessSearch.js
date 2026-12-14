import { useEffect, useState } from "react";
import { searchBusinesses } from "../services/businessApi";
import { errorMessage } from "../utils/errors";

export default function useBusinessSearch(params) {
  const key = JSON.stringify(params);
  const [result, setResult] = useState({ key: null, data: null, error: "" });

  useEffect(() => {
    const controller = new AbortController();
    searchBusinesses(JSON.parse(key), controller.signal)
      .then((data) => setResult({ key, data, error: "" }))
      .catch((err) => {
        if (err.code === "ERR_CANCELED") return;
        setResult({ key, data: null, error: errorMessage(err) });
      });
    return () => controller.abort();
  }, [key]);

  return {
    loading: result.key !== key,
    data: result.data,
    error: result.key === key ? result.error : "",
  };
}