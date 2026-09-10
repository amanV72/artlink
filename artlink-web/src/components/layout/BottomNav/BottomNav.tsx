import React from 'react';
import { NavLink } from 'react-router-dom';
import { Home, Compass, PlusSquare, MessageSquare, User as UserIcon } from 'lucide-react';
import { useAuth } from '../../../contexts/AuthContext';
import './BottomNav.css';

export const BottomNav: React.FC = () => {
  const { currentUser } = useAuth();
  const profilePath = currentUser ? `/profile/${currentUser.username}` : '/login';

  const items = [
    { icon: <Home size={22} />, label: 'Home', path: '/feed' },
    { icon: <Compass size={22} />, label: 'Explore', path: '/explore' },
    { icon: <PlusSquare size={22} />, label: 'Create', path: '/create' },
    { icon: <MessageSquare size={22} />, label: 'Messages', path: '/messages' },
    { icon: <UserIcon size={22} />, label: 'Profile', path: profilePath },
  ];

  return (
    <nav className="artlink-bottom-nav" aria-label="Primary">
      {items.map((item) => (
        <NavLink
          key={item.path}
          to={item.path}
          className={({ isActive }) =>
            `artlink-bottom-nav__item ${isActive ? 'artlink-bottom-nav__item--active' : ''}`
          }
        >
          {item.icon}
          <span>{item.label}</span>
        </NavLink>
      ))}
    </nav>
  );
};
