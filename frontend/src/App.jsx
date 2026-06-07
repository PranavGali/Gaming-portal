import { useEffect, useMemo, useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate, useParams } from 'react-router-dom';
import {
  BarChart3,
  Bell,
  Crown,
  Gamepad2,
  Heart,
  Lock,
  LogOut,
  Medal,
  Play,
  Search,
  Shield,
  Sparkles,
  Trophy,
  User,
  Users,
  Zap
} from 'lucide-react';
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { endpoints } from './services/api';
import { useAuth } from './state/AuthContext';

const fallbackGames = [
  {
    id: 1,
    title: 'Neon Rift',
    category: 'Shooter',
    studio: 'NexusPlay',
    rating: 4.9,
    plays: 18420,
    featured: true,
    description: 'A tactical sci-fi arena shooter with luminous maps, squads, and ranked seasons.',
    coverUrl: 'https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=900&q=80',
    heroUrl: 'https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&w=1600&q=80'
  },
  {
    id: 2,
    title: 'Void Racers',
    category: 'Racing',
    studio: 'Vector Forge',
    rating: 4.8,
    plays: 13780,
    featured: true,
    description: 'Anti-gravity racing through black-hole tunnels and orbital city circuits.',
    coverUrl: 'https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=900&q=80',
    heroUrl: 'https://images.unsplash.com/photo-1552820728-8b83bb6b773f?auto=format&fit=crop&w=1600&q=80'
  },
  {
    id: 3,
    title: 'Cyber Siege',
    category: 'Strategy',
    studio: 'HexLab',
    rating: 4.7,
    plays: 9820,
    featured: true,
    description: 'Build a neon command grid, defend nodes, and raid enemy data vaults.',
    coverUrl: 'https://images.unsplash.com/photo-1560253023-3ec5d502959f?auto=format&fit=crop&w=900&q=80',
    heroUrl: 'https://images.unsplash.com/photo-1547394765-185e1e68f34e?auto=format&fit=crop&w=1600&q=80'
  }
];

const categories = ['All', 'Shooter', 'Racing', 'Strategy', 'MOBA', 'RPG', 'Action'];
const chartData = [
  { day: 'Mon', points: 820 },
  { day: 'Tue', points: 1260 },
  { day: 'Wed', points: 980 },
  { day: 'Thu', points: 1780 },
  { day: 'Fri', points: 2140 },
  { day: 'Sat', points: 1960 },
  { day: 'Sun', points: 2680 }
];

function useApi(fetcher, fallback) {
  const [data, setData] = useState(fallback);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    fetcher()
      .then((res) => active && setData(res.data))
      .catch(() => active && setData(fallback))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, []);

  return { data, loading, setData };
}

function Shell({ children }) {
  const { user, logout, isAdmin } = useAuth();
  return (
    <div className="app-shell">
      <nav className="topbar">
        <Link to="/" className="brand">
          <span className="brand-mark"><Gamepad2 size={22} /></span>
          <span>NexusPlay</span>
        </Link>
        <div className="nav-links">
          <Link to="/games">Games</Link>
          <Link to="/leaderboard">Leaderboard</Link>
          {user && <Link to="/dashboard">Dashboard</Link>}
          {isAdmin && <Link to="/admin">Admin</Link>}
        </div>
        <div className="nav-actions">
          <button className="icon-button" title="Notifications"><Bell size={18} /></button>
          {user ? (
            <>
              <Link className="profile-chip" to="/profile"><User size={16} />{user.displayName || user.username}</Link>
              <button className="icon-button" title="Logout" onClick={logout}><LogOut size={18} /></button>
            </>
          ) : (
            <Link className="primary-button small" to="/login">Login</Link>
          )}
        </div>
      </nav>
      <main>{children}</main>
    </div>
  );
}

