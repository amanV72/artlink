import { env } from '../config/env';

export const delay = (ms = 280): Promise<void> =>
  new Promise((resolve) => setTimeout(resolve, ms));

const getHeaders = (): HeadersInit => {
  const token = localStorage.getItem('artlink-token');
  const userId = localStorage.getItem('artlink-user-id') || 'u1';
  return {
    'Content-Type': 'application/json',
    'X-User-ID': userId,
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
};

const request = async <T>(path: string, init?: RequestInit): Promise<T> => {
  const res = await fetch(`${env.apiBaseUrl}${path}`, {
    ...init,
    headers: {
      ...getHeaders(),
      ...(init?.headers ?? {}),
    },
  });
  if (!res.ok) {
    throw new Error(`API error ${res.status}`);
  }
  if (res.status === 204) {
    return undefined as T;
  }
  return res.json() as Promise<T>;
};

export const apiClient = {
  get: <T>(path: string) => request<T>(path, { method: 'GET' }),
  post: <T>(path: string, body?: unknown) =>
    request<T>(path, { method: 'POST', body: body ? JSON.stringify(body) : undefined }),
  put: <T>(path: string, body?: unknown) =>
    request<T>(path, { method: 'PUT', body: body ? JSON.stringify(body) : undefined }),
  delete: <T>(path: string) => request<T>(path, { method: 'DELETE' }),
};
