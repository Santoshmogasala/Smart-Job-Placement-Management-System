import { label } from '../utils/format';

export function Spinner({ text = 'Loading...' }) {
  return <div className="center muted">{text}</div>;
}

export function Alert({ type = 'error', children }) {
  if (!children) return null;
  return <div className={`alert alert-${type}`}>{children}</div>;
}

export function StatusBadge({ status }) {
  return <span className={`badge badge-${(status || '').toLowerCase()}`}>{label(status)}</span>;
}

export function Empty({ children }) {
  return <div className="empty">{children}</div>;
}
