import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { jobApi, errorMessage } from '../services/api';
import { Alert, Spinner } from '../components/ui';
import { fmtDate, fmtSalary, label } from '../utils/format';

export default function JobDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [job, setJob] = useState(null);
  const [resume, setResume] = useState('');
  const [msg, setMsg] = useState({ type: '', text: '' });

  useEffect(() => {
    jobApi.get(id).then(setJob).catch((e) => setMsg({ type: 'error', text: errorMessage(e) }));
  }, [id]);

  const apply = async () => {
    try {
      await jobApi.apply(id, resume || null);
      setMsg({ type: 'success', text: 'Application submitted! Track it under My Applications.' });
    } catch (e) {
      setMsg({ type: 'error', text: errorMessage(e) });
    }
  };

  if (!job) return msg.text ? <Alert>{msg.text}</Alert> : <Spinner />;
  return (
    <div className="card">
      <button className="btn btn-outline btn-sm" onClick={() => navigate(-1)}>← Back</button>
      <h2>{job.title}</h2>
      <div className="muted">{job.company} · {job.location} · <span className="tag">{label(job.jobType)}</span> · {job.status}</div>
      <div className="job-meta">
        <span>💰 {fmtSalary(job.salaryMin, job.salaryMax)}</span>
        <span>🎓 {job.experienceLevel || 'Any'}</span>
        <span>⏳ Apply by {fmtDate(job.lastDate)}</span>
      </div>
      {job.skills && <div className="skills">{job.skills.split(',').map((s) => <span key={s} className="chip">{s.trim()}</span>)}</div>}
      <h4>Description</h4>
      <p className="pre">{job.description}</p>

      <Alert type={msg.type}>{msg.text}</Alert>
      {user.role === 'STUDENT' && job.status === 'OPEN' && msg.type !== 'success' && (
        <div className="apply-box">
          <input placeholder="Resume link (optional – defaults to your profile resume)" value={resume} onChange={(e) => setResume(e.target.value)} />
          <button className="btn" onClick={apply}>Apply Now</button>
        </div>
      )}
    </div>
  );
}
