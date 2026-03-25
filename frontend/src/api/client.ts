import axios from 'axios';

const api = axios.create({
  baseURL: '/api', // Using our Nginx proxy
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add JWT token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

// Handle expired token or errors
api.interceptors.response.use((response) => response, async (error) => {
  if (error.response?.status === 401) {
    // Logic for Refresh Token or redirect to login
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
    if (!window.location.pathname.startsWith('/login')) {
       window.location.href = '/login';
    }
  }
  return Promise.reject(error);
});

export default api;
