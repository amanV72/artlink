import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Avatar } from '../common/Avatar/Avatar';
import { formatTimeAgo } from '../../utils/formatters';
import type { Conversation } from '../../types';
import './ConversationList.css';

interface ConversationListProps {
  conversations: Conversation[];
  activeId?: string;
}

export const ConversationList: React.FC<ConversationListProps> = ({ conversations, activeId }) => {
  const navigate = useNavigate();

  return (
    <ul className="conv-list">
      {conversations.map((c) => (
        <li key={c.id}>
          <button
            type="button"
            className={`conv-list__item ${activeId === c.id ? 'is-active' : ''}`}
            onClick={() => navigate(`/messages/${c.id}`)}
          >
            <div className="conv-list__avatar">
              <Avatar src={c.participantAvatar} alt={c.participantName} size="md" />
              {c.isOnline && <span className="conv-list__online" aria-label="Online" />}
            </div>
            <div className="conv-list__body">
              <div className="conv-list__row">
                <strong>{c.participantName}</strong>
                <span>{formatTimeAgo(c.lastMessageTime)}</span>
              </div>
              <p className="truncate">{c.lastMessage}</p>
            </div>
            {c.unreadCount > 0 && <span className="conv-list__unread">{c.unreadCount}</span>}
          </button>
        </li>
      ))}
    </ul>
  );
};
