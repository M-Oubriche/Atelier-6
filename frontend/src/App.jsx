import { useEffect, useState } from 'react';
import { clearSession, getStoredSession } from './api/client';
import LoginForm from './components/LoginForm';
import UsersTab from './components/UsersTab';
import ProfilesTab from './components/ProfilesTab';
import PermissionsTab from './components/PermissionsTab';

export default function App() {
  const [session, setSession] = useState(() => getStoredSession());
  const [activeTab, setActiveTab] = useState('users');

  useEffect(() => {
    const handleUnauthorized = () => setSession(null);
    window.addEventListener('atelier6:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('atelier6:unauthorized', handleUnauthorized);
  }, []);

  function handleLogout() {
    clearSession();
    setSession(null);
  }

  if (!session) {
    return <LoginForm onLoginSuccess={setSession} />;
  }

  const roleLabels = (session.roles || [])
    .filter((r) => r.startsWith('ROLE_'))
    .join(', ');

  return (
    <div className="app">
      <header className="topbar">
        <div className="topbar-inner">
          <div>
            <h1>Gestion des Profils et Droits</h1>
            <p className="muted small-text">
              Connecté : <strong>{session.username}</strong>
              {roleLabels ? ` (${roleLabels})` : ''}
            </p>
          </div>
          <button type="button" className="btn" onClick={handleLogout}>
            Déconnexion
          </button>
        </div>
      </header>

      <main className="container">
        <nav className="tabs">
          <button
            type="button"
            className={activeTab === 'users' ? 'tab active' : 'tab'}
            onClick={() => setActiveTab('users')}
          >
            Utilisateurs
          </button>
          <button
            type="button"
            className={activeTab === 'profiles' ? 'tab active' : 'tab'}
            onClick={() => setActiveTab('profiles')}
          >
            Profils
          </button>
          <button
            type="button"
            className={activeTab === 'permissions' ? 'tab active' : 'tab'}
            onClick={() => setActiveTab('permissions')}
          >
            Droits / Permissions
          </button>
        </nav>

        {activeTab === 'users' && <UsersTab />}
        {activeTab === 'profiles' && <ProfilesTab />}
        {activeTab === 'permissions' && <PermissionsTab />}
      </main>
    </div>
  );
}
