import React from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { Button } from '../../components/common/Button/Button';
import { useAuth } from '../../contexts/AuthContext';
import './Login.css';

export const Login: React.FC = () => {
  const { isAuthenticated, login } = useAuth();
  const navigate = useNavigate();

  if (isAuthenticated) {
    return <Navigate to="/feed" replace />;
  }

  const handleLogin = () => {
    login();
    navigate('/feed');
  };

  return (
    <div className="login">
      <div className="login__card">
        <div className="login__logo">A</div>
        <h1>Welcome to ArtLink</h1>
        <p>Mock authentication for the MVP. Future: Keycloak PKCE / JWT.</p>
        <Button fullWidth size="lg" onClick={handleLogin}>
          Continue as Aman Kumar
        </Button>
      </div>
    </div>
  );
};

export default Login;
