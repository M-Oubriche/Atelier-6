import { useEffect, useState } from 'react';
import { restRequest } from '../api/client';

export default function PermissionsTab() {
  const [permissions, setPermissions] = useState([]);
  const [code, setCode] = useState('');
  const [description, setDescription] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  async function loadPermissions() {
    setError('');
    setLoading(true);
    try {
      const data = await restRequest('/api/permissions');
      setPermissions(data || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPermissions();
  }, []);

  async function handleCreatePermission(e) {
    e.preventDefault();
    setError('');
    try {
      await restRequest('/api/permissions', {
        method: 'POST',
        body: JSON.stringify({ code, description })
      });
      setCode('');
      setDescription('');
      await loadPermissions();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleDeletePermission(id) {
    setError('');
    try {
      await restRequest(`/api/permissions/${id}`, { method: 'DELETE' });
      await loadPermissions();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="stack-lg">
      {error && <div className="notice">{error}</div>}

      <section className="card">
        <h2>Nouveau droit / permission</h2>
        <form onSubmit={handleCreatePermission} className="grid-form">
          <input
            type="text"
            placeholder="Code du droit"
            value={code}
            onChange={(e) => setCode(e.target.value)}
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
          <h2>Liste des droits</h2>
          <button type="button" className="btn" onClick={loadPermissions}>Actualiser</button>
        </div>

        {loading ? (
          <p className="muted">Chargement...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Code</th>
                  <th>Description</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {permissions.map((perm) => (
                  <tr key={perm.id}>
                    <td>{perm.id}</td>
                    <td><strong>{perm.code}</strong></td>
                    <td className="muted">{perm.description || '—'}</td>
                    <td>
                      <button
                        type="button"
                        className="btn small"
                        onClick={() => handleDeletePermission(perm.id)}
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
