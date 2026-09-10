import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { Avatar } from '../common/Avatar/Avatar';
import { Badge } from '../common/Badge/Badge';
import { Button } from '../common/Button/Button';
import { userService } from '../../services/userService';
import { formatCompactNumber } from '../../utils/formatters';
import type { User } from '../../types';
import './ArtistCard.css';

interface ArtistCardProps {
  user: User;
}

export const ArtistCard: React.FC<ArtistCardProps> = ({ user }) => {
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
    <article className="artist-card">
      <Link to={`/profile/${user.username}`} className="artist-card__link">
        <Avatar src={user.profilePicture} alt={user.fullName} size="lg" level={user.level} />
        <h3>
          {user.fullName}
          {user.isVerified && <span aria-label="Verified"> ✓</span>}
        </h3>
        <p>@{user.username} · {user.artCategory}</p>
      </Link>
      <div className="artist-card__skills">
        {user.skills.slice(0, 3).map((s) => (
          <Badge key={s}>{s}</Badge>
        ))}
      </div>
      <div className="artist-card__intents">
        {user.availableFor.slice(0, 1).map((i) => (
          <Badge key={i} variant="intent-available">{i}</Badge>
        ))}
        {user.lookingFor.slice(0, 1).map((i) => (
          <Badge key={i} variant="intent-looking">{i}</Badge>
        ))}
      </div>
      <p className="artist-card__stats">{formatCompactNumber(followers)} followers</p>
      <Button variant={following ? 'secondary' : 'primary'} size="sm" fullWidth onClick={toggleFollow}>
        {following ? 'Following' : 'Follow'}
      </Button>
    </article>
  );
};
