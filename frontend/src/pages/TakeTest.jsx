import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { testApi, errorMessage } from '../services/api';
import { Alert, Spinner } from '../components/ui';

const pad = (n) => String(n).padStart(2, '0');

export default function TakeTest() {
  const { id } = useParams();
  const [attempt, setAttempt] = useState(null);
  const [answers, setAnswers] = useState({});
  const [remaining, setRemaining] = useState(null);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const submitted = useRef(false);
  const started = useRef(false);

  useEffect(() => {
    if (started.current) return; // avoid double start in React StrictMode
    started.current = true;
    testApi.start(id).then((a) => {
      setAttempt(a);
      const end = new Date(a.startedAt).getTime() + a.durationMinutes * 60000;
      setRemaining(Math.max(0, Math.floor((end - Date.now()) / 1000)));
    }).catch((e) => setError(errorMessage(e)));
  }, [id]);

  const submit = useCallback(async () => {
    if (submitted.current || !attempt) return;
    submitted.current = true;
    try {
      const payload = Object.entries(answers).map(([questionId, selectedOption]) => ({ questionId: Number(questionId), selectedOption }));
      setResult(await testApi.submit(attempt.attemptId, payload));
    } catch (e) {
      submitted.current = false;
      setError(errorMessage(e));
    }
  }, [attempt, answers]);

  // countdown timer; auto-submit at zero
  useEffect(() => {
    if (remaining === null || result) return;
    if (remaining <= 0) { submit(); return; }
    const t = setTimeout(() => setRemaining((r) => r - 1), 1000);
    return () => clearTimeout(t);
  }, [remaining, result, submit]);

  if (error && !attempt) return <><Alert>{error}</Alert><Link to="/tests">Back to tests</Link></>;
  if (!attempt) return <Spinner text="Preparing your test..." />;

  if (result) {
    return (
      <div className="card center">
        <h2>Test Completed 🎉</h2>
        <div className="score">{result.score} / {result.totalMarks}</div>
        <p className="muted">{result.testTitle}</p>
        <Link className="btn" to="/tests">Back to tests</Link>
      </div>
    );
  }

  return (
    <div>
      <div className="test-bar">
        <h2>{attempt.title}</h2>
        <div className={`timer ${remaining < 60 ? 'danger' : ''}`}>⏱ {pad(Math.floor(remaining / 60))}:{pad(remaining % 60)}</div>
      </div>
      <Alert>{error}</Alert>
      {attempt.questions.map((q, i) => (
        <div key={q.id} className="card">
          <p><b>Q{i + 1}.</b> {q.questionText} <small className="muted">({q.marks} mark{q.marks > 1 ? 's' : ''})</small></p>
          {['A', 'B', 'C', 'D'].map((opt) => (
            <label key={opt} className={`option ${answers[q.id] === opt ? 'selected' : ''}`}>
              <input type="radio" name={`q${q.id}`} checked={answers[q.id] === opt} onChange={() => setAnswers({ ...answers, [q.id]: opt })} />
              {opt}) {q['option' + opt]}
            </label>
          ))}
        </div>
      ))}
      <button className="btn" onClick={submit}>Submit Test ({Object.keys(answers).length}/{attempt.questions.length} answered)</button>
    </div>
  );
}
