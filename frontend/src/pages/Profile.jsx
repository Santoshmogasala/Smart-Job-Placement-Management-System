import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { profileApi, errorMessage } from '../services/api';
import { Alert, Spinner } from '../components/ui';

export default function Profile() {
  const { user } = useAuth();
  const isStudent = user.role === 'STUDENT';
  const [form, setForm] = useState(null);
  const [msg, setMsg] = useState({ type: '', text: '' });

  useEffect(() => {
    if (user.role === 'ADMIN') return setForm({});
    (isStudent ? profileApi.getStudent() : profileApi.getRecruiter())
      .then(setForm)
      .catch((e) => setMsg({ type: 'error', text: errorMessage(e) }));
  }, [isStudent, user.role]);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const save = async (e) => {
    e.preventDefault();
    try {
      if (isStudent) await profileApi.saveStudent({ ...form, graduationYear: form.graduationYear ? Number(form.graduationYear) : null });
      else await profileApi.saveRecruiter(form);
      setMsg({ type: 'success', text: 'Profile saved' });
    } catch (err) {
      setMsg({ type: 'error', text: errorMessage(err) });
    }
  };

  if (!form) return <Spinner />;
  return (
    <div>
      <h2>My Profile</h2>
      <form className="card" onSubmit={save}>
        <p><b>{user.fullName}</b> · {user.email} · {user.role}</p>
        <Alert type={msg.type}>{msg.text}</Alert>
        {isStudent && (
          <div className="grid-2">
            <label>Phone<input value={form.phone || ''} onChange={set('phone')} /></label>
            <label>College<input value={form.college || ''} onChange={set('college')} /></label>
            <label>Degree<input value={form.degree || ''} onChange={set('degree')} /></label>
            <label>Graduation year<input type="number" value={form.graduationYear || ''} onChange={set('graduationYear')} /></label>
            <label>Skills<input value={form.skills || ''} onChange={set('skills')} /></label>
            <label>Resume link<input value={form.resumePath || ''} onChange={set('resumePath')} placeholder="https://drive.google.com/..." /></label>
          </div>
        )}
        {user.role === 'RECRUITER' && (
          <div className="grid-2">
            <label>Company name<input value={form.companyName || ''} onChange={set('companyName')} /></label>
            <label>Contact phone<input value={form.contactPhone || ''} onChange={set('contactPhone')} /></label>
          </div>
        )}
        {user.role !== 'ADMIN' && <button className="btn">Save</button>}
      </form>
    </div>
  );
}
