import { useEffect, useState } from 'react';
import { jobApi, errorMessage } from '../services/api';
import JobCard from '../components/JobCard';
import { Alert, Empty, Spinner } from '../components/ui';
import { JOB_TYPES, label } from '../utils/format';

const blank = { q: '', location: '', experience: '', jobType: '', skills: '', minSalary: '' };

export default function Jobs() {
  const [filters, setFilters] = useState(blank);
  const [applied, setApplied] = useState(blank);
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    const params = { page, size: 6 };
    Object.entries(applied).forEach(([k, v]) => v !== '' && (params[k] = v));
    setData(null);
    jobApi.search(params).then(setData).catch((e) => setError(errorMessage(e)));
  }, [applied, page]);

  const set = (k) => (e) => setFilters({ ...filters, [k]: e.target.value });
  const search = (e) => { e.preventDefault(); setPage(0); setApplied(filters); };
  const reset = () => { setFilters(blank); setApplied(blank); setPage(0); };

  return (
    <div>
      <h2>Find Jobs</h2>
      <form className="card filters" onSubmit={search}>
        <input placeholder="Search title, company, skill..." value={filters.q} onChange={set('q')} />
        <input placeholder="Location" value={filters.location} onChange={set('location')} />
        <select value={filters.experience} onChange={set('experience')}>
          <option value="">Any experience</option>
          <option>Fresher</option><option>1-3 years</option><option>3-5 years</option><option>5+ years</option>
        </select>
        <select value={filters.jobType} onChange={set('jobType')}>
          <option value="">Any type</option>
          {JOB_TYPES.map((t) => <option key={t} value={t}>{label(t)}</option>)}
        </select>
        <input placeholder="Skill" value={filters.skills} onChange={set('skills')} />
        <input type="number" min="0" placeholder="Min salary (LPA)" value={filters.minSalary} onChange={set('minSalary')} />
        <button className="btn">Search</button>
        <button type="button" className="btn btn-outline" onClick={reset}>Reset</button>
      </form>

      <Alert>{error}</Alert>
      {!data ? <Spinner /> : data.content.length === 0 ? <Empty>No jobs match your search.</Empty> : (
        <>
          <div className="muted">{data.totalElements} job(s) found</div>
          <div className="job-grid">{data.content.map((j) => <JobCard key={j.id} job={j} />)}</div>
          <div className="pager">
            <button className="btn btn-outline btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>← Prev</button>
            <span>Page {data.page + 1} of {Math.max(data.totalPages, 1)}</span>
            <button className="btn btn-outline btn-sm" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next →</button>
          </div>
        </>
      )}
    </div>
  );
}
