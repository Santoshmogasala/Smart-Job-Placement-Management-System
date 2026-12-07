import { useEffect, useState } from 'react';
import { notificationApi, errorMessage } from '../services/api';
import { Alert, Empty, Spinner } from '../components/ui';
import { fmtDateTime } from '../utils/format';

export default function Notifications() {
  const [items, setItems] = useState(null);
  const [error, setError] = useState('');
  const load = () => notificationApi.mine().then(setItems).catch((e) => setError(errorMessage(e)));
  useEffect(() => { load(); }, []);

  const read = async (n) => { if (!n.read) { await notificationApi.read(n.id); load(); } };
  const readAll = async () => { await notificationApi.readAll(); load(); };

  return (
    <div>
      <div className="section-head"><h2>Notifications</h2><button className="btn btn-outline btn-sm" onClick={readAll}>Mark all as read</button></div>
      <Alert>{error}</Alert>
      {!items ? <Spinner /> : items.length === 0 ? <Empty>You're all caught up.</Empty> :
        items.map((n) => (
          <div key={n.id} className={`card notif ${n.read ? '' : 'unread'}`} onClick={() => read(n)}>
            <div>{n.message}</div>
            <small className="muted">{fmtDateTime(n.createdAt)}</small>
          </div>
        ))}
    </div>
  );
}
