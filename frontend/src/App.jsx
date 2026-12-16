import React, { useEffect, useState } from 'react';
import { apiRequest } from './api';
import { translations } from './i18n';
import DonorDashboard from './components/DonorDashboard';
import VolunteerDashboard from './components/VolunteerDashboard';
import BeneficiaryDashboard from './components/BeneficiaryDashboard';
import AdminDashboard from './components/AdminDashboard';

export default function App() {
  const [lang, setLang] = useState(() => localStorage.getItem('lang') || 'ar');
  const t = translations[lang];

  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('user');
    return saved ? JSON.parse(saved) : null;
  });
  const [isRegister, setIsRegister] = useState(false);
  const [toast, setToast] = useState('');
  const [authForm, setAuthForm] = useState({
    fullName: '', email: '', password: '', role: 'DONOR', phone: '',
    latitude: 21.4225, longitude: 39.8262, organizationName: ''
  });

  useEffect(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
    localStorage.setItem('lang', lang);
  }, [lang]);

  const toggleLang = () => setLang(prev => (prev === 'ar' ? 'en' : 'ar'));

  const notify = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(''), 4000);
  };

  useEffect(() => {
    const es = new EventSource('/api/stream/events');
    es.addEventListener('MEAL_CREATED', (e) => {
      const d = JSON.parse(e.data);
      const currentT = translations[localStorage.getItem('lang') || 'ar'];
      notify(currentT.newMealToast(d.mealTitle, d.quantity));
    });
    es.addEventListener('ORDER_STATE_CHANGED', (e) => {
      const d = JSON.parse(e.data);
      const currentT = translations[localStorage.getItem('lang') || 'ar'];
      notify(currentT.orderUpdateToast(d.orderId, d.newStatus));
    });
    return () => es.close();
  }, []);

  const submitAuth = async (e) => {
    e.preventDefault();
    try {
      const path = isRegister ? '/auth/register' : '/auth/login';
      const res = await apiRequest(path, { method: 'POST', body: JSON.stringify(authForm) });
      localStorage.setItem('token', res.token);
      localStorage.setItem('user', JSON.stringify(res));
      setUser(res);
      notify(`${t.welcome} ${res.fullName}`);
    } catch (err) {
      notify(err.message);
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  return (
    <div>
      <header>
        <div><strong>{t.appTitle}</strong></div>
        <div className="header-actions">
          {user && (
            <>
              <span>{user.fullName} ({user.role})</span>
              <button className="secondary" onClick={logout}>{t.logout}</button>
            </>
          )}
          <button
            type="button"
            className="lang-btn"
            onClick={toggleLang}
            title={lang === 'ar' ? 'Switch to English' : 'التبديل إلى العربية'}
          >
            <span aria-hidden="true">🌐</span>
            <span>{t.switchLang}</span>
          </button>
        </div>
      </header>

      <div className="container">
        {!user ? (
          <div className="card" style={{ maxWidth: 480, margin: '40px auto' }}>
            <h2>{isRegister ? t.registerTitle : t.loginTitle}</h2>
            <form onSubmit={submitAuth}>
              {isRegister && (
                <>
                  <input placeholder={t.fullName} value={authForm.fullName}
                    onChange={e => setAuthForm({ ...authForm, fullName: e.target.value })} required />
                  <select value={authForm.role}
                    onChange={e => setAuthForm({ ...authForm, role: e.target.value })}>
                    <option value="DONOR">{t.roleDonor}</option>
                    <option value="VOLUNTEER">{t.roleVolunteer}</option>
                    <option value="BENEFICIARY">{t.roleBeneficiary}</option>
                    <option value="ADMIN">{t.roleAdmin}</option>
                  </select>
                  {authForm.role === 'DONOR' && (
                    <input placeholder={t.orgName} value={authForm.organizationName}
                      onChange={e => setAuthForm({ ...authForm, organizationName: e.target.value })} />
                  )}
                </>
              )}
              <input type="email" placeholder={t.email} value={authForm.email}
                onChange={e => setAuthForm({ ...authForm, email: e.target.value })} required />
              <input type="password" placeholder={t.password} value={authForm.password}
                onChange={e => setAuthForm({ ...authForm, password: e.target.value })} required />
              <button type="submit" style={{ width: '100%' }}>
                {isRegister ? t.registerBtn : t.loginBtn}
              </button>
            </form>
            <p style={{ textAlign: 'center', marginTop: 12 }}>
              <a href="#toggle" onClick={(e) => { e.preventDefault(); setIsRegister(!isRegister); }}>
                {isRegister ? t.hasAccount : t.noAccount}
              </a>
            </p>
          </div>
        ) : (
          <>
            {user.role === 'DONOR' && <DonorDashboard notify={notify} t={t} />}
            {user.role === 'VOLUNTEER' && <VolunteerDashboard notify={notify} t={t} />}
            {user.role === 'BENEFICIARY' && <BeneficiaryDashboard notify={notify} t={t} />}
            {user.role === 'ADMIN' && <AdminDashboard notify={notify} t={t} />}
          </>
        )}
      </div>

      {toast && <div className="toast">{toast}</div>}
    </div>
  );
}
