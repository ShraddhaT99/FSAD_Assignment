const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: 'Request failed' }));
    throw new Error(error.message || 'Request failed');
  }
  if (response.status === 204) return null;
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

export const api = {
  login: (payload) => request('/auth/login', { method: 'POST', body: JSON.stringify(payload) }),
  signup: (payload) => request('/auth/signup', { method: 'POST', body: JSON.stringify(payload) }),
  stats: () => request('/requests/stats'),
  equipment: (query = '') => request(`/equipment${query ? `?q=${encodeURIComponent(query)}` : ''}`),
  createEquipment: (payload) => request('/equipment', { method: 'POST', body: JSON.stringify(payload) }),
  updateEquipment: (id, payload) => request(`/equipment/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deleteEquipment: (id) => request(`/equipment/${id}`, { method: 'DELETE' }),
  requests: (params = {}) => {
    const query = new URLSearchParams(params);
    return request(`/requests${query.toString() ? `?${query}` : ''}`);
  },
  createRequest: (payload) => request('/requests', { method: 'POST', body: JSON.stringify(payload) }),
  transition: (id, action, note = '') =>
    request(`/requests/${id}/${action}`, { method: 'PATCH', body: JSON.stringify({ note }) }),
};
