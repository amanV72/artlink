// Types matching the ArtLink backend Comment Service (8088) contracts

export interface Comment {
  id: string;
  postId: string;
  userId: string;
  username: string;
  userAvatar: string | null;
  userLevel: number;
  content: string;
  parentId: string | null;
  replyCount: number;
  createdAt: string;
}