function Landing() {
  const { data: featured } = useApi(() => endpoints.featured(), fallbackGames);
  const { data: popular } = useApi(() => endpoints.popular(), fallbackGames);
  const hero = featured[0] || fallbackGames[0];

  return (
    <Shell>
      <section className="hero" style={{ backgroundImage: `linear-gradient(90deg, rgba(5,7,18,.94), rgba(5,7,18,.58), rgba(5,7,18,.2)), url(${hero.heroUrl})` }}>
        <div className="hero-copy">
          <div className="eyebrow"><Sparkles size={16} /> Featured Studio Drop</div>
          <h1>NexusPlay</h1>
          <p>{hero.description}</p>
          <div className="hero-actions">
            <Link to="/games" className="primary-button"><Play size={18} />Explore Games</Link>
            <Link to="/leaderboard" className="ghost-button"><Trophy size={18} />View Rankings</Link>
          </div>
        </div>
        <div className="featured-strip">
          {featured.slice(0, 3).map((game) => <GameMini key={game.id} game={game} />)}
        </div>
      </section>

      <section className="section">
        <div className="section-head">
          <h2>Popular Games</h2>
          <Link to="/games">View all</Link>
        </div>
        <div className="carousel">
          {popular.map((game) => <GameCard key={game.id} game={game} />)}
        </div>
      </section>

      <section className="stats-band">
        <Stat icon={<Users />} label="Players" value="48K+" />
        <Stat icon={<Gamepad2 />} label="Games Played" value="1.8M" />
        <Stat icon={<Medal />} label="Achievements" value="124K" />
        <Stat icon={<Zap />} label="Live Events" value="32" />
      </section>

      <Footer />
    </Shell>
  );
}

function GameMini({ game }) {
  return (
    <Link to={`/games/${game.id}`} className="mini-card">
      <img src={game.coverUrl} alt={game.title} />
      <span>{game.title}</span>
    </Link>
  );
}

function GameCard({ game }) {
  return (
    <article className="game-card">
      <img src={game.coverUrl} alt={game.title} />
      <div className="game-card-body">
        <div className="pill">{game.category}</div>
        <h3>{game.title}</h3>
        <p>{game.description}</p>
        <div className="card-meta">
          <span>{game.rating} rating</span>
          <span>{Number(game.plays || 0).toLocaleString()} plays</span>
        </div>
        <Link to={`/games/${game.id}`} className="card-button"><Play size={16} />Play Now</Link>
      </div>
    </article>
  );
}

function Stat({ icon, label, value }) {
  return (
    <div className="stat">
      <span>{icon}</span>
      <strong>{value}</strong>
      <small>{label}</small>
    </div>
  );
}

function AuthPage({ mode }) {
  const { authenticate } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: '', displayName: '', email: '', password: '' });
  const [message, setMessage] = useState('');

  const submit = async (event) => {
    event.preventDefault();
    try {
      await authenticate(mode, form);
      navigate('/dashboard');
    } catch (error) {
      setMessage(error.response?.data?.message || 'Authentication failed. Check your details and try again.');
    }
  };

  return (
    <Shell>
      <section className="auth-layout">
        <div className="auth-panel">
          <div className="eyebrow"><Lock size={16} /> Secure JWT Access</div>
          <h1>{mode === 'signup' ? 'Create your player profile' : 'Welcome back, contender'}</h1>
          <form onSubmit={submit} className="form-grid">
            {mode === 'signup' && (
              <>
                <input placeholder="Username" value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required />
                <input placeholder="Display name" value={form.displayName} onChange={(e) => setForm({ ...form, displayName: e.target.value })} />
              </>
            )}
            <input placeholder="Email" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
            <input placeholder="Password" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
            {message && <p className="form-message">{message}</p>}
            <button className="primary-button" type="submit">{mode === 'signup' ? 'Sign Up' : 'Login'}</button>
          </form>
          <div className="auth-links">
            <Link to="/forgot-password">Forgot password?</Link>
            <Link to={mode === 'signup' ? '/login' : '/signup'}>{mode === 'signup' ? 'Already have an account' : 'Create account'}</Link>
          </div>
        </div>
      </section>
    </Shell>
  );
}

