import { useEffect, useState } from 'react';
import { getHealth, type HealthResponse } from './api/health';

function App() {
  const [health, setHealth] = useState<HealthResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getHealth()
      .then(setHealth)                                  // store the result in state
      .catch((err: Error) => setError(err.message))   // keep the error text
      .finally(() => setLoading(false));                 // always stop "loading"
  }, []);

  return (
    <main>
      <h1>Smart Study Assistant </h1>
      {loading && <p>Checking backend…</p>}
      {error && <p>Backend unreachable: {error}</p>}
      {health && <p>Backend: {health.status} at {health.timestamp}</p>}
    </main>
  );
}

export default App;