import { useEffect, useState } from 'react';
import { fetchMe, logout as apiLogout } from './api/placementApi';
import { toApiError } from './api/client';
import Topbar from './components/Topbar';
import { Loading } from './components/StatusMessage';
import LoginPage from './pages/LoginPage';
import MyPlacementPage from './pages/MyPlacementPage';
import PlacementHistoryPage from './pages/PlacementHistoryPage';

/** No router: the page is chosen from the logged-in user's role. */
export default function App() {
  const [user, setUser] = useState(undefined); // undefined = checking, null = logged out
  const [authError, setAuthError] = useState(null);
  const [loggedOut, setLoggedOut] = useState(false);

  useEffect(() => {
    fetchMe()
      .then((me) => {
        setUser(me);
        setAuthError(null);
        if (window.location.pathname === '/login') window.history.replaceState(null, '', '/');
      })
      .catch((err) => {
        const apiErr = toApiError(err);
        setUser(null);
        setAuthError(apiErr.status === 401 ? null : apiErr);
      });
  }, []);

  const handleLogout = async () => {
    try {
      await apiLogout();
    } catch {
      // Even if the call fails, show the login page; the session will expire on its own.
    } finally {
      window.history.replaceState(null, '', '/');
      setLoggedOut(true);
      setUser(null);
    }
  };

  if (user === undefined) return <div className="boot"><Loading text="Checking your session…" /></div>;
  if (user === null) return <LoginPage loggedOut={loggedOut} serverError={authError} />;

  const isAdmin = user.role === 'ADMIN';
  return (
    <div className="app-shell">
      <Topbar user={user} page={isAdmin ? 'Placement history' : 'My placement'} onLogout={handleLogout} />
      {isAdmin ? <PlacementHistoryPage /> : <MyPlacementPage />}
    </div>
  );
}
