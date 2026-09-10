import React from 'react';
import { AlertCircle } from 'lucide-react';
import { Button } from '../Button/Button';
import './ErrorState.css';

interface ErrorStateProps {
  message?: string;
  onRetry?: () => void;
}

export const ErrorState: React.FC<ErrorStateProps> = ({
  message = 'Something went wrong. Please try again.',
  onRetry,
}) => (
  <div className="artlink-error" role="alert">
    <AlertCircle size={32} />
    <p>{message}</p>
    {onRetry && (
      <Button variant="outline" onClick={onRetry}>
        Retry
      </Button>
    )}
  </div>
);
