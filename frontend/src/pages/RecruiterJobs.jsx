import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { jobApi, errorMessage } from '../services/api';
import { Alert, Empty, Spinner, StatusBadge } from '../components/ui';
import { JOB_TYPES, fmtDate, fmtSalary, label } from '../utils/format';

const blank = { title: '', companyName: '', description: '', location: '', salaryMin: '', salaryMax: '', experienceLevel: 'Fresher', jobType: 'FULL_TIME', skills: '', lastDate: '' };

function JobForm({ initial, onSaved, onCancel }) {
  const [form, setForm] = useState(initial);
  const [error, setError] = useState('');
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    const num = (v) => (v === '' || v == null ? null : Number(v));
    const body = { ...form, salaryMin: num(form.salaryMin), salaryMax: num(form.salaryMax), lastDate: form.lastDate || null };
    try {
      if (form.id) await jobApi.update(form.id, body); else await jobApi.create(body);
      onSaved();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <form className="card" onSubmit={submit}>
      <h3>{form.id ? 'Edit Job' : 'Post a New Job'}</h3>
      <Alert>{error}</Alert>
      <div className="grid-2">
        <label>Title<input required value={form.title} onChange={set('title')} /></label>
        <label>Company<input value={form.companyName || ''} onChange={set('companyName')} /></label>
        <label>Location<input value={form.location || ''} onChange={set('location')} /></label>
        <label>Experience
          <select value={form.experienceLevel || ''} onChange={set('experienceLevel')}>
            <option>Fresher</option><option>1-3 years</option><option>3-5 years</option><option>5+ years</option>
          </select>
        </label>
        <label>Salary min (LPA)<input type="number" min="0" step="0.1" value={form.salaryMin ?? ''} onChange={set('salaryMin')} /></label>
        <label>Salary max (LPA)<input type="number" min="0" step="0.1" value={form.salaryMax ?? ''} onChange={set('salaryMax')} /></label>
        <label>Job type
          <select value={form.jobType || 'FULL_TIME'} onChange={set('jobType')}>{JOB_TYPES.map((t) => <option key={t} value={t}>{label(t)}</option>)}</select>
        </label>
        <label>Last date to apply<input type="date" value={form.lastDate || ''} onChange={set('lastDate')} /></label>
      </div>
      <label>Skills (comma separated)<input value={form.skills || ''} onChange={set('skills')} placeholder="Java, Spring Boot, SQL" /></label>
      <label>Description<textarea required rows="5" value={form.description || ''} onChange={set('description')} /></label>
      <div className="row-actions"><button className="btn">Save</button><button type="button" className="btn btn-outline" onClick={onCancel}>Cancel</button></div>
    </form>
  );
}

export default function RecruiterJobs() {
  const [jobs, setJobs] = useState(null);
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState('');

  const load = () => jobApi.mine().then(setJobs).catch((e) => setError(errorMessage(e)));
  useEffect(() => { load(); }, []);

  const toggle = async (j) => {
    try { j.status === 'OPEN' ? await jobApi.close(j.id) : await jobApi.reopen(j.id); load(); }
    catch (e) { setError(errorMessage(e)); }
  };

  if (editing) return <JobForm initial={editing} onCancel={() => setEditing(null)} onSaved={() => { setEditing(null); load(); }} />;

  return (
    <div>
      <div className="section-head"><h2>Jobs</h2><button className="btn" onClick={() => setEditing(blank)}>+ Post Job</button></div>
      <Alert>{error}</Alert>
      {!jobs ? <Spinner /> : jobs.length === 0 ? <Empty>No jobs posted yet.</Empty> : (
        <table className="table">
          <thead><tr><th>Title</th><th>Location</th><th>Salary</th><th>Last date</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            {jobs.map((j) => (
              <tr key={j.id}>
                <td>{j.title}<div className="muted">{j.company}</div></td>
                <td>{j.location}</td>
                <td>{fmtSalary(j.salaryMin, j.salaryMax)}</td>
                <td>{fmtDate(j.lastDate)}</td>
                <td><StatusBadge status={j.status} /></td>
                <td className="row-actions">
                  <Link className="btn btn-sm" to={`/recruiter/jobs/${j.id}/applicants`}>Applicants</Link>
                  <button className="btn btn-outline btn-sm" onClick={() => setEditing({ ...blank, ...j, companyName: j.company })}>Edit</button>
                  <button className="btn btn-outline btn-sm" onClick={() => toggle(j)}>{j.status === 'OPEN' ? 'Close' : 'Reopen'}</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
