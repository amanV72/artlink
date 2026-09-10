import React, { forwardRef } from 'react';
import './Input.css';

interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  leftIcon?: React.ReactNode;
  rightIcon?: React.ReactNode;
  fullWidth?: boolean;
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, leftIcon, rightIcon, fullWidth = true, className = '', id, ...props }, ref) => {
    const generatedId = id || `input-${Math.random().toString(36).substr(2, 9)}`;
    
    const containerClasses = [
      'artlink-input-container',
      fullWidth ? 'artlink-input-container--full-width' : '',
      error ? 'artlink-input-container--error' : '',
      className
    ].filter(Boolean).join(' ');

    return (
      <div className={containerClasses}>
        {label && (
          <label htmlFor={generatedId} className="artlink-input-label">
            {label}
          </label>
        )}
        
        <div className="artlink-input-wrapper">
          {leftIcon && <div className="artlink-input-icon artlink-input-icon--left">{leftIcon}</div>}
          
          <input
            ref={ref}
            id={generatedId}
            className={`artlink-input ${leftIcon ? 'artlink-input--with-left-icon' : ''} ${rightIcon ? 'artlink-input--with-right-icon' : ''}`}
            aria-invalid={!!error}
            aria-describedby={error ? `${generatedId}-error` : undefined}
            {...props}
          />
          
          {rightIcon && <div className="artlink-input-icon artlink-input-icon--right">{rightIcon}</div>}
        </div>

        {error && (
          <span id={`${generatedId}-error`} className="artlink-input-error-text">
            {error}
          </span>
        )}
      </div>
    );
  }
);

Input.displayName = 'Input';
