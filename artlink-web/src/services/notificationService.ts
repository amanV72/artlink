import { delay } from './api';
import { mockNotifications } from '../data/mockNotifications';
import type { Notification } from '../types';

let notifications: Notification[] = mockNotifications.map((n) => ({ ...n }));

export const notificationService = {
  getNotifications: async (): Promise<Notification[]> => {
    await delay();
    return [...notifications].sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
  },

  markRead: async (id: string): Promise<void> => {
    await delay(80);
    notifications = notifications.map((n) => (n.id === id ? { ...n, isRead: true } : n));
  },
};
