import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Heart, MessageCircle, Bookmark, Handshake } from 'lucide-react';
import { Avatar } from '../common/Avatar/Avatar';
import { Badge } from '../common/Badge/Badge';
import { likeService } from '../../services/likeService';
import { formatCompactNumber, formatTimeAgo } from '../../utils/formatters';
import type { Post } from '../../types';
import './PostCard.css';

interface PostCardProps {
  post: Post;
  compact?: boolean;
}

export const PostCard: React.FC<PostCardProps> = ({ post, compact = false }) => {
  const navigate = useNavigate();
  const [liked, setLiked] = useState(post.isLiked);
  const [saved, setSaved] = useState(post.isSaved);
  const [likeCount, setLikeCount] = useState(post.likeCount);

  const toggleLike = async (e: React.MouseEvent) => {
    e.stopPropagation();
    const next = !liked;
    setLiked(next);
    setLikeCount((c) => (next ? c + 1 : Math.max(0, c - 1)));
    try {
      if (next) await likeService.like(post.id);
      else await likeService.unlike(post.id);
    } catch {
      setLiked(!next);
      setLikeCount((c) => (next ? Math.max(0, c - 1) : c + 1));
    }
  };

  const toggleSave = async (e: React.MouseEvent) => {
    e.stopPropagation();
    const next = !saved;
    setSaved(next);
    try {
      if (next) await likeService.save(post.id);
      else await likeService.unsave(post.id);
    } catch {
      setSaved(!next);
    }
  };

  return (
    <article className={`post-card ${compact ? 'post-card--compact' : ''}`}>
      <header className="post-card__header">
        <Link to={`/profile/${post.username}`} className="post-card__artist" onClick={(e) => e.stopPropagation()}>
          <Avatar src={post.userAvatar} alt={post.userFullName} size="sm" level={post.userLevel} />
          <div>
            <div className="post-card__name">
              {post.userFullName}
              {post.userIsVerified && <span className="post-card__verified" aria-label="Verified">✓</span>}
            </div>
            <div className="post-card__meta">
              {post.userTitle} · {formatTimeAgo(post.createdAt)}
            </div>
          </div>
        </Link>
        <Badge variant="outline">{post.artCategory}</Badge>
      </header>

      {post.imageUrl && (
        <button
          type="button"
          className="post-card__media"
          onClick={() => navigate(`/post/${post.id}`)}
          aria-label={`View artwork by ${post.userFullName}`}
        >
          <img src={post.imageUrl} alt={post.caption} loading="lazy" />
        </button>
      )}

      <div className="post-card__body">
        <p className="post-card__caption">{post.caption}</p>
        <div className="post-card__skills">
          {post.skillsUsed.slice(0, 4).map((skill) => (
            <Badge key={skill} variant="secondary">{skill}</Badge>
          ))}
          {post.openToCollab && (
            <Badge variant="intent-available" icon={<Handshake size={12} />}>
              Open to collab
            </Badge>
          )}
        </div>
      </div>

      <footer className="post-card__actions">
        <button
          type="button"
          className={liked ? 'is-active-heart' : ''}
          onClick={toggleLike}
          aria-pressed={liked}
          aria-label="Like"
        >
          <Heart size={20} fill={liked ? 'currentColor' : 'none'} />
          {formatCompactNumber(likeCount)}
        </button>
        <button type="button" onClick={() => navigate(`/post/${post.id}`)} aria-label="Comments">
          <MessageCircle size={20} />
          {formatCompactNumber(post.commentCount)}
        </button>
        <button
          type="button"
          className={saved ? 'is-active' : ''}
          onClick={toggleSave}
          aria-pressed={saved}
          aria-label="Save"
        >
          <Bookmark size={20} fill={saved ? 'currentColor' : 'none'} />
        </button>
      </footer>
    </article>
  );
};
