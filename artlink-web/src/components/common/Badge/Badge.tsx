import React from 'react';
import './Badge.css';

interface BadgeProps {
  children: React.ReactNode;
  variant?: 'primary' | 'secondary' | 'outline' | 'intent-available' | 'intent-looking';
  icon?: React.ReactNode;
  className?: string;
  onClick?: () => void;
}

export const Badge: React.FC<BadgeProps> = ({
  children,
  variant = 'secondary',
  icon,
  className = '',
  onClick
}) => {
  const baseClass = 'artlink-badge';
  const classes = [
    baseClass,
    `${baseClass}--${variant}`,
    onClick ? `${baseClass}--clickable` : '',
    className
  ].filter(Boolean).join(' ');

  return (
    <span className={classes} onClick={onClick} role={onClick ? 'button' : undefined} tabIndex={onClick ? 0 : undefined}>
      {icon && <span className={`${baseClass}-icon`}>{icon}</span>}
      {children}
    </span>
  );
};
