import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageLayout } from '../../components/layout/PageLayout/PageLayout';
import { Button } from '../../components/common/Button/Button';
import { Badge } from '../../components/common/Badge/Badge';
import { useAuth } from '../../contexts/AuthContext';
import { mediaService } from '../../services/mediaService';
import { postService } from '../../services/postService';
import { ART_CATEGORIES, SKILLS } from '../../data/constants';
import { isNonEmpty } from '../../utils/validators';
import './CreatePost.css';

export const CreatePost: React.FC = () => {
  const { currentUser } = useAuth();
  const navigate = useNavigate();
  const [caption, setCaption] = useState('');
  const [tags, setTags] = useState('');
  const [category, setCategory] = useState(ART_CATEGORIES[0]);
  const [skills, setSkills] = useState<string[]>([]);
  const [tools, setTools] = useState('');
  const [openToCollab, setOpenToCollab] = useState(false);
  const [preview, setPreview] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  const toggleSkill = (skill: string) => {
    setSkills((prev) => (prev.includes(skill) ? prev.filter((s) => s !== skill) : [...prev, skill]));
  };

  const onFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setPreview(await mediaService.uploadPreview(file));
  };

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!currentUser) return;
    if (!isNonEmpty(caption)) {
      setError('Add a caption that describes the work.');
      return;
    }
    setSaving(true);
    setError('');
    try {
      const post = await postService.createPost({
        userId: currentUser.id,
        username: currentUser.username,
        userFullName: currentUser.fullName,
        userAvatar: currentUser.profilePicture,
        userLevel: currentUser.level,
        userTitle: currentUser.title,
        userIsVerified: currentUser.isVerified,
        imageUrl: preview,
        caption: caption.trim(),
        tags: tags.split(',').map((t) => t.trim()).filter(Boolean),
        artCategory: category,
        skillsUsed: skills,
        toolsUsed: tools.split(',').map((t) => t.trim()).filter(Boolean),
        openToCollab,
      });
      navigate(`/post/${post.id}`);
    } catch {
      setError('Could not create the post.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <PageLayout>
      <h1 className="page-title">Share artwork</h1>
      <p className="create-lede">Tag skills and tools so this post proves capability, not just looks.</p>
      <form className="create-form" onSubmit={submit}>
        <label className="create-upload">
          {preview ? <img src={preview} alt="Artwork preview" /> : <span>Upload artwork (preview only)</span>}
          <input type="file" accept="image/*" onChange={onFile} />
        </label>
        <label>
          Caption
          <textarea rows={4} value={caption} onChange={(e) => setCaption(e.target.value)} required />
        </label>
        <label>
          Art category
          <select value={category} onChange={(e) => setCategory(e.target.value)}>
            {ART_CATEGORIES.map((c) => (
              <option key={c} value={c}>{c}</option>
            ))}
          </select>
        </label>
        <fieldset>
          <legend>Skills used</legend>
          <div className="create-skills">
            {SKILLS.slice(0, 24).map((skill) => (
              <Badge
                key={skill}
                variant={skills.includes(skill) ? 'primary' : 'outline'}
                onClick={() => toggleSkill(skill)}
              >
                {skill}
              </Badge>
            ))}
          </div>
        </fieldset>
        <label>
          Tools (comma separated)
          <input value={tools} onChange={(e) => setTools(e.target.value)} placeholder="Procreate, Blender, Ableton" />
        </label>
        <label>
          Tags (comma separated)
          <input value={tags} onChange={(e) => setTags(e.target.value)} placeholder="characterdesign, fantasy" />
        </label>
        <label className="create-check">
          <input type="checkbox" checked={openToCollab} onChange={(e) => setOpenToCollab(e.target.checked)} />
          Open to collaboration on this work
        </label>
        {error && <p className="create-error">{error}</p>}
        <Button type="submit" isLoading={saving} fullWidth>
          Publish
        </Button>
      </form>
    </PageLayout>
  );
};

export default CreatePost;
