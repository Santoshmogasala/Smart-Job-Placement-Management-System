import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { errorMessage } from '../services/api';
import { Alert } from '../components/ui';

const empty = { fullName: '', email: '', password: '', role: 'STUDENT', phone: '', college: '', degree: '', graduationYear: '', skills: '', companyName: '' };

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState(empty);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    if (form.password.length < 6) return setError('Password must be at least 6 characters');
    setBusy(true);
    try {
      await register({ ...form, graduationYear: form.graduationYear ? Number(form.graduationYear) : null });
      navigate('/');
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="card auth-card wide" onSubmit={submit}>
        <h2>Create your account</h2>
        <Alert>{error}</Alert>
        <label>I am a
          <select value={form.role} onChange={set('role')}>
            <option value="STUDENT">Student</option>
            <option value="RECRUITER">Recruiter</option>
          </select>
        </label>
        <div className="grid-2">
          <label>Full name<input required value={form.fullName} onChange={set('fullName')} /></label>
          <label>Email<input type="email" required value={form.email} onChange={set('email')} /></label>
          <label>Password<input type="password" required value={form.password} onChange={set('password')} /></label>
          <label>Phone<input value={form.phone} onChange={set('phone')} /></label>
        </div>
        {form.role === 'STUDENT' ? (
          <div className="grid-2">
            <label>College<input value={form.college} onChange={set('college')} /></label>
            <label>Degree<input value={form.degree} onChange={set('degree')} /></label>
            <label>Graduation year<input type="number" min="2000" max="2100" value={form.graduationYear} onChange={set('graduationYear')} /></label>
            <label>Skills (comma separated)<input placeholder="Java, SQL, React" value={form.skills} onChange={set('skills')} /></label>
          </div>
        ) : (
          <label>Company name<input required value={form.companyName} onChange={set('companyName')} /></label>
        )}
        <button className="btn" disabled={busy}>{busy ? 'Creating...' : 'Register'}</button>
        <p className="muted center">Already registered? <Link to="/login">Login</Link></p>
      </form>
    </div>
  );
}
