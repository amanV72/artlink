// Notification types (future notification service)

export type NotificationType = 'like' | 'comment' | 'follow' | 'mention' | 'collab_request' | 'system';

export interface Notification {
  id: string;
  type: NotificationType;
  actorId: string;
  actorUsername: string;
  actorAvatar: string | null;
  message: string;
  targetId?: string; // post ID, profile ID, etc.
  isRead: boolean;
  createdAt: string;
}
