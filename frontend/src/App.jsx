import { useState } from "react";
import api from "./services/api";

function App() {
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const checkHealth = async () => {
    setLoading(true);
    setResult(null);
    setError(null);
    try {
      const response = await api.get("/health");
      setResult(response.data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <main style={{ padding: "2rem", fontFamily: "sans-serif" }}>
      <h1>Local Business Directory</h1>
      <button onClick={checkHealth} disabled={loading}>
        {loading ? "Checking..." : "Check backend health"}
      </button>
      {result && <pre>{JSON.stringify(result, null, 2)}</pre>}
      {error && <p role="alert" style={{ color: "crimson" }}>Error: {error}</p>}
    </main>
  );
}

export default App;