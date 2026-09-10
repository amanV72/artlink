// Shared/common types

export interface SearchResult {
  type: 'artist' | 'artwork';
  id: string;
  title: string;
  subtitle: string;
  imageUrl: string | null;
  tags?: string[];
}

export interface PaginatedResponse<T> {
  items: T[];
  total: number;
  page: number;
  pageSize: number;
  hasNext: boolean;
}

// Re-export all types from a single entry point
export type { User, Intent } from './user';
export { ALL_INTENTS } from './user';
export type { Post } from './post';
export type { Comment } from './comment';
export type { Conversation, Message } from './message';
export type { Notification, NotificationType } from './notification';
