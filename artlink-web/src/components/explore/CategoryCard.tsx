import React from 'react';
import './CategoryCard.css';

interface CategoryCardProps {
  name: string;
  onSelect: (name: string) => void;
}

export const CategoryCard: React.FC<CategoryCardProps> = ({ name, onSelect }) => (
  <button type="button" className="category-card" onClick={() => onSelect(name)}>
    <span>{name}</span>
  </button>
);
