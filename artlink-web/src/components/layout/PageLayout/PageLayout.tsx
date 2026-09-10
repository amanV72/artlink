import React from 'react';
import { Sidebar } from '../Sidebar/Sidebar';
import { BottomNav } from '../BottomNav/BottomNav';
import './PageLayout.css';

interface PageLayoutProps {
  children: React.ReactNode;
  rightSidebar?: React.ReactNode;
  wide?: boolean;
}

export const PageLayout: React.FC<PageLayoutProps> = ({ children, rightSidebar, wide = false }) => {
  return (
    <div className="artlink-page-layout">
      <Sidebar />

      <main className="artlink-main-content">
        <div className={`artlink-content-wrapper ${wide ? 'artlink-content-wrapper--wide' : ''}`}>
          {children}
        </div>
      </main>

      {rightSidebar && (
        <aside className="artlink-right-sidebar">
          <div className="artlink-right-sidebar__content">
            {rightSidebar}
          </div>
        </aside>
      )}

      <BottomNav />
    </div>
  );
};
