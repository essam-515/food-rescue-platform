import React, { useEffect, useState } from 'react';
import { apiRequest } from '../api';

export default function BeneficiaryDashboard({ notify, t }) {
  const [orders, setOrders] = useState([]);

  useEffect(() => {
    apiRequest('/orders').then(setOrders).catch(e => notify(e.message));
  }, []);

  return (
    <div className="card">
      <h3>{t.trackOrdersTitle}</h3>
      <div className="grid">
        {orders.map(o => (
          <div key={o.id} className="card">
            <h4>{t.orderPrefix}{o.id} — {o.meal?.title}</h4>
            <p>{t.donorLabel}: {o.meal?.donor?.businessName}</p>
            <p>{t.qtyWord}: {o.meal?.quantity} {t.portionsWord}</p>
            <span className={`badge ${o.status}`}>{o.status}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