function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const submit = async (event) => {
    event.preventDefault();
    const { data } = await endpoints.forgot({ email });
    setMessage(data.message);
  };
  return (
    <Shell>
      <section className="auth-layout">
        <div className="auth-panel compact">
          <h1>Reset password</h1>
          <form onSubmit={submit} className="form-grid">
            <input placeholder="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            <button className="primary-button">Send Reset Link</button>
            {message && <p className="form-message success">{message}</p>}
          </form>
        </div>
      </section>
    </Shell>
  );
}

function Dashboard() {
  const { user } = useAuth();
  const { data } = useApi(() => endpoints.dashboard(), {
    user,
    recentlyPlayed: [],
    favoriteGames: fallbackGames,
    sessions: 0,
    globalRank: 0
  });
  if (!user) return <Navigate to="/login" />;
  return (
    <Shell>
      <section className="dashboard-grid">
        <div className="welcome-panel">
          <div>
            <span className="eyebrow"><Crown size={16} /> Level {data.user?.level || 1}</span>
            <h1>Welcome, {data.user?.displayName || user.displayName || user.username}</h1>
            <p>Your arena profile is ready. Track your rank, collect badges, and jump back into recent games.</p>
          </div>
          <div className="rank-badge">#{data.globalRank || '--'}</div>
        </div>
        <StatsPanel user={data.user || user} sessions={data.sessions} />
        <section className="panel wide">
          <h2>Gaming Statistics</h2>
          <ResponsiveContainer width="100%" height={260}>
            <AreaChart data={chartData}>
              <defs>
                <linearGradient id="points" x1="0" x2="0" y1="0" y2="1">
                  <stop offset="5%" stopColor="#28f7ff" stopOpacity={0.8} />
                  <stop offset="95%" stopColor="#28f7ff" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#25324f" />
              <XAxis dataKey="day" stroke="#8fa6c8" />
              <YAxis stroke="#8fa6c8" />
              <Tooltip contentStyle={{ background: '#10182e', border: '1px solid #26375e' }} />
              <Area type="monotone" dataKey="points" stroke="#28f7ff" fill="url(#points)" />
            </AreaChart>
          </ResponsiveContainer>
        </section>
        <section className="panel">
          <h2>Recently Played</h2>
          <div className="list-stack">
            {(data.recentlyPlayed || []).map((score) => (
              <div className="list-row" key={score.id}>
                <span>{score.game.title}</span>
                <strong>{score.points} pts</strong>
              </div>
            ))}
            {!data.recentlyPlayed?.length && <p className="muted">Play a game to start your session history.</p>}
          </div>
        </section>
        <section className="panel">
          <h2>Favorite Games</h2>
          <div className="list-stack">
            {(data.favoriteGames || []).map((game) => (
              <Link className="list-row" to={`/games/${game.id}`} key={game.id}>
                <span>{game.title}</span>
                <Heart size={16} />
              </Link>
            ))}
          </div>
        </section>
        <section className="panel wide">
          <h2>Achievement Badges</h2>
          <div className="badge-grid">
            {(data.user?.achievements || []).map((badge) => (
              <div className="badge" key={badge.code}>
                <Trophy size={22} />
                <strong>{badge.name}</strong>
                <small>{badge.description}</small>
              </div>
            ))}
          </div>
        </section>
      </section>
    </Shell>
  );
}

function StatsPanel({ user, sessions }) {
  return (
    <section className="panel stat-panel">
      <Stat icon={<Trophy />} label="Total Points" value={Number(user?.totalPoints || 0).toLocaleString()} />
      <Stat icon={<Zap />} label="Sessions" value={sessions || 0} />
      <Stat icon={<Medal />} label="Badges" value={user?.achievements?.length || 0} />
    </section>
  );
}

