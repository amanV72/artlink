import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Compass } from 'lucide-react';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { PostCard } from '../../components/post/PostCard';
import { PostCardSkeleton } from '../../components/common/Skeleton/Skeleton';
import { EmptyState } from '../../components/common/EmptyState/EmptyState';
import { ErrorState } from '../../components/common/ErrorState/ErrorState';
import { ArtistCard } from '../../components/explore/ArtistCard';
import { postService } from '../../services/postService';
import { userService } from '../../services/userService';
import type { Post, User } from '../../types';
import './Feed.css';

export const Feed: React.FC = () => {
  const navigate = useNavigate();
  const [posts, setPosts] = useState<Post[]>([]);
  const [artists, setArtists] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const [feed, trending] = await Promise.all([
        postService.getFeed(),
        userService.getTrendingArtists(),
      ]);
      setPosts(feed);
      setArtists(trending.filter((u) => !u.isFollowing).slice(0, 3));
    } catch {
      setError('Could not load your feed.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
  }, []);

  const sidebar = (
    <div className="feed-suggest">
      <h3>Artists to follow</h3>
      <p>Discover people by skill and intent.</p>
      {artists.map((u) => (
        <ArtistCard key={u.id} user={u} />
      ))}
    </div>
  );

  return (
    <PageLayout rightSidebar={sidebar}>
      <h1 className="page-title">Home</h1>
      {loading && (
        <div className="feed-list">
          <PostCardSkeleton />
          <PostCardSkeleton />
        </div>
      )}
      {error && <ErrorState message={error} onRetry={load} />}
      {!loading && !error && posts.length === 0 && (
        <EmptyState
          icon={<Compass size={36} />}
          title="Your feed is empty"
          message="Follow artists to see their work here. Start exploring."
          actionLabel="Explore artists"
          onAction={() => navigate('/explore')}
        />
      )}
      {!loading && !error && (
        <div className="feed-list">
          {posts.map((post) => (
            <PostCard key={post.id} post={post} />
          ))}
        </div>
      )}
    </PageLayout>
  );
};

export default Feed;
