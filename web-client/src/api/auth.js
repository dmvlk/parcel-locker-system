import { api } from './client';

export async function login(phone, password) {
    const { data } = await api.post('/auth/login', { phone, password });
    return data; // { token, user }
}