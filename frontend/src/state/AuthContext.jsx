import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { endpoints } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('nexus_user');
    return stored ? JSON.parse(stored) : null;
  });

  useEffect(() => {
    if (localStorage.getItem('nexus_token')) {
      endpoints.profile()
        .then(({ data }) => {
          setUser(data);
          localStorage.setItem('nexus_user', JSON.stringify(data));
        })
        .catch(() => logout());
    }
  }, []);

  const authenticate = async (mode, payload) => {
    const { data } = mode === 'signup' ? await endpoints.signup(payload) : await endpoints.login(payload);
    localStorage.setItem('nexus_token', data.token);
    localStorage.setItem('nexus_user', JSON.stringify(data));
    setUser(data);
    return data;
  };

  const logout = () => {
    localStorage.removeItem('nexus_token');
    localStorage.removeItem('nexus_user');
    setUser(null);
  };

  const value = useMemo(() => ({ user, setUser, authenticate, logout, isAdmin: user?.role === 'ROLE_ADMIN' }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
