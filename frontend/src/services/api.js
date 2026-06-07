import axios from 'axios';

export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

export const api = axios.create({
  baseURL: API_URL
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('nexus_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const endpoints = {
  login: (payload) => api.post('/auth/login', payload),
  signup: (payload) => api.post('/auth/signup', payload),
  forgot: (payload) => api.post('/auth/forgot-password', payload),
  profile: () => api.get('/profile/me'),
  updateProfile: (payload) => api.put('/profile/me', payload),
  dashboard: () => api.get('/profile/dashboard'),
  games: (params) => api.get('/games', { params }),
  featured: () => api.get('/games/featured'),
  popular: () => api.get('/games/popular'),
  game: (id) => api.get(`/games/${id}`),
  play: (id, points) => api.post(`/games/${id}/play`, { points }),
  leaderboard: (period) => api.get(`/leaderboards/${period}`),
  adminUsers: () => api.get('/admin/users'),
  adminGames: () => api.get('/admin/games'),
  analytics: () => api.get('/admin/analytics'),
  ban: (id) => api.post(`/admin/users/${id}/ban`),
  unban: (id) => api.post(`/admin/users/${id}/unban`)
};
