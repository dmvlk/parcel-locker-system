import { api } from './client';

export const getCells = () => api.get('/cells').then(r => r.data);
export const getCell = (id) => api.get(`/cells/${id}`).then(r => r.data);
export const getAddresses = () => api.get('/cells/addresses').then(r => r.data);
export const createCell = (body) => api.post('/cells', body).then(r => r.data);
export const updateCell = (id, body) => api.put(`/cells/${id}`, body).then(r => r.data);
export const deleteCell = (id) => api.delete(`/cells/${id}`);