function Games() {
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState('All');
  const { data: games, setData } = useApi(() => endpoints.games({ q: '', category: 'All' }), fallbackGames);

  useEffect(() => {
    const id = setTimeout(() => {
      endpoints.games({ q: query, category }).then(({ data }) => setData(data)).catch(() => {});
    }, 250);
    return () => clearTimeout(id);
  }, [query, category]);

  return (
    <Shell>
      <section className="section">
        <div className="page-title">
          <h1>Games Library</h1>
          <div className="search-box"><Search size={18} /><input placeholder="Search games" value={query} onChange={(e) => setQuery(e.target.value)} /></div>
        </div>
        <div className="filter-row">
          {categories.map((item) => (
            <button key={item} className={category === item ? 'filter active' : 'filter'} onClick={() => setCategory(item)}>{item}</button>
          ))}
        </div>
        <div className="game-grid">
          {games.map((game) => <GameCard key={game.id} game={game} />)}
        </div>
      </section>
    </Shell>
  );
}

function GameDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const [message, setMessage] = useState('');
  const { data: game } = useApi(() => endpoints.game(id), fallbackGames.find((item) => String(item.id) === id) || fallbackGames[0]);
  const play = async () => {
    if (!user) {
      setMessage('Login to record your session and earn points.');
      return;
    }
    await endpoints.play(id, Math.floor(300 + Math.random() * 900));
    setMessage('Session recorded. Points and achievements updated.');
  };

  return (
    <Shell>
      <section className="detail-hero" style={{ backgroundImage: `linear-gradient(90deg, rgba(4,6,17,.96), rgba(4,6,17,.54)), url(${game.heroUrl || game.coverUrl})` }}>
        <div>
          <span className="pill">{game.category}</span>
          <h1>{game.title}</h1>
          <p>{game.description}</p>
          <div className="hero-actions">
            <button className="primary-button" onClick={play}><Play size={18} />Play Now</button>
            <span className="detail-meta">{game.rating} rating · {Number(game.plays || 0).toLocaleString()} plays · {game.studio}</span>
          </div>
          {message && <p className="form-message success">{message}</p>}
        </div>
      </section>
    </Shell>
  );
}

function Leaderboard() {
  const [period, setPeriod] = useState('global');
  const { data, setData } = useApi(() => endpoints.leaderboard(period), []);

  useEffect(() => {
    endpoints.leaderboard(period).then(({ data }) => setData(data)).catch(() => {});
  }, [period]);

  useEffect(() => {
    const source = new EventSource('http://localhost:8080/api/leaderboards/stream');
    source.addEventListener('leaderboard', (event) => {
      if (period === 'global') setData(JSON.parse(event.data));
    });
    return () => source.close();
  }, [period]);

  return (
    <Shell>
      <section className="section narrow">
        <div className="page-title">
          <h1>Leaderboard</h1>
          <div className="segmented">
            {['global', 'weekly', 'monthly'].map((item) => (
              <button key={item} className={period === item ? 'active' : ''} onClick={() => setPeriod(item)}>{item}</button>
            ))}
          </div>
        </div>
        <div className="leaderboard">
          {data.map((row) => (
            <div className="leader-row" key={`${row.period}-${row.user.id}`}>
              <span className="rank">#{row.rank}</span>
              <img src={row.user.avatarUrl} alt={row.user.displayName} />
              <div>
                <strong>{row.user.displayName}</strong>
                <small>Level {row.user.level}</small>
              </div>
              <b>{Number(row.points).toLocaleString()} pts</b>
            </div>
          ))}
        </div>
      </section>
    </Shell>
  );
}

