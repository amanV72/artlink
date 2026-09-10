import { delay } from './api';
import { mockConversations, mockMessages } from '../data/mockMessages';
import type { Conversation, Message } from '../types';

let conversations: Conversation[] = mockConversations.map((c) => ({ ...c }));
let messages: Message[] = mockMessages.map((m) => ({ ...m }));

export const messageService = {
  getConversations: async (): Promise<Conversation[]> => {
    await delay();
    return [...conversations].sort(
      (a, b) => new Date(b.lastMessageTime).getTime() - new Date(a.lastMessageTime).getTime()
    );
  },

  getConversation: async (id: string): Promise<Conversation | null> => {
    await delay(120);
    const conv = conversations.find((c) => c.id === id);
    return conv ? { ...conv } : null;
  },

  getMessages: async (conversationId: string): Promise<Message[]> => {
    await delay();
    return messages
      .filter((m) => m.conversationId === conversationId)
      .sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime());
  },

  sendMessage: async (conversationId: string, senderId: string, content: string): Promise<Message> => {
    await delay(150);
    const message: Message = {
      id: `m${Date.now()}`,
      conversationId,
      senderId,
      content,
      status: 'sent',
      createdAt: new Date().toISOString(),
    };
    messages = [...messages, message];
    conversations = conversations.map((c) =>
      c.id === conversationId
        ? { ...c, lastMessage: content, lastMessageTime: message.createdAt, unreadCount: 0 }
        : c
    );
    return { ...message };
  },
};
