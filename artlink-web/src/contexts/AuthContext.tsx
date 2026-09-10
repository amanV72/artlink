import React, { createContext, useContext, useState, useEffect } from 'react';
import type { User } from '../types';
import { currentUser as mockCurrentUser } from '../data/mockUsers';

interface AuthContextType {
  currentUser: User | null;
  isAuthenticated: boolean;
  login: () => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    // Check for saved session
    const saved = localStorage.getItem('artlink-auth');
    if (saved === 'true') {
      setCurrentUser(mockCurrentUser);
    }
    setIsLoading(false);
  }, []);

  const login = () => {
    localStorage.setItem('artlink-auth', 'true');
    setCurrentUser(mockCurrentUser);
  };

  const logout = () => {
    localStorage.removeItem('artlink-auth');
    setCurrentUser(null);
  };

  if (isLoading) {
    return <div>Loading...</div>; // Could be replaced with a proper Splash/Loading screen
  }

  return (
    <AuthContext.Provider value={{ currentUser, isAuthenticated: !!currentUser, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
