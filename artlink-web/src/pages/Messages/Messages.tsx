import React, { useEffect, useState } from 'react';
import { MessageSquare } from 'lucide-react';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { ConversationList } from '../../components/messaging/ConversationList';
import { EmptyState } from '../../components/common/EmptyState/EmptyState';
import { ErrorState } from '../../components/common/ErrorState/ErrorState';
import { Skeleton } from '../../components/common/Skeleton/Skeleton';
import { messageService } from '../../services/messageService';
import type { Conversation } from '../../types';

export const Messages: React.FC = () => {
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      setConversations(await messageService.getConversations());
    } catch {
      setError('Could not load conversations.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
  }, []);

  return (
    <PageLayout>
      <h1 className="page-title">Messages</h1>
      {loading && <Skeleton height={200} />}
      {error && <ErrorState message={error} onRetry={load} />}
      {!loading && !error && conversations.length === 0 && (
        <EmptyState
          icon={<MessageSquare size={36} />}
          title="No conversations yet"
          message="Start a conversation with an artist you admire."
        />
      )}
      {!loading && !error && <ConversationList conversations={conversations} />}
    </PageLayout>
  );
};

export default Messages;
