// Types matching the ArtLink backend User Service (8081) contracts

export interface User {
  id: string;
  username: string;
  fullName: string;
  bio: string;
  profilePicture: string | null;
  artCategory: string;
  skills: string[];
  portfolioUrl: string | null;
  isVerified: boolean;
  isFollowing: boolean;
  followersCount: number;
  followingCount: number;
  postsCount: number;
  starsCount: number;
  level: number;
  title: string;
  // Professional intent fields (ArtLink differentiator)
  availableFor: Intent[];
  lookingFor: Intent[];
}

export type Intent =
  | 'Showcase Work'
  | 'Find Collaborators'
  | 'Find Freelance Work'
  | 'Network with Artists'
  | 'Learn from Others'
  | 'Hire Artists';

export const ALL_INTENTS: Intent[] = [
  'Showcase Work',
  'Find Collaborators',
  'Find Freelance Work',
  'Network with Artists',
  'Learn from Others',
  'Hire Artists',
];
