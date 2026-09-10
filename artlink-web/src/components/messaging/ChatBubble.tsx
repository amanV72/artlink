import React from 'react';
import type { Message } from '../../types';
import './ChatBubble.css';

interface ChatBubbleProps {
  message: Message;
  isOwn: boolean;
}

export const ChatBubble: React.FC<ChatBubbleProps> = ({ message, isOwn }) => (
  <div className={`chat-bubble ${isOwn ? 'chat-bubble--own' : ''}`}>
    <p>{message.content}</p>
  </div>
);
