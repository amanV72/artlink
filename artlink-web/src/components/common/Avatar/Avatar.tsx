import React from 'react';
import './Avatar.css';

interface AvatarProps {
  src: string | null;
  alt: string;
  size?: 'sm' | 'md' | 'lg' | 'xl';
  level?: number;
  className?: string;
}

export const Avatar: React.FC<AvatarProps> = ({ 
  src, 
  alt, 
  size = 'md', 
  level,
  className = '' 
}) => {
  const baseClass = 'artlink-avatar';
  const containerClasses = [
    `${baseClass}-container`,
    `${baseClass}-container--${size}`,
    level ? `${baseClass}-container--level-${level}` : '',
    className
  ].filter(Boolean).join(' ');

  const initials = alt.substring(0, 2).toUpperCase();

  return (
    <div className={containerClasses}>
      {src ? (
        <img src={src} alt={alt} className={baseClass} />
      ) : (
        <div className={`${baseClass} ${baseClass}--fallback`}>
          {initials}
        </div>
      )}
      {level && (
        <div className={`${baseClass}-level-badge`} title={`Level ${level}`}>
          {level}
        </div>
      )}
    </div>
  );
};
