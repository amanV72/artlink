import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Bell } from 'lucide-react';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { NotificationItem } from '../../components/notification/NotificationItem';
import { EmptyState } from '../../components/common/EmptyState/EmptyState';
import { ErrorState } from '../../components/common/ErrorState/ErrorState';
import { Skeleton } from '../../components/common/Skeleton/Skeleton';
import { notificationService } from '../../services/notificationService';
import type { Notification } from '../../types';

export const Notifications: React.FC = () => {
  const navigate = useNavigate();
  const [items, setItems] = useState<Notification[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      setItems(await notificationService.getNotifications());
    } catch {
      setError('Could not load notifications.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
  }, []);

  const open = async (n: Notification) => {
    await notificationService.markRead(n.id);
    setItems((prev) => prev.map((item) => (item.id === n.id ? { ...item, isRead: true } : item)));
    if (n.type === 'follow' || n.type === 'collab_request') {
      navigate(`/profile/${n.actorUsername}`);
      return;
    }
    if (n.targetId) {
      if (n.type === 'like' || n.type === 'comment' || n.type === 'mention') {
        navigate(`/post/${n.targetId}`);
        return;
      }
    }
  };

  return (
    <PageLayout>
      <h1 className="page-title">Notifications</h1>
      {loading && <Skeleton height={180} />}
      {error && <ErrorState message={error} onRetry={load} />}
      {!loading && !error && items.length === 0 && (
        <EmptyState
          icon={<Bell size={36} />}
          title="Nothing new yet"
          message="Engage with the community and notifications will show up here."
        />
      )}
      {!loading && !error && items.map((n) => (
        <NotificationItem key={n.id} notification={n} onOpen={open} />
      ))}
    </PageLayout>
  );
};

export default Notifications;
