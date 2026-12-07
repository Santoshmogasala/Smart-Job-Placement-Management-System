import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { applicationApi, errorMessage } from '../services/api';
import { Alert, Empty, Spinner, StatusBadge } from '../components/ui';
import { fmtDate } from '../utils/format';

const FLOW = ['APPLIED', 'SHORTLISTED', 'INTERVIEW', 'SELECTED'];

function Progress({ status }) {
  if (status === 'REJECTED') return <div className="progress"><span className="step rejected">Rejected</span></div>;
  const idx = FLOW.indexOf(status);
  return (
    <div className="progress">
      {FLOW.map((s, i) => <span key={s} className={`step ${i <= idx ? 'done' : ''}`}>{s}</span>)}
    </div>
  );
}

export default function Applications() {
  const [apps, setApps] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => { applicationApi.mine().then(setApps).catch((e) => setError(errorMessage(e))); }, []);

  return (
    <div>
      <h2>My Applications</h2>
      <Alert>{error}</Alert>
      {!apps ? <Spinner /> : apps.length === 0 ? <Empty>You haven't applied to any job yet. <Link to="/jobs">Browse jobs</Link></Empty> :
        apps.map((a) => (
          <div key={a.id} className="card">
            <div className="app-card">
              <div>
                <h4><Link to={`/jobs/${a.jobId}`}>{a.jobTitle}</Link></h4>
                <div className="muted">{a.company} · Applied {fmtDate(a.appliedAt)}</div>
              </div>
              <StatusBadge status={a.status} />
            </div>
            <Progress status={a.status} />
          </div>
        ))}
    </div>
  );
}
