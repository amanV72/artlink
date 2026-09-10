import React, { useState } from 'react';
import { ExternalLink } from 'lucide-react';
import { Avatar } from '../common/Avatar/Avatar';
import { Badge } from '../common/Badge/Badge';
import { Button } from '../common/Button/Button';
import { userService } from '../../services/userService';
import { formatCompactNumber } from '../../utils/formatters';
import type { User } from '../../types';
import './ProfileHeader.css';

interface ProfileHeaderProps {
  user: User;
  isOwn: boolean;
  onMessage?: () => void;
}

export const ProfileHeader: React.FC<ProfileHeaderProps> = ({ user, isOwn, onMessage }) => {
  const [following, setFollowing] = useState(user.isFollowing);
  const [followers, setFollowers] = useState(user.followersCount);

  const toggleFollow = async () => {
    const next = !following;
    setFollowing(next);
    setFollowers((c) => (next ? c + 1 : Math.max(0, c - 1)));
    try {
      const updated = next
        ? await userService.follow(user.username)
        : await userService.unfollow(user.username);
      setFollowing(updated.isFollowing);
      setFollowers(updated.followersCount);
    } catch {
      setFollowing(!next);
      setFollowers((c) => (next ? Math.max(0, c - 1) : c + 1));
    }
  };

  return (
    <header className="profile-header">
      <Avatar src={user.profilePicture} alt={user.fullName} size="xl" level={user.level} />
      <div className="profile-header__info">
        <div className="profile-header__title-row">
          <div>
            <h1>
              {user.fullName}
              {user.isVerified && <span className="profile-header__verified">Verified</span>}
            </h1>
            <p className="profile-header__handle">@{user.username} · {user.title} · Lv {user.level}</p>
          </div>
          {!isOwn && (
            <div className="profile-header__actions">
              <Button variant={following ? 'secondary' : 'primary'} onClick={toggleFollow}>
                {following ? 'Following' : 'Follow'}
              </Button>
              <Button variant="outline" onClick={onMessage}>Message</Button>
            </div>
          )}
        </div>
        <p className="profile-header__bio">{user.bio}</p>
        <div className="profile-header__stats">
          <span><strong>{formatCompactNumber(user.postsCount)}</strong> posts</span>
          <span><strong>{formatCompactNumber(followers)}</strong> followers</span>
          <span><strong>{formatCompactNumber(user.followingCount)}</strong> following</span>
        </div>
        <div className="profile-header__tags">
          <Badge variant="primary">{user.artCategory}</Badge>
          {user.skills.map((s) => <Badge key={s}>{s}</Badge>)}
        </div>
        <div className="profile-header__intents">
          {user.availableFor.map((i) => (
            <Badge key={`a-${i}`} variant="intent-available">Available: {i}</Badge>
          ))}
          {user.lookingFor.map((i) => (
            <Badge key={`l-${i}`} variant="intent-looking">Looking: {i}</Badge>
          ))}
        </div>
        {user.portfolioUrl && (
          <a href={user.portfolioUrl} target="_blank" rel="noreferrer" className="profile-header__portfolio">
            <ExternalLink size={14} /> Portfolio
          </a>
        )}
      </div>
    </header>
  );
};
