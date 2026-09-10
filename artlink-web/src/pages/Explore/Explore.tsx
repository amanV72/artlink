import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { Tabs } from '../../components/common/Tabs/Tabs';
import { ArtistCard } from '../../components/explore/ArtistCard';
import { CategoryCard } from '../../components/explore/CategoryCard';
import { PostGrid } from '../../components/post/PostGrid';
import { Badge } from '../../components/common/Badge/Badge';
import { Skeleton } from '../../components/common/Skeleton/Skeleton';
import { ErrorState } from '../../components/common/ErrorState/ErrorState';
import { Input } from '../../components/common/Input/Input';
import { Search } from 'lucide-react';
import { userService } from '../../services/userService';
import { postService } from '../../services/postService';
import { ART_CATEGORIES, SKILLS } from '../../data/constants';
import type { Post, User } from '../../types';
import './Explore.css';

export const Explore: React.FC = () => {
  const navigate = useNavigate();
  const [tab, setTab] = useState('artists');
  const [artists, setArtists] = useState<User[]>([]);
  const [posts, setPosts] = useState<Post[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [query, setQuery] = useState('');

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const [users, artwork] = await Promise.all([
        userService.getTrendingArtists(),
        postService.getTrendingArtwork(),
      ]);
      setArtists(users);
      setPosts(artwork);
    } catch {
      setError('Could not load explore.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
  }, []);

  const onSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const q = query.trim();
    if (q) navigate(`/search?q=${encodeURIComponent(q)}`);
  };

  return (
    <PageLayout wide>
      <h1 className="page-title">Explore</h1>
      <p className="explore__lede">Discover artists by skill, intent, and category — not popularity alone.</p>
      <form onSubmit={onSearch} className="explore__search">
        <Input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search skills, names, categories…"
          leftIcon={<Search size={18} />}
          aria-label="Search ArtLink"
        />
      </form>
      <Tabs
        tabs={[
          { id: 'artists', label: 'Artists' },
          { id: 'artwork', label: 'Artwork' },
          { id: 'skills', label: 'Skills' },
          { id: 'categories', label: 'Categories' },
        ]}
        activeId={tab}
        onChange={setTab}
      />
      {loading && <Skeleton height={240} />}
      {error && <ErrorState message={error} onRetry={load} />}
      {!loading && !error && tab === 'artists' && (
        <div className="explore__artists">
          {artists.map((u) => (
            <ArtistCard key={u.id} user={u} />
          ))}
        </div>
      )}
      {!loading && !error && tab === 'artwork' && <PostGrid posts={posts} />}
      {!loading && !error && tab === 'skills' && (
        <div className="explore__chips">
          {SKILLS.slice(0, 28).map((skill) => (
            <Badge key={skill} variant="secondary" onClick={() => navigate(`/search?q=${encodeURIComponent(skill)}`)}>
              {skill}
            </Badge>
          ))}
        </div>
      )}
      {!loading && !error && tab === 'categories' && (
        <div className="explore__categories">
          {ART_CATEGORIES.map((name) => (
            <CategoryCard key={name} name={name} onSelect={(n) => navigate(`/search?q=${encodeURIComponent(n)}`)} />
          ))}
        </div>
      )}
    </PageLayout>
  );
};

export default Explore;
