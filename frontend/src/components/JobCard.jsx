import { Link } from 'react-router-dom';
import { fmtDate, fmtSalary, label } from '../utils/format';

export default function JobCard({ job, actions }) {
  return (
    <div className="card job-card">
      <div className="job-head">
        <div>
          <h3><Link to={`/jobs/${job.id}`}>{job.title}</Link></h3>
          <div className="muted">{job.company || 'Company'} · {job.location || 'Remote / Any'}</div>
        </div>
        <span className="tag">{label(job.jobType)}</span>
      </div>
      <div className="job-meta">
        <span>💰 {fmtSalary(job.salaryMin, job.salaryMax)}</span>
        <span>🎓 {job.experienceLevel || 'Any'}</span>
        <span>⏳ Apply by {fmtDate(job.lastDate)}</span>
      </div>
      {job.skills && <div className="skills">{job.skills.split(',').map((s) => <span key={s} className="chip">{s.trim()}</span>)}</div>}
      <div className="row-actions">
        <Link className="btn btn-outline btn-sm" to={`/jobs/${job.id}`}>View Details</Link>
        {actions}
      </div>
    </div>
  );
}
