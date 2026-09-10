import React from 'react';
import { Link } from 'react-router-dom';
import { Avatar } from '../common/Avatar/Avatar';
import { formatTimeAgo } from '../../utils/formatters';
import type { Comment } from '../../types';
import './CommentItem.css';

interface CommentItemProps {
  comment: Comment;
}

export const CommentItem: React.FC<CommentItemProps> = ({ comment }) => (
  <article className={`comment-item ${comment.parentId ? 'comment-item--reply' : ''}`}>
    <Link to={`/profile/${comment.username}`}>
      <Avatar src={comment.userAvatar} alt={comment.username} size="sm" level={comment.userLevel} />
    </Link>
    <div>
      <div className="comment-item__meta">
        <Link to={`/profile/${comment.username}`}>@{comment.username}</Link>
        <span>{formatTimeAgo(comment.createdAt)}</span>
      </div>
      <p>{comment.content}</p>
    </div>
  </article>
);
