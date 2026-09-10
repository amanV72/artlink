import { delay } from './api';
import { mockUsers } from '../data/mockUsers';
import type { User } from '../types';

let users: User[] = mockUsers.map((u) => ({ ...u, skills: [...u.skills], availableFor: [...u.availableFor], lookingFor: [...u.lookingFor] }));

export const userService = {
  getUsers: async (): Promise<User[]> => {
    await delay();
    return users.map((u) => ({ ...u }));
  },

  getUser: async (username: string): Promise<User | null> => {
    await delay();
    const user = users.find((u) => u.username === username);
    return user ? { ...user, skills: [...user.skills], availableFor: [...user.availableFor], lookingFor: [...user.lookingFor] } : null;
  },

  getTrendingArtists: async (): Promise<User[]> => {
    await delay();
    return [...users]
      .sort((a, b) => b.followersCount - a.followersCount)
      .slice(0, 6)
      .map((u) => ({ ...u }));
  },

  follow: async (username: string): Promise<User> => {
    await delay(150);
    users = users.map((u) =>
      u.username === username
        ? { ...u, isFollowing: true, followersCount: u.isFollowing ? u.followersCount : u.followersCount + 1 }
        : u
    );
    const user = users.find((u) => u.username === username);
    if (!user) throw new Error('User not found');
    return { ...user };
  },

  unfollow: async (username: string): Promise<User> => {
    await delay(150);
    users = users.map((u) =>
      u.username === username
        ? { ...u, isFollowing: false, followersCount: u.isFollowing ? Math.max(0, u.followersCount - 1) : u.followersCount }
        : u
    );
    const user = users.find((u) => u.username === username);
    if (!user) throw new Error('User not found');
    return { ...user };
  },

  updateProfile: async (username: string, patch: Partial<User>): Promise<User> => {
    await delay(200);
    users = users.map((u) => (u.username === username ? { ...u, ...patch } : u));
    const user = users.find((u) => u.username === username);
    if (!user) throw new Error('User not found');
    return { ...user };
  },
};
