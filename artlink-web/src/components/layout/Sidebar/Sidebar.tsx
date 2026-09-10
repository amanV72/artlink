import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { Home, Compass, Search, PlusSquare, MessageSquare, Bell, User as UserIcon, Settings, LogOut } from 'lucide-react';
import { useAuth } from '../../../contexts/AuthContext';
import './Sidebar.css';

export const Sidebar: React.FC = () => {
  const { currentUser, logout } = useAuth();
  const navigate = useNavigate();

  const navItems = [
    { icon: <Home size={24} />, label: 'Home', path: '/feed' },
    { icon: <Compass size={24} />, label: 'Explore', path: '/explore' },
    { icon: <Search size={24} />, label: 'Search', path: '/search' },
    { icon: <PlusSquare size={24} />, label: 'Create', path: '/create' },
    { icon: <MessageSquare size={24} />, label: 'Messages', path: '/messages' },
    { icon: <Bell size={24} />, label: 'Notifications', path: '/notifications' },
    { icon: <UserIcon size={24} />, label: 'Profile', path: currentUser ? `/profile/${currentUser.username}` : '/login' },
    { icon: <Settings size={24} />, label: 'Settings', path: '/settings' },
  ];

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <aside className="artlink-sidebar">
      <div className="artlink-sidebar__logo">
        <div className="artlink-sidebar__logo-icon">A</div>
        <span className="artlink-sidebar__logo-text gradient-text">ArtLink</span>
      </div>

      <nav className="artlink-sidebar__nav">
        {navItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) => 
              `artlink-sidebar__nav-item ${isActive ? 'artlink-sidebar__nav-item--active' : ''}`
            }
          >
            <span className="artlink-sidebar__nav-icon">{item.icon}</span>
            <span className="artlink-sidebar__nav-label">{item.label}</span>
          </NavLink>
        ))}
      </nav>

      <div className="artlink-sidebar__footer">
        {currentUser && (
          <button className="artlink-sidebar__nav-item" onClick={handleLogout}>
            <span className="artlink-sidebar__nav-icon"><LogOut size={24} /></span>
            <span className="artlink-sidebar__nav-label">Logout</span>
          </button>
        )}
      </div>
    </aside>
  );
};
