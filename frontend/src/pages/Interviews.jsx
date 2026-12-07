import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { interviewApi, errorMessage } from '../services/api';
import { Alert, Empty, Spinner, StatusBadge } from '../components/ui';
import { fmtDateTime } from '../utils/format';

export default function Interviews() {
  const { user } = useAuth();
  const [items, setItems] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => { interviewApi.mine().then(setItems).catch((e) => setError(errorMessage(e))); }, []);

  return (
    <div>
      <h2>Interviews</h2>
      <Alert>{error}</Alert>
      {!items ? <Spinner /> : items.length === 0 ? <Empty>No interviews scheduled.</Empty> :
        items.map((i) => (
          <div key={i.id} className="card app-card">
            <div>
              <h4>{i.jobTitle} <small className="muted">({i.company})</small></h4>
              <div className="muted">{i.interviewType} · {fmtDateTime(i.scheduledAt)}{user.role !== 'STUDENT' && ` · Candidate: ${i.studentName}`}</div>
            </div>
            <div className="row-actions">
              <StatusBadge status={i.status} />
              {i.meetingLink && <a className="btn btn-sm" href={i.meetingLink} target="_blank" rel="noreferrer">Join Interview</a>}
            </div>
          </div>
        ))}
    </div>
  );
}
