import axios from 'axios';

export const api = axios.create({ baseURL: '/api' });

api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

api.interceptors.response.use(
    (r) => r,
    (error) => {
        const msg = error.response?.data?.error || error.message || 'Ошибка сети';
        if (error.response?.status === 401 || error.response?.status === 403) {
            // токен невалиден — разлогиниваем
            localStorage.removeItem('token');
            localStorage.removeItem('user');
        }
        return Promise.reject(new Error(msg));
    }
);