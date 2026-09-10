// Types matching the ArtLink backend Post Service (8082) contracts

export interface Post {
  id: string;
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
  // ArtLink differentiators: professional context on every post
  artCategory: string;
  skillsUsed: string[];
  toolsUsed: string[];
  openToCollab: boolean;
  likeCount: number;
  commentCount: number;
  isLiked: boolean;
  isSaved: boolean;
  createdAt: string; // ISO string
}