function Profile() {
  const { user, setUser } = useAuth();
  const [form, setForm] = useState({ displayName: user?.displayName || '', avatarUrl: user?.avatarUrl || '', bio: user?.bio || '' });
  if (!user) return <Navigate to="/login" />;
  const save = async (event) => {
    event.preventDefault();
    const { data } = await endpoints.updateProfile(form);
    setUser(data);
    localStorage.setItem('nexus_user', JSON.stringify(data));
  };
  return (
    <Shell>
      <section className="auth-layout">
        <div className="auth-panel profile-panel">
          <h1>Profile Management</h1>
          <form onSubmit={save} className="form-grid">
            <input value={form.displayName} onChange={(e) => setForm({ ...form, displayName: e.target.value })} placeholder="Display name" />
            <input value={form.avatarUrl} onChange={(e) => setForm({ ...form, avatarUrl: e.target.value })} placeholder="Avatar URL" />
            <textarea value={form.bio} onChange={(e) => setForm({ ...form, bio: e.target.value })} placeholder="Bio" />
            <button className="primary-button">Save Profile</button>
          </form>
        </div>
      </section>
    </Shell>
  );
}

function Admin() {
  const { isAdmin } = useAuth();
  const { data: analytics } = useApi(() => endpoints.analytics(), { users: 0, games: 0, scores: 0, totalPlays: 0, topPlayers: [] });
  const { data: users, setData: setUsers } = useApi(() => endpoints.adminUsers(), []);
  if (!isAdmin) return <Navigate to="/login" />;
  const toggleBan = async (target) => {
    const { data } = target.banned ? await endpoints.unban(target.id) : await endpoints.ban(target.id);
    setUsers(users.map((item) => (item.id === data.id ? data : item)));
  };
  return (
    <Shell>
      <section className="dashboard-grid">
        <div className="welcome-panel">
          <div>
            <span className="eyebrow"><Shield size={16} /> Admin Dashboard</span>
            <h1>Studio Command Center</h1>
            <p>Manage players, monitor platform health, and review gameplay analytics.</p>
          </div>
        </div>
        <section className="panel stat-panel">
          <Stat icon={<Users />} label="Users" value={analytics.users} />
          <Stat icon={<Gamepad2 />} label="Games" value={analytics.games} />
          <Stat icon={<BarChart3 />} label="Scores" value={analytics.scores} />
        </section>
        <section className="panel wide">
          <h2>Dashboard Charts</h2>
          <ResponsiveContainer width="100%" height={240}>
            <AreaChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#25324f" />
              <XAxis dataKey="day" stroke="#8fa6c8" />
              <YAxis stroke="#8fa6c8" />
              <Tooltip contentStyle={{ background: '#10182e', border: '1px solid #26375e' }} />
              <Area type="monotone" dataKey="points" stroke="#fb4cff" fill="#fb4cff33" />
            </AreaChart>
          </ResponsiveContainer>
        </section>
        <section className="panel wide">
          <h2>Manage Users</h2>
          <div className="table">
            {users.map((item) => (
              <div className="table-row" key={item.id}>
                <span>{item.displayName}</span>
                <span>{item.email}</span>
                <span>{item.role.replace('ROLE_', '')}</span>
                <button className="ghost-button small" onClick={() => toggleBan(item)}>{item.banned ? 'Unban' : 'Ban'}</button>
              </div>
            ))}
          </div>
        </section>
      </section>
    </Shell>
  );
}

function Footer() {
  return (
    <footer className="footer">
      <strong>NexusPlay Studio</strong>
      <span>Discord</span>
      <span>Twitch</span>
      <span>YouTube</span>
      <span>X</span>
    </footer>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/login" element={<AuthPage mode="login" />} />
      <Route path="/signup" element={<AuthPage mode="signup" />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route path="/dashboard" element={<Dashboard />} />
      <Route path="/games" element={<Games />} />
      <Route path="/games/:id" element={<GameDetails />} />
      <Route path="/leaderboard" element={<Leaderboard />} />
      <Route path="/profile" element={<Profile />} />
      <Route path="/admin" element={<Admin />} />
    </Routes>
  );
}
