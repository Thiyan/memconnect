import { useEffect, useState, type DependencyList } from "react";
import { errorMessage } from "../services/api";

/**
 * Loads data from the API and re-loads when deps change.
 * Pass null as the loader to skip loading (e.g. in demo mode).
 */
export function useApiData<T>(load: (() => Promise<T>) | null, deps: DependencyList) {
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState(Boolean(load));
  const [error, setError] = useState("");

  useEffect(() => {
    if (!load) {
      setLoading(false);
      return;
    }
    let cancelled = false;
    setLoading(true);
    setError("");
    load()
      .then((result) => !cancelled && setData(result))
      .catch((e: unknown) => !cancelled && setError(errorMessage(e)))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);

  return { data, loading, error };
}
