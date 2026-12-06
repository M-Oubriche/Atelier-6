const BASE_URL = 'http://localhost:8080';

export function getStoredSession() {
  const raw = localStorage.getItem('atelier6_session');
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function saveSession(session) {
  localStorage.setItem('atelier6_session', JSON.stringify(session));
}

export function clearSession() {
  localStorage.removeItem('atelier6_session');
}

export async function restRequest(path, options = {}) {
  const session = getStoredSession();
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  if (session?.token) {
    headers.Authorization = `Bearer ${session.token}`;
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { error: text };
    }
  }

  if (!response.ok) {
    if (response.status === 401 && !path.startsWith('/api/auth/')) {
      clearSession();
      window.dispatchEvent(new Event('atelier6:unauthorized'));
    }
    throw new Error(data?.error || data?.message || `Erreur HTTP ${response.status}`);
  }

  return data;
}

export async function graphqlRequest(query, variables = {}) {
  const session = getStoredSession();
  const headers = {
    'Content-Type': 'application/json'
  };

  if (session?.token) {
    headers.Authorization = `Bearer ${session.token}`;
  }

  const response = await fetch(`${BASE_URL}/graphql`, {
    method: 'POST',
    headers,
    body: JSON.stringify({ query, variables })
  });

  if (response.status === 401) {
    clearSession();
    window.dispatchEvent(new Event('atelier6:unauthorized'));
    throw new Error('Session expirée ou non authentifiée');
  }

  const result = await response.json();
  if (result.errors && result.errors.length > 0) {
    throw new Error(result.errors[0].message || 'Erreur GraphQL');
  }
  return result.data;
}
