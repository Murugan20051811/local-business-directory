import { useEffect, useState } from "react";
import { fetchNearby } from "../services/businessService";

export default function useNearby(center, radiusKm) {
  const requestKey = `${center.lat}:${center.lng}:${radiusKm}`;
  const [state, setState] = useState({ resolvedKey: null, error: null, items: [] });

  useEffect(() => {
    let cancelled = false;
    fetchNearby({ lat: center.lat, lng: center.lng, radiusKm })
      .then((data) => {
        if (!cancelled) {
          setState({ resolvedKey: requestKey, error: null, items: data.content });
        }
      })
      .catch((err) => {
        if (!cancelled) {
          setState({ resolvedKey: requestKey, error: err.message, items: [] });
        }
      });
    return () => {
      cancelled = true;   // ignore a slow response from an older request
    };
  }, [center.lat, center.lng, radiusKm, requestKey]);

  const loading = state.resolvedKey !== requestKey;
  return {
    loading,
    error: loading ? null : state.error,
    items: state.items,
  };
}
