import MealPhoto from './MealPhoto';
import React, { useEffect, useState } from 'react';
import { apiRequest } from '../api';

export default function BeneficiaryDashboard({ notify, t, userId, revision }) {
  const [orders, setOrders] = useState(null);

  useEffect(() => {
    let active = true;
    apiRequest('/orders').then(list => {
      if (active) setOrders(list);
    }).catch(error => { if (active) notify(error.message); });
    return () => { active = false; };
  }, [revision]);

  return (
    <div className="card">
      <h3>{t.trackOrdersTitle}</h3>
      <p>{t.beneficiaryId} <strong dir="ltr">{userId}</strong></p>
      <p>{t.shareBeneficiaryId}</p>
      {orders?.length === 0 && <p>{t.noOrders}</p>}
      <div className="grid">
        {orders?.map(o => (
          <div key={o.id} className="card">
            <MealPhoto meal={o.meal} /><h4>{t.orderPrefix}{o.id} — {o.meal?.title}</h4>
            <p>{t.donorLabel}: {o.meal?.donor?.businessName}</p>
            <p>{t.qtyWord}: {o.meal?.quantity} {t.portionsWord}</p>
            <span className={`badge ${o.status}`}>{t.status[o.status] || o.status}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
