import React from 'react';
import { Avatar } from '../common/Avatar/Avatar';
import { formatTimeAgo } from '../../utils/formatters';
import type { Notification } from '../../types';
import './NotificationItem.css';

interface NotificationItemProps {
  notification: Notification;
  onOpen: (notification: Notification) => void;
}

export const NotificationItem: React.FC<NotificationItemProps> = ({ notification, onOpen }) => (
  <button
    type="button"
    className={`notif-item ${notification.isRead ? '' : 'notif-item--unread'}`}
    onClick={() => onOpen(notification)}
  >
    <Avatar src={notification.actorAvatar} alt={notification.actorUsername} size="md" />
    <div className="notif-item__body">
      <p>
        <strong>@{notification.actorUsername}</strong> {notification.message}
      </p>
      <span>{formatTimeAgo(notification.createdAt)}</span>
    </div>
  </button>
);
