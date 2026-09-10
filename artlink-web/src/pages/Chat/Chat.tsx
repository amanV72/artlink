import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { ChatBubble } from '../../components/messaging/ChatBubble';
import { ChatInput } from '../../components/messaging/ChatInput';
import { Avatar } from '../../components/common/Avatar/Avatar';
import { ErrorState } from '../../components/common/ErrorState/ErrorState';
import { Skeleton } from '../../components/common/Skeleton/Skeleton';
import { useAuth } from '../../contexts/AuthContext';
import { messageService } from '../../services/messageService';
import type { Conversation, Message } from '../../types';
import './Chat.css';

export const Chat: React.FC = () => {
  const { id = '' } = useParams();
  const navigate = useNavigate();
  const { currentUser } = useAuth();
  const [conversation, setConversation] = useState<Conversation | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const conv = await messageService.getConversation(id);
      if (!conv) {
        setError('Conversation not found.');
        return;
      }
      setConversation(conv);
      setMessages(await messageService.getMessages(id));
    } catch {
      setError('Could not load this chat.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
  }, [id]);

  const send = async (content: string) => {
    if (!currentUser) return;
    const created = await messageService.sendMessage(id, currentUser.id, content);
    setMessages((prev) => [...prev, created]);
  };

  return (
    <PageLayout>
      <button type="button" className="back-link" onClick={() => navigate('/messages')}>
        <ArrowLeft size={18} /> Messages
      </button>
      {loading && <Skeleton height={240} />}
      {error && <ErrorState message={error} onRetry={load} />}
      {conversation && !loading && (
        <div className="chat">
          <header className="chat__header">
            <button type="button" onClick={() => navigate(`/profile/${conversation.participantUsername}`)}>
              <Avatar src={conversation.participantAvatar} alt={conversation.participantName} size="sm" />
            </button>
            <div>
              <strong>{conversation.participantName}</strong>
              <p>{conversation.isOnline ? 'Online' : 'Offline'} · @{conversation.participantUsername}</p>
            </div>
          </header>
          <div className="chat__thread">
            {messages.map((m) => (
              <ChatBubble key={m.id} message={m} isOwn={m.senderId === currentUser?.id} />
            ))}
          </div>
          <ChatInput onSend={send} />
        </div>
      )}
    </PageLayout>
  );
};

export default Chat;
