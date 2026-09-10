import React, { useState } from 'react';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { Button } from '../../components/common/Button/Button';
import { useAuth } from '../../contexts/AuthContext';
import { useTheme } from '../../contexts/ThemeContext';
import { userService } from '../../services/userService';
import './Settings.css';

export const Settings: React.FC = () => {
  const { currentUser } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const [bio, setBio] = useState(currentUser?.bio ?? '');
  const [portfolioUrl, setPortfolioUrl] = useState(currentUser?.portfolioUrl ?? '');
  const [notifyLikes, setNotifyLikes] = useState(true);
  const [notifyFollows, setNotifyFollows] = useState(true);
  const [saved, setSaved] = useState(false);

  const save = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!currentUser) return;
    await userService.updateProfile(currentUser.username, { bio, portfolioUrl: portfolioUrl || null });
    setSaved(true);
  };

  return (
    <PageLayout>
      <h1 className="page-title">Settings</h1>
      <form className="settings-form" onSubmit={save}>
        <section>
          <h2>Appearance</h2>
          <Button type="button" variant="secondary" onClick={toggleTheme}>
            Theme: {theme === 'light' ? 'Light' : 'Dark'}
          </Button>
        </section>
        <section>
          <h2>Profile</h2>
          <label>
            Bio
            <textarea rows={4} value={bio} onChange={(e) => setBio(e.target.value)} />
          </label>
          <label>
            Portfolio URL
            <input value={portfolioUrl} onChange={(e) => setPortfolioUrl(e.target.value)} />
          </label>
        </section>
        <section>
          <h2>Notifications</h2>
          <label className="settings-check">
            <input type="checkbox" checked={notifyLikes} onChange={(e) => setNotifyLikes(e.target.checked)} />
            Likes and comments
          </label>
          <label className="settings-check">
            <input type="checkbox" checked={notifyFollows} onChange={(e) => setNotifyFollows(e.target.checked)} />
            New followers
          </label>
        </section>
        <Button type="submit">Save changes</Button>
        {saved && <p className="settings-saved">Saved locally (mock).</p>}
      </form>
    </PageLayout>
  );
};

export default Settings;
