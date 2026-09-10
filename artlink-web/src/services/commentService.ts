import { delay } from './api';
import { mockComments } from '../data/mockComments';
import type { Comment } from '../types';

let comments: Comment[] = mockComments.map((c) => ({ ...c }));

export const commentService = {
  getComments: async (postId: string): Promise<Comment[]> => {
    await delay();
    return comments
      .filter((c) => c.postId === postId)
      .sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime());
  },

  addComment: async (input: {
    postId: string;
    userId: string;
    username: string;
    userAvatar: string | null;
    userLevel: number;
    content: string;
  }): Promise<Comment> => {
    await delay(200);
    const comment: Comment = {
      id: `c${Date.now()}`,
      parentId: null,
      replyCount: 0,
      createdAt: new Date().toISOString(),
      ...input,
    };
    comments = [...comments, comment];
    return { ...comment };
  },
};
