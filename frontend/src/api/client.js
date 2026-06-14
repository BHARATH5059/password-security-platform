import axios from 'axios';

const BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: `${BASE_URL}/api`,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor
api.interceptors.request.use(
  (config) => config,
  (error) => Promise.reject(error)
);

// Response interceptor
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const message = error.response?.data?.message || error.message || 'An error occurred';
    return Promise.reject(new Error(message));
  }
);

export const passwordApi = {
  analyze: (password, userId = null) =>
    api.post('/analyze', { password, userId }),

  generate: (options) =>
    api.post('/generate', options),

  checkBreach: (password) =>
    api.post('/check-breach', { password }),

  hash: (text, algorithms = null) =>
    api.post('/hash', { text, algorithms }),

  getDashboard: () =>
    api.get('/dashboard'),

  health: () =>
    api.get('/health'),
};

export default api;
