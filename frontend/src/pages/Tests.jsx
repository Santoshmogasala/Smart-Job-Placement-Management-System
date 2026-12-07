import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { testApi, errorMessage } from '../services/api';
import { Alert, Empty, Spinner } from '../components/ui';
import { fmtDateTime } from '../utils/format';

export default function Tests() {
  const [tests, setTests] = useState(null);
  const [attempts, setAttempts] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    testApi.list().then(setTests).catch((e) => setError(errorMessage(e)));
    testApi.attempts().then(setAttempts).catch(() => {});
  }, []);

  return (
    <div>
      <h2>Aptitude Tests</h2>
      <Alert>{error}</Alert>
      {!tests ? <Spinner /> : tests.length === 0 ? <Empty>No tests available.</Empty> : (
        <div className="job-grid">
          {tests.map((t) => (
            <div key={t.id} className="card">
              <h3>{t.title}</h3>
              <p className="muted">{t.description}</p>
              <div className="job-meta"><span>⏱ {t.durationMinutes} min</span><span>❓ {t.questionCount} questions</span><span>🏁 {t.totalMarks} marks</span></div>
              <Link className="btn" to={`/tests/${t.id}/take`}>Start Test</Link>
            </div>
          ))}
        </div>
      )}

      <h3>My Results</h3>
      {attempts.filter((a) => a.status === 'SUBMITTED').length === 0 ? <Empty>No completed tests yet.</Empty> : (
        <table className="table">
          <thead><tr><th>Test</th><th>Score</th><th>Submitted</th></tr></thead>
          <tbody>
            {attempts.filter((a) => a.status === 'SUBMITTED').map((a) => (
              <tr key={a.id}><td>{a.testTitle}</td><td><b>{a.score}</b> / {a.totalMarks}</td><td>{fmtDateTime(a.submittedAt)}</td></tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
