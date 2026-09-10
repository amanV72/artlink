import { delay } from './api';
import { mockPosts } from '../data/mockPosts';
import type { Post } from '../types';

let posts: Post[] = mockPosts.map((p) => ({ ...p, tags: [...p.tags], skillsUsed: [...p.skillsUsed], toolsUsed: [...p.toolsUsed] }));

export type CreatePostInput = {
  userId: string;
  username: string;
  userFullName: string;
  userAvatar: string | null;
  userLevel: number;
  userTitle: string;
  userIsVerified: boolean;
  imageUrl: string | null;
  caption: string;
  tags: string[];
  artCategory: string;
  skillsUsed: string[];
  toolsUsed: string[];
  openToCollab: boolean;
};

export const postService = {
  getFeed: async (): Promise<Post[]> => {
    await delay();
    return [...posts].sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
  },

  getPost: async (id: string): Promise<Post | null> => {
    await delay();
    const post = posts.find((p) => p.id === id);
    return post ? { ...post } : null;
  },

  getPostsByUser: async (userId: string): Promise<Post[]> => {
    await delay();
    return posts
      .filter((p) => p.userId === userId)
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
  },

  getPostsByCategory: async (category: string): Promise<Post[]> => {
    await delay();
    return posts.filter((p) => p.artCategory === category);
  },

  getTrendingArtwork: async (): Promise<Post[]> => {
    await delay();
    return [...posts].sort((a, b) => b.likeCount - a.likeCount);
  },

  createPost: async (input: CreatePostInput): Promise<Post> => {
    await delay(350);
    const post: Post = {
      ...input,
      id: `p${Date.now()}`,
      likeCount: 0,
      commentCount: 0,
      isLiked: false,
      isSaved: false,
      createdAt: new Date().toISOString(),
    };
    posts = [post, ...posts];
    return { ...post };
  },
};
