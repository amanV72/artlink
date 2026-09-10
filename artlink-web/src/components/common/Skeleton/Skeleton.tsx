import React from 'react';
import './Skeleton.css';

interface SkeletonProps {
  width?: string | number;
  height?: string | number;
  radius?: string;
  className?: string;
}

export const Skeleton: React.FC<SkeletonProps> = ({
  width = '100%',
  height = 16,
  radius = '8px',
  className = '',
}) => {
  const style: React.CSSProperties = {
    width,
    height,
    borderRadius: radius,
  };
  return <div className={`artlink-skeleton ${className}`} style={style} aria-hidden="true" />;
};

export const PostCardSkeleton: React.FC = () => (
  <div className="artlink-skeleton-card">
    <div className="artlink-skeleton-card__header">
      <Skeleton width={48} height={48} radius="9999px" />
      <div className="artlink-skeleton-card__meta">
        <Skeleton width="40%" height={14} />
        <Skeleton width="24%" height={12} />
      </div>
    </div>
    <Skeleton width="100%" height={320} radius="12px" />
    <Skeleton width="80%" height={14} />
    <Skeleton width="50%" height={12} />
  </div>
);
