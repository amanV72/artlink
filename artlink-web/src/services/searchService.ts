import { delay } from './api';
import { mockUsers } from '../data/mockUsers';
import { mockPosts } from '../data/mockPosts';
import { ART_CATEGORIES, SKILLS } from '../data/constants';
import type { Post, SearchResult, User } from '../types';

const matchesQuery = (haystack: string, query: string) =>
  haystack.toLowerCase().includes(query.toLowerCase());

export const searchService = {
  suggest: async (query: string): Promise<string[]> => {
    await delay(120);
    const q = query.trim().toLowerCase();
    if (!q) return [];
    const fromSkills = SKILLS.filter((s) => s.toLowerCase().includes(q));
    const fromCategories = ART_CATEGORIES.filter((c) => c.toLowerCase().includes(q));
    const fromUsers = mockUsers
      .filter((u) => u.username.toLowerCase().includes(q) || u.fullName.toLowerCase().includes(q))
      .map((u) => u.username);
    return [...new Set([...fromSkills, ...fromCategories, ...fromUsers])].slice(0, 8);
  },

  search: async (query: string): Promise<{ artists: User[]; artwork: Post[]; results: SearchResult[] }> => {
    await delay();
    const q = query.trim().toLowerCase();
    if (!q) {
      return { artists: [], artwork: [], results: [] };
    }

    const artists = mockUsers.filter(
      (u) =>
        matchesQuery(u.fullName, q) ||
        matchesQuery(u.username, q) ||
        matchesQuery(u.artCategory, q) ||
        u.skills.some((s) => matchesQuery(s, q)) ||
        u.availableFor.some((i) => matchesQuery(i, q))
    );

    const artwork = mockPosts.filter(
      (p) =>
        matchesQuery(p.caption, q) ||
        matchesQuery(p.artCategory, q) ||
        p.tags.some((t) => matchesQuery(t, q)) ||
        p.skillsUsed.some((s) => matchesQuery(s, q)) ||
        p.toolsUsed.some((s) => matchesQuery(s, q))
    );

    const results: SearchResult[] = [
      ...artists.map((u) => ({
        type: 'artist' as const,
        id: u.username,
        title: u.fullName,
        subtitle: `${u.artCategory} · ${u.skills.slice(0, 2).join(', ')}`,
        imageUrl: u.profilePicture,
        tags: u.skills,
      })),
      ...artwork.map((p) => ({
        type: 'artwork' as const,
        id: p.id,
        title: p.caption,
        subtitle: `${p.artCategory} · ${p.skillsUsed.slice(0, 2).join(', ')}`,
        imageUrl: p.imageUrl,
        tags: p.skillsUsed,
      })),
    ];

    return { artists, artwork, results };
  },
};
