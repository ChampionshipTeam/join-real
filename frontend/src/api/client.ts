import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Добавляем JWT токен к каждому запросу
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

// Флаг, чтобы не плодить запросы на обновление, если упало сразу несколько запросов
let isRefreshing = false;
let failedQueue: any[] = [];

const processQueue = (error: any, token: string | null = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

api.interceptors.response.use((response) => response, async (error) => {
  const originalRequest = error.config;

  // Если получили 401 и это не повторный запрос и не запрос на логин/рефреш
  if (error.response?.status === 401 && !originalRequest._retry && !originalRequest.url.includes('/auth/login') && !originalRequest.url.includes('/auth/refresh')) {
    
    if (isRefreshing) {
      // Если обновление уже идет, ставим запрос в очередь
      return new Promise((resolve, reject) => {
        failedQueue.push({ resolve, reject });
      }).then(token => {
        originalRequest.headers.Authorization = `Bearer ${token}`;
        return api(originalRequest);
      }).catch(err => {
        return Promise.reject(err);
      });
    }

    originalRequest._retry = true;
    isRefreshing = true;

    const refreshToken = localStorage.getItem('refreshToken');
    
    if (!refreshToken) {
      handleAuthError();
      return Promise.reject(error);
    }

    try {
      // Пытаемся получить новые токены
      const response = await axios.post('/api/auth/refresh', { refresh_token: refreshToken });
      const { access_token, refresh_token } = response.data;

      localStorage.setItem('token', access_token);
      localStorage.setItem('refreshToken', refresh_token);

      api.defaults.headers.common['Authorization'] = `Bearer ${access_token}`;
      processQueue(null, access_token);
      
      return api(originalRequest);
    } catch (refreshError) {
      processQueue(refreshError, null);
      handleAuthError();
      return Promise.reject(refreshError);
    } finally {
      isRefreshing = false;
    }
  }

  return Promise.reject(error);
});

const handleAuthError = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('refreshToken');
  if (!window.location.pathname.startsWith('/login')) {
    window.location.href = '/login';
  }
};

export default api;
