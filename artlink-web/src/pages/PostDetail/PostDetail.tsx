import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { PostCard } from '../../components/post/PostCard';
import { CommentItem } from '../../components/post/CommentItem';
import { Button } from '../../components/common/Button/Button';
import { ErrorState } from '../../components/common/ErrorState/ErrorState';
import { Skeleton } from '../../components/common/Skeleton/Skeleton';
import { useAuth } from '../../contexts/AuthContext';
import { postService } from '../../services/postService';
import { commentService } from '../../services/commentService';
import type { Comment, Post } from '../../types';
import './PostDetail.css';

export const PostDetail: React.FC = () => {
  const { id = '' } = useParams();
  const navigate = useNavigate();
  const { currentUser } = useAuth();
  const [post, setPost] = useState<Post | null>(null);
  const [comments, setComments] = useState<Comment[]>([]);
  const [content, setContent] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const found = await postService.getPost(id);
      if (!found) {
        setError('Artwork not found.');
        return;
      }
      setPost(found);
      setComments(await commentService.getComments(id));
    } catch {
      setError('Could not load this artwork.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
  }, [id]);

  const addComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!currentUser || !content.trim() || !post) return;
    const created = await commentService.addComment({
      postId: post.id,
      userId: currentUser.id,
      username: currentUser.username,
      userAvatar: currentUser.profilePicture,
      userLevel: currentUser.level,
      content: content.trim(),
    });
    setComments((prev) => [...prev, created]);
    setContent('');
  };

  return (
    <PageLayout>
      <button type="button" className="back-link" onClick={() => navigate(-1)}>
        <ArrowLeft size={18} /> Back
      </button>
      {loading && <Skeleton height={400} />}
      {error && <ErrorState message={error} onRetry={load} />}
      {post && !loading && (
        <>
          <PostCard post={post} />
          <section className="post-detail__comments">
            <h2>Comments</h2>
            {comments.map((c) => (
              <CommentItem key={c.id} comment={c} />
            ))}
            <form className="post-detail__form" onSubmit={addComment}>
              <label htmlFor="comment" className="sr-only">Add a comment</label>
              <textarea
                id="comment"
                rows={3}
                value={content}
                onChange={(e) => setContent(e.target.value)}
                placeholder="Share a professional note — skills, process, collaboration…"
              />
              <Button type="submit" disabled={!content.trim()}>Comment</Button>
            </form>
          </section>
        </>
      )}
    </PageLayout>
  );
};

export default PostDetail;
