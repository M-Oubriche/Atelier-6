import { useState } from 'react';
import { restRequest, saveSession } from '../api/client';

export default function LoginForm({ onLoginSuccess }) {
  const [mode, setMode] = useState('login');
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);

    try {
      if (mode === 'login') {
        const data = await restRequest('/api/auth/login', {
          method: 'POST',
          body: JSON.stringify({ username, password })
        });
        saveSession(data);
        onLoginSuccess(data);
      } else {
        await restRequest('/api/auth/register', {
          method: 'POST',
          body: JSON.stringify({ username, email, password })
        });
        setMessage('Compte créé avec succès. Vous pouvez vous connecter.');
        setMode('login');
        setPassword('');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-wrapper">
      <div className="card auth-card">
        <h1>Sécurité SOA</h1>
        <p className="muted">
          {mode === 'login'
            ? 'Connectez-vous pour accéder à la gestion des profils et utilisateurs.'
            : 'Créez un compte utilisateur.'}
        </p>

        <div className="tabs small-tabs">
          <button
            type="button"
            className={mode === 'login' ? 'tab active' : 'tab'}
            onClick={() => { setMode('login'); setError(''); setMessage(''); }}
          >
            Connexion
          </button>
          <button
            type="button"
            className={mode === 'register' ? 'tab active' : 'tab'}
            onClick={() => { setMode('register'); setError(''); setMessage(''); }}
          >
            Inscription
          </button>
        </div>

        {error && <div className="notice">{error}</div>}
        {message && <div className="notice">{message}</div>}

        <form onSubmit={handleSubmit} className="stack">
          <label className="field">
            <span>Nom d&apos;utilisateur</span>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="ex: admin"
              required
            />
          </label>

          {mode === 'register' && (
            <label className="field">
              <span>Email</span>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="ex: user@fstt.ac.ma"
                required
              />
            </label>
          )}

          <label className="field">
            <span>Mot de passe</span>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••"
              required
            />
          </label>

          <button type="submit" className="btn primary" disabled={loading}>
            {loading
              ? 'Chargement...'
              : mode === 'login'
              ? 'Se connecter'
              : 'Créer le compte'}
          </button>
        </form>

      </div>
    </div>
  );
}
