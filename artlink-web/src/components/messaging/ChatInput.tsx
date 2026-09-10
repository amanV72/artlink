import React, { useState } from 'react';
import { Send } from 'lucide-react';
import { Button } from '../common/Button/Button';
import './ChatInput.css';

interface ChatInputProps {
  onSend: (content: string) => void;
}

export const ChatInput: React.FC<ChatInputProps> = ({ onSend }) => {
  const [value, setValue] = useState('');

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    const content = value.trim();
    if (!content) return;
    onSend(content);
    setValue('');
  };

  return (
    <form className="chat-input" onSubmit={submit}>
      <label htmlFor="chat-message" className="sr-only">Message</label>
      <input
        id="chat-message"
        value={value}
        onChange={(e) => setValue(e.target.value)}
        placeholder="Write a professional message…"
        autoComplete="off"
      />
      <Button type="submit" size="sm" aria-label="Send" leftIcon={<Send size={16} />}>
        Send
      </Button>
    </form>
  );
};
