import React from 'react';
import { useNavigate } from 'react-router-dom';
import type { Post } from '../../types';
import './PostGrid.css';

interface PostGridProps {
  posts: Post[];
}

export const PostGrid: React.FC<PostGridProps> = ({ posts }) => {
  const navigate = useNavigate();

  return (
    <div className="post-grid">
      {posts.map((post) => (
        <button
          key={post.id}
          type="button"
          className="post-grid__item"
          onClick={() => navigate(`/post/${post.id}`)}
        >
          {post.imageUrl && <img src={post.imageUrl} alt={post.caption} loading="lazy" />}
          <span className="post-grid__overlay">
            {post.artCategory} · {post.skillsUsed[0]}
          </span>
        </button>
      ))}
    </div>
  );
};
