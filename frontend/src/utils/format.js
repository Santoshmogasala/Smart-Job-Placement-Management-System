export const fmtDate = (v) => (v ? new Date(v).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' }) : '—');
export const fmtDateTime = (v) =>
  v ? new Date(v).toLocaleString(undefined, { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' }) : '—';
export const fmtSalary = (min, max) => {
  if (min == null && max == null) return 'Not disclosed';
  if (min != null && max != null) return `₹${min} - ₹${max} LPA`;
  return `₹${min ?? max} LPA`;
};
export const JOB_TYPES = ['FULL_TIME', 'PART_TIME', 'INTERNSHIP', 'CONTRACT'];
export const label = (s) => (s ? s.replaceAll('_', ' ') : '');
