import MealPhoto from './MealPhoto';
import React, { useEffect, useState } from 'react';
import { apiRequest } from '../api';

export default function VolunteerDashboard({ notify, t, revision }) {
  const [pending, setPending] = useState(false);
  const [available, setAvailable] = useState([]);
  const [myOrders, setMyOrders] = useState([]);
  const [notifications, setNotifications] = useState([]);

  const [reload, setReload] = useState(0);
  useEffect(() => {
    let active = true;
    Promise.all([
      apiRequest('/orders/available'),
      apiRequest('/orders/my-deliveries'),
      apiRequest('/notifications')
    ]).then(([avail, mine, notifs]) => {
      if (!active) return;
      setAvailable(avail);
      setMyOrders(mine);
      setNotifications(notifs);
    }).catch(error => { if (active) notify(error.message); });
    return () => { active = false; };
  }, [revision, reload]);

  const act = async (id, action, beneficiaryId) => {
    const query = action === 'accept' ? '?' + new URLSearchParams({ beneficiaryId }) : '';
    setPending(true);
    try {
      await apiRequest(`/orders/${id}/${action}${query}`, { method: 'POST' });
      notify(t.orderUpdatedToast(action));
      setReload(value => value + 1);
    } catch (err) {
      setReload(value => value + 1);
      notify(err.message === 'Invalid beneficiary ID.' ? t.invalidBeneficiary : err.message);
    } finally {
      setPending(false);
    }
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
        <div className="section-title"><h3>{t.availableOrdersTitle}</h3>
          <button className="secondary" disabled={pending} onClick={() => setReload(n => n + 1)}>{t.refresh}</button>
        </div>
        <div className="grid">
          {available.map(o => (
            <div key={o.id} className="card">
              <MealPhoto meal={o.meal} /><h4>{t.orderPrefix}{o.id}: {o.meal?.title}</h4>
              <p>{o.meal?.description}</p>
              <p>{t.qtyWord}: {o.meal?.quantity}</p>
              <form onSubmit={event => {
                event.preventDefault();
                act(o.id, 'accept', event.currentTarget.elements.beneficiaryId.value);
              }}>
                <label>
                  {t.beneficiaryId}
                  <input name="beneficiaryId" type="text" inputMode="numeric" pattern="[1-9][0-9]*"
                    maxLength={18} required placeholder={t.beneficiaryHint} />
                </label>
                <button disabled={pending} type="submit">{t.acceptOrderBtn}</button>
              </form>
            </div>
          ))}
        </div>
      </div>

      <div className="card">
        <h3>{t.myDeliveriesTitle}</h3>
        <div className="grid">
          {myOrders.map(o => (
            <div key={o.id} className="card">
              <MealPhoto meal={o.meal} /><h4>{t.orderPrefix}{o.id}: {o.meal?.title}</h4>
              <span className={`badge ${o.status}`}>{t.status[o.status] || o.status}</span>
              <div style={{ marginTop: 12, display: 'flex', gap: 8 }}>
                {o.status === 'RESERVED' && (
                  <button disabled={pending} onClick={() => act(o.id, 'pickup')}>{t.pickupBtn}</button>
                )}
                {o.status === 'IN_DELIVERY' && (
                  <button disabled={pending} onClick={() => act(o.id, 'deliver')}>{t.deliverBtn}</button>
                )}
                {o.status === 'RESERVED' && (
                  <button className="danger" disabled={pending} onClick={() => act(o.id, 'cancel')}>{t.cancelBtn}</button>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
