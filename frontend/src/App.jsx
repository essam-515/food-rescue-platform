import React, { useEffect, useState } from 'react';
import { apiRequest, subscribeToUpdates } from './api';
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
  const [revision, setRevision] = useState(0);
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
    if (!user) return;
    const refresh = () => setRevision(value => value + 1);
    return subscribeToUpdates(user.token, (event, data) => {
      const currentT = translations[localStorage.getItem('lang') || 'ar'];
      if (event === 'MEAL_CREATED') {
        notify(currentT.newMealToast(data.mealTitle, data.quantity));
      }
      if (event === 'ORDER_STATE_CHANGED') {
        notify(currentT.orderUpdateToast(data.orderId, data.newStatus));
      }
      refresh();
    }, refresh);
  }, [user]);

  const submitAuth = async (e) => {
    e.preventDefault();
    try {
      const path = isRegister ? '/auth/register' : '/auth/login';
      const res = await apiRequest(path, { method: 'POST', body: JSON.stringify(isRegister ? {...authForm, latitude: Number(authForm.latitude), longitude: Number(authForm.longitude)} : {email:authForm.email, password:authForm.password}) });
      localStorage.setItem('token', res.token);
      localStorage.setItem('user', JSON.stringify(res));
      setAuthForm(prev => ({...prev,password:''}));
      setUser(res);
      notify(`${t.welcome} ${res.fullName}`);
    } catch (err) {
      notify(err.message);
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setToast('');
    setAuthForm(prev => ({ ...prev, password: '' }));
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
                  </select>
                  {authForm.role !== 'BENEFICIARY' && (
                    <div className="geo-inputs">
                      <label>{t.latitude}<input type="number" step="any" min="-90" max="90" required
                        value={authForm.latitude} onChange={e=>setAuthForm({...authForm,latitude:e.target.value})} /></label>
                      <label>{t.longitude}<input type="number" step="any" min="-180" max="180" required
                        value={authForm.longitude} onChange={e=>setAuthForm({...authForm,longitude:e.target.value})} /></label>
                    </div>
                  )}
                  {authForm.role === 'DONOR' && (
                    <input placeholder={t.orgName} value={authForm.organizationName}
                      onChange={e => setAuthForm({ ...authForm, organizationName: e.target.value })} />
                  )}
                </>
              )}
              <input type="email" placeholder={t.email} value={authForm.email}
                onChange={e => setAuthForm({ ...authForm, email: e.target.value })} required />
              <input minLength={isRegister ? 8 : 1} maxLength={72} type="password" placeholder={t.password} value={authForm.password}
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
            {user.role === 'DONOR' && <DonorDashboard revision={revision} notify={notify} t={t} />}
            {user.role === 'VOLUNTEER' && <VolunteerDashboard notify={notify} t={t} revision={revision} />}
            {user.role === 'BENEFICIARY' && <BeneficiaryDashboard notify={notify} t={t} userId={user.userId} revision={revision} />}
            {user.role === 'ADMIN' && <AdminDashboard notify={notify} t={t} />}
          </>
        )}
      </div>

      {toast && <div role="status" className="toast">{toast}</div>}
    </div>
  );
}
