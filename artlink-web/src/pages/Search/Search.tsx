import React, { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Search as SearchIcon } from 'lucide-react';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { Input } from '../../components/common/Input/Input';
import { Tabs } from '../../components/common/Tabs/Tabs';
import { ArtistCard } from '../../components/explore/ArtistCard';
import { PostCard } from '../../components/post/PostCard';
import { EmptyState } from '../../components/common/EmptyState/EmptyState';
import { Skeleton } from '../../components/common/Skeleton/Skeleton';
import { useDebounce } from '../../hooks/useDebounce';
import { searchService } from '../../services/searchService';
import type { Post, User } from '../../types';
import './Search.css';

export const Search: React.FC = () => {
  const [params, setParams] = useSearchParams();
  const navigate = useNavigate();
  const initial = params.get('q') ?? '';
  const [query, setQuery] = useState(initial);
  const [suggestions, setSuggestions] = useState<string[]>([]);
  const [tab, setTab] = useState('all');
  const [artists, setArtists] = useState<User[]>([]);
  const [artwork, setArtwork] = useState<Post[]>([]);
  const [loading, setLoading] = useState(false);
  const debounced = useDebounce(query, 280);

  useEffect(() => {
    setQuery(params.get('q') ?? '');
  }, [params]);

  useEffect(() => {
    const run = async () => {
      if (!debounced.trim()) {
        setSuggestions([]);
        setArtists([]);
        setArtwork([]);
        return;
      }
      setLoading(true);
      const [suggest, result] = await Promise.all([
        searchService.suggest(debounced),
        searchService.search(debounced),
      ]);
      setSuggestions(suggest);
      setArtists(result.artists);
      setArtwork(result.artwork);
      setLoading(false);
    };
    void run();
  }, [debounced]);

  const submit = (q: string) => {
    setQuery(q);
    setParams({ q });
  };

  const filteredArtists = artists;
  const filteredArtwork = artwork;
  const showArtists = tab === 'all' || tab === 'artists';
  const showArtwork = tab === 'all' || tab === 'artwork';

  return (
    <PageLayout wide>
      <h1 className="page-title">Search</h1>
      <form
        onSubmit={(e) => {
          e.preventDefault();
          submit(query);
        }}
      >
        <Input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Artists, skills, categories…"
          leftIcon={<SearchIcon size={18} />}
          aria-label="Search"
        />
      </form>
      {suggestions.length > 0 && (
        <div className="search-suggest">
          {suggestions.map((s) => (
            <button key={s} type="button" onClick={() => submit(s)}>
              {s}
            </button>
          ))}
        </div>
      )}
      <Tabs
        tabs={[
          { id: 'all', label: 'All' },
          { id: 'artists', label: 'Artists' },
          { id: 'artwork', label: 'Artwork' },
        ]}
        activeId={tab}
        onChange={setTab}
      />
      {loading && <Skeleton height={180} />}
      {!loading && debounced && artists.length === 0 && artwork.length === 0 && (
        <EmptyState
          title={`No artists found for “${debounced}”`}
          message="Try different skills, categories, or names."
          actionLabel="Browse explore"
          onAction={() => navigate('/explore')}
        />
      )}
      {showArtists && filteredArtists.length > 0 && (
        <>
          <h2 className="search-section">Artists</h2>
          <div className="search-artists">
            {filteredArtists.map((u) => (
              <ArtistCard key={u.id} user={u} />
            ))}
          </div>
        </>
      )}
      {showArtwork && filteredArtwork.length > 0 && (
        <>
          <h2 className="search-section">Artwork</h2>
          <div className="search-artwork">
            {filteredArtwork.map((p) => (
              <PostCard key={p.id} post={p} compact />
            ))}
          </div>
        </>
      )}
    </PageLayout>
  );
};

export default Search;
