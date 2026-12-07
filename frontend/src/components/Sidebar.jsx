import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const LINKS = {
  STUDENT: [
    ['/', '📊 Dashboard'],
    ['/jobs', '💼 Find Jobs'],
    ['/applications', '📄 My Applications'],
    ['/tests', '📝 Aptitude Tests'],
    ['/interviews', '🎤 Interviews'],
    ['/notifications', '🔔 Notifications'],
    ['/profile', '👤 Profile'],
  ],
  RECRUITER: [
    ['/', '📊 Dashboard'],
    ['/recruiter/jobs', '💼 My Jobs'],
    ['/interviews', '🎤 Interviews'],
    ['/manage/tests', '📝 Questions & Tests'],
    ['/notifications', '🔔 Notifications'],
    ['/profile', '👤 Profile'],
  ],
  ADMIN: [
    ['/', '📊 Dashboard'],
    ['/admin/users', '👥 Users'],
    ['/recruiter/jobs', '💼 All Jobs'],
    ['/manage/tests', '📝 Questions & Tests'],
    ['/interviews', '🎤 Interviews'],
  ],
};

export default function Sidebar({ open, onNavigate }) {
  const { user } = useAuth();
  return (
    <aside className={`sidebar ${open ? 'open' : ''}`}>
      {LINKS[user.role].map(([to, text]) => (
        <NavLink key={to} to={to} end={to === '/'} onClick={onNavigate} className={({ isActive }) => (isActive ? 'active' : '')}>
          {text}
        </NavLink>
      ))}
    </aside>
  );
}
