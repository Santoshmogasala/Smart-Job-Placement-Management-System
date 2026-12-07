import { StatusBadge } from './ui';
import { fmtDate } from '../utils/format';

export default function ApplicationCard({ app }) {
  return (
    <div className="card app-card">
      <div>
        <h4>{app.jobTitle}</h4>
        <div className="muted">{app.company} · Applied {fmtDate(app.appliedAt)}</div>
      </div>
      <StatusBadge status={app.status} />
    </div>
  );
}
