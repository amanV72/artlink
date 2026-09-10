import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { ProfileHeader } from '../../components/profile/ProfileHeader';
import { PostGrid } from '../../components/post/PostGrid';
import { EmptyState } from '../../components/common/EmptyState/EmptyState';
import { ErrorState } from '../../components/common/ErrorState/ErrorState';
import { Skeleton } from '../../components/common/Skeleton/Skeleton';
import { useAuth } from '../../contexts/AuthContext';
import { userService } from '../../services/userService';
import { postService } from '../../services/postService';
import { messageService } from '../../services/messageService';
import type { Post, User } from '../../types';

export const Profile: React.FC = () => {
  const { username = '' } = useParams();
  const navigate = useNavigate();
  const { currentUser } = useAuth();
  const [user, setUser] = useState<User | null>(null);
  const [posts, setPosts] = useState<Post[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const profile = await userService.getUser(username);
      if (!profile) {
        setError('Artist not found.');
        setUser(null);
        return;
      }
      setUser(profile);
      setPosts(await postService.getPostsByUser(profile.id));
    } catch {
      setError('Could not load this profile.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
  }, [username]);

  const openMessage = async () => {
    if (!user) return;
    const convos = await messageService.getConversations();
    const existing = convos.find((c) => c.participantUsername === user.username);
    if (existing) navigate(`/messages/${existing.id}`);
    else navigate('/messages');
  };

  return (
    <PageLayout wide>
      {loading && <Skeleton height={220} />}
      {error && <ErrorState message={error} onRetry={load} />}
      {user && !loading && (
        <>
          <ProfileHeader
            user={user}
            isOwn={currentUser?.username === user.username}
            onMessage={openMessage}
          />
          {posts.length === 0 ? (
            <EmptyState
              title="No posts yet"
              message="This artist has not published work on ArtLink yet."
            />
          ) : (
            <PostGrid posts={posts} />
          )}
        </>
      )}
    </PageLayout>
  );
};

export default Profile;
