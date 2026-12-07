import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { adminApi, errorMessage } from '../services/api';
import { Alert, Spinner } from '../components/ui';
import { fmtDate } from '../utils/format';

export default function AdminUsers() {
  const { user: me } = useAuth();
  const [users, setUsers] = useState(null);
  const [error, setError] = useState('');
  const load = () => adminApi.users().then(setUsers).catch((e) => setError(errorMessage(e)));
  useEffect(() => { load(); }, []);

  const toggle = async (u) => {
    try { await adminApi.setActive(u.id, !u.active); load(); } catch (e) { setError(errorMessage(e)); }
  };

  return (
    <div>
      <h2>User Management</h2>
      <Alert>{error}</Alert>
      {!users ? <Spinner /> : (
        <table className="table">
          <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Joined</th><th>Status</th><th /></tr></thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.fullName}</td><td>{u.email}</td><td>{u.role}</td><td>{fmtDate(u.createdAt)}</td>
                <td><span className={`badge ${u.active ? 'badge-selected' : 'badge-rejected'}`}>{u.active ? 'Active' : 'Disabled'}</span></td>
                <td>{u.id !== me.id && <button className="btn btn-outline btn-sm" onClick={() => toggle(u)}>{u.active ? 'Deactivate' : 'Activate'}</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
