import { useEffect, useState } from 'react';
import { graphqlRequest, restRequest } from '../api/client';

const USERS_QUERY = `
  query {
    users {
      id
      username
      email
      enabled
      profiles {
        id
        name
      }
    }
  }
`;

const CREATE_USER_MUTATION = `
  mutation($input: UserInput!) {
    createUser(input: $input) {
      id
      username
      email
      enabled
    }
  }
`;

const UPDATE_USER_MUTATION = `
  mutation($id: ID!, $input: UserInput!) {
    updateUser(id: $id, input: $input) {
      id
      enabled
    }
  }
`;

const ASSIGN_PROFILE_MUTATION = `
  mutation($userId: ID!, $profileId: ID!) {
    assignProfileToUser(userId: $userId, profileId: $profileId) {
      id
    }
  }
`;

const REMOVE_PROFILE_MUTATION = `
  mutation($userId: ID!, $profileId: ID!) {
    removeProfileFromUser(userId: $userId, profileId: $profileId) {
      id
    }
  }
`;

const DELETE_USER_MUTATION = `
  mutation($id: ID!) {
    deleteUser(id: $id)
  }
`;

export default function UsersTab() {
  const [users, setUsers] = useState([]);
  const [profiles, setProfiles] = useState([]);
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [selectedProfileId, setSelectedProfileId] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  async function loadData() {
    setError('');
    setLoading(true);
    try {
      const [gqlData, profileList] = await Promise.all([
        graphqlRequest(USERS_QUERY),
        restRequest('/api/profiles')
      ]);
      setUsers(gqlData.users || []);
      setProfiles(profileList || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  async function handleCreateUser(e) {
    e.preventDefault();
    setError('');
    try {
      const input = {
        username,
        email,
        password,
        enabled: true,
        profileIds: selectedProfileId ? [selectedProfileId] : []
      };
      await graphqlRequest(CREATE_USER_MUTATION, { input });
      setUsername('');
      setEmail('');
      setPassword('');
      setSelectedProfileId('');
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleToggleEnabled(user) {
    setError('');
    try {
      await graphqlRequest(UPDATE_USER_MUTATION, {
        id: user.id,
        input: { enabled: !user.enabled }
      });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleAssignProfile(userId, profileId) {
    if (!profileId) return;
    setError('');
    try {
      await graphqlRequest(ASSIGN_PROFILE_MUTATION, { userId, profileId });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleRemoveProfile(userId, profileId) {
    setError('');
    try {
      await graphqlRequest(REMOVE_PROFILE_MUTATION, { userId, profileId });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleDeleteUser(id) {
    setError('');
    try {
      await graphqlRequest(DELETE_USER_MUTATION, { id });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="stack-lg">
      {error && <div className="notice">{error}</div>}

      <section className="card">
        <h2>Nouvel utilisateur</h2>
        <form onSubmit={handleCreateUser} className="grid-form">
          <input
            type="text"
            placeholder="Nom d'utilisateur"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            type="password"
            placeholder="Mot de passe"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <select
            value={selectedProfileId}
            onChange={(e) => setSelectedProfileId(e.target.value)}
          >
            <option value="">Profil par défaut</option>
            {profiles.map((p) => (
              <option key={p.id} value={p.id}>{p.name}</option>
            ))}
          </select>
          <button type="submit" className="btn primary">Créer</button>
        </form>
      </section>

      <section className="card">
        <div className="section-header">
          <h2>Liste des utilisateurs</h2>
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
                  <th>Utilisateur</th>
                  <th>Email</th>
                  <th>Statut</th>
                  <th>Profils</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.map((user) => (
                  <tr key={user.id}>
                    <td>{user.id}</td>
                    <td><strong>{user.username}</strong></td>
                    <td>{user.email}</td>
                    <td>
                      <span className={user.enabled ? 'badge dark' : 'badge'}>
                        {user.enabled ? 'Actif' : 'Inactif'}
                      </span>
                    </td>
                    <td>
                      <div className="tag-list">
                        {(user.profiles || []).map((p) => (
                          <span key={p.id} className="tag">
                            {p.name}
                            <button
                              type="button"
                              className="tag-remove"
                              title="Retirer le profil"
                              onClick={() => handleRemoveProfile(user.id, p.id)}
                            >
                              ×
                            </button>
                          </span>
                        ))}
                        <select
                          className="inline-select"
                          defaultValue=""
                          onChange={(e) => {
                            handleAssignProfile(user.id, e.target.value);
                            e.target.value = '';
                          }}
                        >
                          <option value="" disabled>+ Profil</option>
                          {profiles.map((p) => (
                            <option key={p.id} value={p.id}>{p.name}</option>
                          ))}
                        </select>
                      </div>
                    </td>
                    <td>
                      <div className="row-actions">
                        <button
                          type="button"
                          className="btn small"
                          onClick={() => handleToggleEnabled(user)}
                        >
                          {user.enabled ? 'Désactiver' : 'Activer'}
                        </button>
                        <button
                          type="button"
                          className="btn small"
                          onClick={() => handleDeleteUser(user.id)}
                        >
                          Supprimer
                        </button>
                      </div>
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
