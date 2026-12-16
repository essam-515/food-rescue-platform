import React, { useEffect, useState } from 'react';
import { apiRequest } from '../api';

export default function VolunteerDashboard({ notify, t }) {
  const [available, setAvailable] = useState([]);
  const [myOrders, setMyOrders] = useState([]);
  const [notifications, setNotifications] = useState([]);

  const loadAll = async () => {
    try {
      const [avail, mine, notifs] = await Promise.all([
        apiRequest('/orders/available'),
        apiRequest('/orders/my-deliveries'),
        apiRequest('/notifications')
      ]);
      setAvailable(avail);
      setMyOrders(mine);
      setNotifications(notifs);
    } catch (e) { notify(e.message); }
  };

  useEffect(() => { loadAll(); }, []);

  const act = async (id, action) => {
    try {
      await apiRequest(`/orders/${id}/${action}`, { method: 'POST' });
      notify(t.orderUpdatedToast(action));
      loadAll();
    } catch (e) { notify(e.message); }
  };

  return (
    <div>
      <div className="card">
        <h3>{t.notificationsTitle}</h3>
        {notifications.length === 0 ? <p>{t.noNotifications}</p> :
          notifications.slice(0, 5).map(n => (
            <div key={n.id} style={{ padding: '8px 0', borderBottom: '1px solid #eee' }}>
              <strong>{n.title}</strong> — {n.message}
            </div>
          ))}
      </div>

      <div className="card">
        <h3>{t.availableOrdersTitle}</h3>
        <div className="grid">
          {available.map(o => (
            <div key={o.id} className="card">
              <h4>{t.orderPrefix}{o.id}: {o.meal?.title}</h4>
              <p>{o.meal?.description}</p>
              <p>{t.qtyWord}: {o.meal?.quantity}</p>
              <button onClick={() => act(o.id, 'accept')}>{t.acceptOrderBtn}</button>
            </div>
          ))}
        </div>
      </div>

      <div className="card">
        <h3>{t.myDeliveriesTitle}</h3>
        <div className="grid">
          {myOrders.map(o => (
            <div key={o.id} className="card">
              <h4>{t.orderPrefix}{o.id}: {o.meal?.title}</h4>
              <span className={`badge ${o.status}`}>{o.status}</span>
              <div style={{ marginTop: 12, display: 'flex', gap: 8 }}>
                {o.status === 'RESERVED' && (
                  <button onClick={() => act(o.id, 'pickup')}>{t.pickupBtn}</button>
                )}
                {o.status === 'IN_DELIVERY' && (
                  <button onClick={() => act(o.id, 'deliver')}>{t.deliverBtn}</button>
                )}
                {(o.status === 'RESERVED' || o.status === 'IN_DELIVERY') && (
                  <button className="danger" onClick={() => act(o.id, 'cancel')}>{t.cancelBtn}</button>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
