import { useEffect, useState } from 'react';
import { restRequest } from '../api/client';

export default function ProfilesTab() {
  const [profiles, setProfiles] = useState([]);
  const [permissions, setPermissions] = useState([]);
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  async function loadData() {
    setError('');
    setLoading(true);
    try {
      const [profileList, permList] = await Promise.all([
        restRequest('/api/profiles'),
        restRequest('/api/permissions')
      ]);
      setProfiles(profileList || []);
      setPermissions(permList || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  async function handleCreateProfile(e) {
    e.preventDefault();
    setError('');
    try {
      await restRequest('/api/profiles', {
        method: 'POST',
        body: JSON.stringify({ name, description })
      });
      setName('');
      setDescription('');
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleAssignPermission(profileId, permissionId) {
    if (!permissionId) return;
    setError('');
    try {
      await restRequest(`/api/profiles/${profileId}/permissions/${permissionId}`, {
        method: 'POST'
      });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleRemovePermission(profileId, permissionId) {
    setError('');
    try {
      await restRequest(`/api/profiles/${profileId}/permissions/${permissionId}`, {
        method: 'DELETE'
      });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleDeleteProfile(id) {
    setError('');
    try {
      await restRequest(`/api/profiles/${id}`, { method: 'DELETE' });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="stack-lg">
      {error && <div className="notice">{error}</div>}

      <section className="card">
        <h2>Nouveau profil</h2>
        <form onSubmit={handleCreateProfile} className="grid-form">
          <input
            type="text"
            placeholder="Nom du profil"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="Description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
          <button type="submit" className="btn primary">Créer</button>
        </form>
      </section>

      <section className="card">
        <div className="section-header">
          <h2>Liste des profils</h2>
          <button type="button" className="btn" onClick={loadData}>Actualiser</button>
        </div>

        {loading ? (
          <p className="muted">Chargement...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Profil</th>
                  <th>Description</th>
                  <th>Droits associés</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {profiles.map((profile) => (
                  <tr key={profile.id}>
                    <td>{profile.id}</td>
                    <td><strong>{profile.name}</strong></td>
                    <td className="muted">{profile.description || '—'}</td>
                    <td>
                      <div className="tag-list">
                        {(profile.permissions || []).map((perm) => (
                          <span key={perm.id} className="tag">
                            {perm.code}
                            <button
                              type="button"
                              className="tag-remove"
                              title="Retirer le droit"
                              onClick={() => handleRemovePermission(profile.id, perm.id)}
                            >
                              ×
                            </button>
                          </span>
                        ))}
                        <select
                          className="inline-select"
                          defaultValue=""
                          onChange={(e) => {
                            handleAssignPermission(profile.id, e.target.value);
                            e.target.value = '';
                          }}
                        >
                          <option value="" disabled>+ Droit</option>
                          {permissions.map((perm) => (
                            <option key={perm.id} value={perm.id}>{perm.code}</option>
                          ))}
                        </select>
                      </div>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn small"
                        onClick={() => handleDeleteProfile(profile.id)}
                      >
                        Supprimer
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
