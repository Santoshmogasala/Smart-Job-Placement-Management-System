import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { applicationApi, jobApi, errorMessage } from '../services/api';
import { Alert, Empty, Spinner, StatusBadge } from '../components/ui';
import { fmtDate } from '../utils/format';

// Allowed next steps (mirrors the backend workflow)
const NEXT = {
  APPLIED: ['SHORTLISTED', 'REJECTED'],
  SHORTLISTED: ['REJECTED'],
  INTERVIEW: ['SELECTED', 'REJECTED'],
  SELECTED: [],
  REJECTED: [],
};

function ScheduleForm({ app, onDone, onCancel }) {
  const [form, setForm] = useState({ scheduledAt: '', interviewType: 'Technical', meetingLink: '' });
  const [error, setError] = useState('');
  const submit = async (e) => {
    e.preventDefault();
    try { await applicationApi.schedule(app.id, form); onDone(); } catch (err) { setError(errorMessage(err)); }
  };
  return (
    <form className="inline-form" onSubmit={submit}>
      <Alert>{error}</Alert>
      <input type="datetime-local" required value={form.scheduledAt} onChange={(e) => setForm({ ...form, scheduledAt: e.target.value })} />
      <select value={form.interviewType} onChange={(e) => setForm({ ...form, interviewType: e.target.value })}>
        <option>Technical</option><option>HR</option><option>Managerial</option>
      </select>
      <input placeholder="Meeting link" value={form.meetingLink} onChange={(e) => setForm({ ...form, meetingLink: e.target.value })} />
      <button className="btn btn-sm">Schedule</button>
      <button type="button" className="btn btn-outline btn-sm" onClick={onCancel}>Cancel</button>
    </form>
  );
}

export default function Applicants() {
  const { id } = useParams();
  const [job, setJob] = useState(null);
  const [apps, setApps] = useState(null);
  const [scheduling, setScheduling] = useState(null);
  const [error, setError] = useState('');

  const load = () => jobApi.applicants(id).then(setApps).catch((e) => setError(errorMessage(e)));
  useEffect(() => { jobApi.get(id).then(setJob).catch(() => {}); load(); }, [id]);

  const setStatus = async (a, status) => {
    try { await applicationApi.setStatus(a.id, status); load(); } catch (e) { setError(errorMessage(e)); }
  };

  return (
    <div>
      <Link to="/recruiter/jobs">← Back to jobs</Link>
      <h2>Applicants{job && ` – ${job.title}`}</h2>
      <Alert>{error}</Alert>
      {!apps ? <Spinner /> : apps.length === 0 ? <Empty>No applications yet.</Empty> : apps.map((a) => (
        <div key={a.id} className="card">
          <div className="app-card">
            <div>
              <h4>{a.studentName} <small className="muted">{a.studentEmail}</small></h4>
              <div className="muted">{a.college || '—'} · Skills: {a.skills || '—'} · Applied {fmtDate(a.appliedAt)}</div>
              {a.resumePath && <a href={a.resumePath} target="_blank" rel="noreferrer">View resume</a>}
            </div>
            <StatusBadge status={a.status} />
          </div>
          <div className="row-actions">
            {a.status === 'APPLIED' && <button className="btn btn-sm" onClick={() => setStatus(a, 'SHORTLISTED')}>Shortlist</button>}
            {(a.status === 'SHORTLISTED' || a.status === 'INTERVIEW') && <button className="btn btn-sm" onClick={() => setScheduling(a.id)}>Schedule Interview</button>}
            {a.status === 'INTERVIEW' && <button className="btn btn-sm btn-success" onClick={() => setStatus(a, 'SELECTED')}>Select</button>}
            {NEXT[a.status].includes('REJECTED') && <button className="btn btn-sm btn-danger" onClick={() => setStatus(a, 'REJECTED')}>Reject</button>}
          </div>
          {scheduling === a.id && <ScheduleForm app={a} onCancel={() => setScheduling(null)} onDone={() => { setScheduling(null); load(); }} />}
        </div>
      ))}
    </div>
  );
}
