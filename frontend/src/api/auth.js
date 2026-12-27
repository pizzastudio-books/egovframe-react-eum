import { client } from '@/api/client';

// 인증 API
export async function login({ username, password }) {
  const body = await client.post('/auth/login', { username, password });
  return body.data; // { accessToken, userId, name, role }
}

export async function fetchMe() {
  const body = await client.get('/auth/me');
  return body.data; // { userId, username, role, name }
}
