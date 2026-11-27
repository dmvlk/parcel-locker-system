import { api } from './client';

export const getParcels = () => api.get('/parcels').then(r => r.data);
export const putParcel = (body) => api.post('/parcels/put', body).then(r => r.data);
export const takeParcel = (code) =>
  api.post('/parcels/take', null, { params: { code } }).then(r => r.data);