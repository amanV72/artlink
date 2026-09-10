import { delay } from './api';
import { currentUser } from '../data/mockUsers';
import type { User } from '../types';

const TOKEN_KEY = 'artlink-token';
const USER_ID_KEY = 'artlink-user-id';

export const authService = {
  login: async (): Promise<User> => {
    await delay(200);
    localStorage.setItem(TOKEN_KEY, 'mock-jwt-token');
    localStorage.setItem(USER_ID_KEY, currentUser.id);
    localStorage.setItem('artlink-auth', 'true');
    return currentUser;
  },

  logout: async (): Promise<void> => {
    await delay(100);
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_ID_KEY);
    localStorage.removeItem('artlink-auth');
  },

  getToken: (): string | null => localStorage.getItem(TOKEN_KEY),

  getCurrentUser: async (): Promise<User | null> => {
    await delay(120);
    return localStorage.getItem('artlink-auth') === 'true' ? currentUser : null;
  },
};
