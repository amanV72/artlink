import React, { useEffect, useRef } from 'react';
import { Link } from 'react-router-dom';
import { Button } from '../../components/common/Button/Button';
import './Landing.css';

export const Landing: React.FC = () => {
  const pageRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const page = pageRef.current;
    if (!page) return;

    const handleMouseMove = (event: MouseEvent) => {
      const x = (event.clientX / window.innerWidth - 0.5) * 2;
      const y = (event.clientY / window.innerHeight - 0.5) * 2;

      page.style.setProperty('--mouse-x', `${x}`);
      page.style.setProperty('--mouse-y', `${y}`);
    };

    window.addEventListener('mousemove', handleMouseMove);

    return () => {
      window.removeEventListener('mousemove', handleMouseMove);
    };
  }, []);

  return (
    <div ref={pageRef} className="artlink-page">

      {/* Navigation */}
      <header className="al-nav">

        <Link to="/" className="al-brand">
          <span className="al-logo">A</span>
          <span className="al-brand-text">ArtLink</span>
        </Link>

        <nav className="al-nav-links">
          <a href="#why-artlink">Why ArtLink</a>
          <a href="#how-it-works">How it works</a>
        </nav>

        <div className="al-nav-actions">
          <Link to="/login" className="al-login">
            Log in
          </Link>

          <Link to="/login">
            <Button>Get started</Button>
          </Link>
        </div>

      </header>


      {/* Hero */}
      <main>

        <section className="al-hero">

          <div className="al-hero-copy">

            <div className="al-eyebrow">
              <span className="al-dot" />
              Built for creative professionals
            </div>

            <h1 className="al-hero-title">
              <span>Don't just</span>
              <span className="al-outline">post.</span>
              <span className="al-gradient">Connect.</span>
            </h1>

            <p className="al-description">
              ArtLink is where artists build a professional identity,
              discover people by skill, and turn creative work into
              real collaboration.
            </p>

            <div className="al-actions">

              <Link to="/login">
                <Button size="lg">
                  Create your profile
                  <span className="al-arrow">→</span>
                </Button>
              </Link>

              <a href="#why-artlink" className="al-secondary">
                See why artists use ArtLink ↓
              </a>

            </div>

            <div className="al-trust">
              <span className="al-trust-line" />
              <span>For artists who want to be found for what they do.</span>
              <span className="al-trust-line" />
            </div>

          </div>


          {/* Network */}
          <div className="al-network">

            <div className="al-network-orb al-orb-one" />
            <div className="al-network-orb al-orb-two" />

            <svg
              className="al-connections"
              viewBox="0 0 600 500"
              preserveAspectRatio="none"
              aria-hidden="true"
            >
              <path d="M110 120 C210 100 240 220 300 250" />
              <path d="M490 110 C400 150 390 200 300 250" />
              <path d="M105 390 C200 350 240 300 300 250" />
              <path d="M490 380 C410 350 380 290 300 250" />
            </svg>

            <div className="al-center">
              <div className="al-center-logo">A</div>
              <strong>ArtLink</strong>
              <span>Find your people.</span>
            </div>


            <div className="al-node al-node-one">

              <div className="al-avatar al-purple">
                3D
              </div>

              <div>
                <strong>3D Artist</strong>
                <span>Blender · Cinema 4D</span>
              </div>

              <i>+</i>

            </div>


            <div className="al-node al-node-two">

              <div className="al-avatar al-blue">
                SD
              </div>

              <div>
                <strong>Sound Designer</strong>
                <span>Film · Games · Audio</span>
              </div>

              <i>+</i>

            </div>


            <div className="al-node al-node-three">

              <div className="al-avatar al-orange">
                AD
              </div>

              <div>
                <strong>Art Director</strong>
                <span>Brand · Visual · Film</span>
              </div>

              <i>+</i>

            </div>


            <div className="al-node al-node-four">

              <div className="al-avatar al-pink">
                PH
              </div>

              <div>
                <strong>Photographer</strong>
                <span>Editorial · Fashion</span>
              </div>

              <i>+</i>

            </div>

          </div>

        </section>


        {/* Why ArtLink */}
        <section id="why-artlink" className="al-difference">

          <div className="al-section-heading">

            <div>

              <span className="al-section-label">
                WHY ARTLINK
              </span>

              <h2>
                Social media shows you
                <br />

                <span className="al-muted">
                  what's popular.
                </span>

                <br />

                ArtLink shows you
                <em> who fits.</em>
              </h2>

            </div>

            <p className="al-section-support">
              Built for how creative work actually happens —
              with context, intent, and the right people.
            </p>

          </div>


          {/* Feature Cards */}
          <div className="al-feature-grid">


            {/* Professional Identity */}
            <article className="al-card al-card-large">

              <div className="al-card-top">
                <span>01</span>
                <span className="al-card-icon">✦</span>
              </div>

              <div className="al-card-visual">

                <div className="al-profile">

                  <div className="al-profile-avatar">
                    AR
                  </div>

                  <div className="al-profile-name">
                    Alex Rivera
                  </div>

                  <div className="al-profile-role">
                    3D Artist
                  </div>

                  <div className="al-tags">
                    <span>Blender</span>
                    <span>3D</span>
                    <span>Motion</span>
                  </div>

                  <div className="al-looking">
                    <small>LOOKING FOR</small>
                    <strong>Motion designers</strong>
                  </div>

                </div>

              </div>

              <div>
                <h3>Professional identity</h3>

                <p>
                  Your profile tells people what you do,
                  what you use, and what you're looking for —
                  before they even see your work.
                </p>
              </div>

            </article>


            {/* Skill Discovery */}
            <article className="al-card">

              <div className="al-card-top">
                <span>02</span>
                <span className="al-card-icon">⌕</span>
              </div>

              <div className="al-card-visual al-search-visual">

                <div className="al-search">
                  <span className="al-search-icon">⌕</span>
                  <span>3D artist</span>
                  <span className="al-cursor" />
                </div>

                <div className="al-result">

                  <div className="al-result-avatar">
                    JM
                  </div>

                  <div>
                    <strong>Jamie Miller</strong>
                    <span className="al-result-info">
                      3D Artist · Blender
                    </span>
                  </div>

                  <span className="al-match">
                    98%
                  </span>

                </div>

                <div className="al-result">

                  <div className="al-result-avatar two">
                    SK
                  </div>

                  <div>
                    <strong>Sam Kim</strong>
                    <span className="al-result-info">
                      Character · Cinema 4D
                    </span>
                  </div>

                  <span className="al-match">
                    91%
                  </span>

                </div>

              </div>

              <div>
                <h3>Skill-based discovery</h3>

                <p>
                  Search for people by skills, tools,
                  categories and creative intent —
                  not follower count.
                </p>
              </div>

            </article>


            {/* Artwork */}
            <article className="al-card">

              <div className="al-card-top">
                <span>03</span>
                <span className="al-card-icon">◇</span>
              </div>

              <div className="al-card-visual">

                <div className="al-work-piece al-work-one">
                  3D
                </div>

                <div className="al-work-piece al-work-two">
                  FILM
                </div>

                <div className="al-work-piece al-work-three">
                  TYPE
                </div>

                <div className="al-work-meta">
                  <span>TOOLS</span>
                  <strong>Blender · After Effects</strong>
                </div>

              </div>

              <div>
                <h3>Artwork as proof</h3>

                <p>
                  Your work carries context — category,
                  skills and tools — so people understand
                  your capability, not just your aesthetics.
                </p>
              </div>

            </article>

          </div>

        </section>


        {/* Final CTA */}
        <section id="how-it-works" className="al-final">

          <span className="al-section-label">
            YOUR WORK DESERVES MORE
          </span>

          <h2>
            Stop waiting for the
            <span> right people </span>
            to find you.
          </h2>

          <p>
            Build your professional identity.
            Show what you can do.
            Find people worth creating with.
          </p>

          <Link to="/login">

            <Button size="lg">
              Join ArtLink
              <span className="al-arrow">→</span>
            </Button>

          </Link>

          <div className="al-final-note">
            Free to join · Built for artists
          </div>

        </section>

      </main>


      {/* Footer */}
      <footer className="al-footer">

        <div className="al-footer-brand">
          <span className="al-logo">A</span>
          <strong>ArtLink</strong>
        </div>

        <span>
          © 2026 ArtLink. Made for artists.
        </span>

        <div className="al-footer-links">
          <a href="/">About</a>
          <a href="/">Privacy</a>
          <a href="/">Terms</a>
        </div>

      </footer>

    </div>
  );
};

export default Landing;