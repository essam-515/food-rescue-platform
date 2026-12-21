import MealPhoto from './MealPhoto';
import React, { useEffect, useState } from 'react';
import { apiRequest } from '../api';

export default function DonorDashboard({ notify, t, revision }) {
  const [pending, setPending] = useState(false);
  const [meals, setMeals] = useState([]);
  const [form, setForm] = useState({
    title: '', description: '', quantity: 5, imageUrl: '', expiresAt: '', matchingStrategy: 'NEAREST'
  });

  const loadMeals = async () => {
    try { setMeals(await apiRequest('/meals/mine')); } catch (e) { notify(e.message); }
  };

  useEffect(() => { loadMeals(); }, [revision]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (pending) return;
    const field = e.currentTarget.elements.photo;
    const photo = field.files[0];
    if (photo && photo.size > 5242880) return notify(t.tooBig);
    setPending(true);
    try {
      let imageUrl = '';
      if (photo) {
        const data = new FormData();
        data.append('file', photo);
        imageUrl = (await apiRequest('/meals/images', {method:'POST', body:data})).imageUrl;
      }
      await apiRequest('/meals', {
        method: 'POST',
        body: JSON.stringify({ ...form, imageUrl, quantity: Number(form.quantity), expiresAt: new Date(form.expiresAt).toISOString() })
      });
      field.value = '';
      notify(t.mealPublishedToast);
      setForm({ title: '', description: '', quantity: 5, imageUrl: '', expiresAt: '', matchingStrategy: 'NEAREST' });
      loadMeals();
    } catch (err) {
      notify(err.message);
    } finally { setPending(false); }
  };

  return (
    <div>
      <div className="card">
        <h3>{t.addMealTitle}</h3>
        <form onSubmit={handleSubmit}>
          <input placeholder={t.mealTitlePlaceholder} value={form.title}
            onChange={e => setForm({ ...form, title: e.target.value })} required />
          <textarea placeholder={t.mealDescPlaceholder} value={form.description}
            onChange={e => setForm({ ...form, description: e.target.value })} required />
          <div className="grid">
            <div>
              <label>{t.quantityLabel}</label>
              <input type="number" min="1" value={form.quantity}
                onChange={e => setForm({ ...form, quantity: e.target.value })} required />
            </div>
            <div>
              <label>{t.expiryLabel}</label>
              <input type="datetime-local" value={form.expiresAt}
                onChange={e => setForm({ ...form, expiresAt: e.target.value })} required />
            </div>
            <div>
              <label>{t.strategyLabel}</label>
              <select value={form.matchingStrategy}
                onChange={e => setForm({ ...form, matchingStrategy: e.target.value })}>
                <option value="NEAREST">{t.strategyNearest}</option>
                <option value="HIGHEST_RATING">{t.strategyRating}</option>
                <option value="LEAST_ORDERS">{t.strategyLeast}</option>
              </select>
            </div>
          </div>
          <label>{t.photo}<input name="photo" type="file" accept="image/png,image/jpeg" /></label>
          <button disabled={pending} type="submit">{pending ? t.uploading : t.publishMealBtn}</button>
        </form>
      </div>

      <div className="card">
        <h3>{t.myMealsTitle}</h3>
        <div className="grid">
          {meals.map(m => (
            <div key={m.id} className="card">
              <MealPhoto meal={m} /><h4>{m.title}</h4>
              <p>{m.description}</p>
              <p>{t.qtyWord}: <strong>{m.quantity}</strong></p>
              <span className={`badge ${m.status}`}>{t.status[m.status] || m.status}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
