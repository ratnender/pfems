import axios from 'axios';

const api = axios.create({ baseURL: '/api/v1' });

// ── Request: attach JWT ──────────────────────────────────────
api.interceptors.request.use((cfg) => {
  const token = localStorage.getItem('pfems_token');
  if (token && cfg.headers) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

// ── Response: 401 → auto logout ──────────────────────────────
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('pfems_token');
      localStorage.removeItem('pfems_user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  },
);

export default api;

