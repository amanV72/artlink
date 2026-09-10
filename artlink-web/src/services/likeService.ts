import { delay } from './api';

const liked = new Set<string>(['p2', 'p5']);
const saved = new Set<string>(['p2']);

export const likeService = {
  isLiked: (postId: string) => liked.has(postId),
  isSaved: (postId: string) => saved.has(postId),

  like: async (postId: string): Promise<boolean> => {
    await delay(120);
    liked.add(postId);
    return true;
  },

  unlike: async (postId: string): Promise<boolean> => {
    await delay(120);
    liked.delete(postId);
    return false;
  },

  save: async (postId: string): Promise<boolean> => {
    await delay(120);
    saved.add(postId);
    return true;
  },

  unsave: async (postId: string): Promise<boolean> => {
    await delay(120);
    saved.delete(postId);
    return false;
  },
};
