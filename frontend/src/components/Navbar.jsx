import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { notificationApi } from '../services/api';

export default function Navbar({ onMenu }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);

  useEffect(() => {
    let alive = true;
    const load = () => notificationApi.unread().then((c) => alive && setUnread(c)).catch(() => {});
    load();
    const t = setInterval(load, 30000);
    return () => {
      alive = false;
      clearInterval(t);
    };
  }, []);

  return (
    <header className="navbar">
      <button className="menu-btn" onClick={onMenu} aria-label="Toggle menu">☰</button>
      <Link to="/" className="brand">🎯 SmartPlacement</Link>
      <div className="spacer" />
      <Link to="/notifications" className="bell" title="Notifications">
        🔔{unread > 0 && <span className="bell-count">{unread}</span>}
      </Link>
      <span className="nav-user">{user.fullName} <small>({user.role})</small></span>
      <button className="btn btn-outline btn-sm" onClick={() => { logout(); navigate('/login'); }}>Logout</button>
    </header>
  );
}
