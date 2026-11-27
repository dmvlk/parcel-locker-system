import { api } from './client';

export const getUsers = (search) => api.get('/users', { params: search ? { search } : {} }).then(r => r.data);
export const createUser = (body) => api.post('/users', body).then(r => r.data);
export const updateUser = (id, body) => api.put(`/users/${id}`, body).then(r => r.data);
export const deleteUser = (id) => api.delete(`/users/${id}`);