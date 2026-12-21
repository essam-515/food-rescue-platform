import React, { useEffect, useState } from 'react';
import { apiRequest } from '../api';

export default function AdminDashboard({ notify, t }) {
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);

  const load = async () => {
    try {
      const [s, u] = await Promise.all([apiRequest('/admin/stats'), apiRequest('/admin/users')]);
      setStats(s);
      setUsers(u);
    } catch (e) { notify(e.message); }
  };

  useEffect(() => { load(); }, []);

  const toggle = async (id) => {
    try {
      await apiRequest(`/admin/users/${id}/toggle-active`, { method: 'PATCH' });
      notify(t.accountUpdatedToast);
      load();
    } catch (e) { notify(e.message); }
  };

  return (
    <div>
      {stats && (
        <div className="grid">
          <div className="card"><h4>{t.totalUsers}</h4><h2>{stats.totalUsers}</h2></div>
          <div className="card"><h4>{t.totalMeals}</h4><h2>{stats.totalMeals}</h2></div>
          <div className="card"><h4>{t.activeOrders}</h4><h2>{stats.activeOrders}</h2></div>
          <div className="card"><h4>{t.deliveredOrders}</h4><h2>{stats.deliveredOrders}</h2></div>
        </div>
      )}
      <div className="card">
        <h3>{t.manageAccountsTitle}</h3>
        {users.map(u => (
          <div key={u.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 0', borderBottom: '1px solid #eee' }}>
            <div><strong>{u.fullName}</strong> ({u.role}) — {u.email}</div>
            <button disabled={u.role === 'ADMIN'} className={u.active ? 'danger' : ''} onClick={() => toggle(u.id)}>
              {u.active ? t.suspendBtn : t.activateBtn}
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
