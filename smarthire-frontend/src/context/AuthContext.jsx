import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import authService from '../services/authService';
import { TOKEN_STORAGE_KEY, USER_STORAGE_KEY } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem(TOKEN_STORAGE_KEY));
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem(USER_STORAGE_KEY);
    try {
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });
  const [loading, setLoading] = useState(Boolean(localStorage.getItem(TOKEN_STORAGE_KEY)));

  const persistSession = useCallback((authData) => {
    localStorage.setItem(TOKEN_STORAGE_KEY, authData.accessToken);
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(authData.user));
    setToken(authData.accessToken);
    setUser(authData.user);
  }, []);

  const clearSession = useCallback(() => {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
    localStorage.removeItem(USER_STORAGE_KEY);
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    const handleUnauthorized = () => clearSession();
    window.addEventListener('smarthire:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('smarthire:unauthorized', handleUnauthorized);
  }, [clearSession]);

  useEffect(() => {
    let active = true;
    async function verifySession() {
      if (!token) {
        setLoading(false);
        return;
      }
      try {
        const currentUser = await authService.getCurrentUser();
        if (active) {
          localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(currentUser));
          setUser(currentUser);
        }
      } catch {
        if (active) {
          clearSession();
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }
    verifySession();
    return () => {
      active = false;
    };
  }, [token, clearSession]);

  const login = useCallback(
    async (credentials) => {
      const authData = await authService.login(credentials);
      persistSession(authData);
      return authData.user;
    },
    [persistSession]
  );

  const registerCandidate = useCallback(
    async (payload) => {
      const authData = await authService.registerCandidate(payload);
      persistSession(authData);
      return authData.user;
    },
    [persistSession]
  );

  const registerRecruiter = useCallback(
    async (payload) => {
      const authData = await authService.registerRecruiter(payload);
      persistSession(authData);
      return authData.user;
    },
    [persistSession]
  );

  const logout = useCallback(async () => {
    try {
      if (token) {
        await authService.logout();
      }
    } catch {
      // Stateless logout always succeeds locally even if token already expired
    } finally {
      clearSession();
    }
  }, [token, clearSession]);

  const value = useMemo(
    () => ({
      token,
      user,
      role: user?.role || null,
      isAuthenticated: Boolean(token && user),
      loading,
      login,
      registerCandidate,
      registerRecruiter,
      logout,
    }),
    [token, user, loading, login, registerCandidate, registerRecruiter, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside an AuthProvider');
  }
  return ctx;
}
