import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  useSyncExternalStore,
  type ReactNode,
} from "react";
import { config } from "../config/env";
import { endpoints } from "../config/endpoints";
import {
  api,
  clearAccessToken,
  hasAccessToken,
  setAccessToken,
  subscribeToSession,
} from "../services/api";
import type { AuthResponse, Role, User } from "../types/api";

interface AuthState {
  /** The logged-in user, or null. */
  user: User | null;
  /** True while the user is loaded after a page refresh. */
  loading: boolean;
  signedIn: boolean;
  hasRole: (...roles: Role[]) => boolean;
  login: (email: string, password: string) => Promise<User>;
  /** Stores the session returned by /register or /login. */
  startSession: (auth: AuthResponse) => User;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const signedIn = useSyncExternalStore(subscribeToSession, hasAccessToken);
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(signedIn && config.mode === "api");

  // After a refresh the token is still in sessionStorage: load the user it belongs to.
  useEffect(() => {
    if (!signedIn || config.mode !== "api") {
      setUser(null);
      setLoading(false);
      return;
    }
    if (user) return;
    let cancelled = false;
    setLoading(true);
    api
      .get<User>(endpoints.auth.me)
      .then((res) => !cancelled && setUser(res.data))
      .catch(() => !cancelled && clearAccessToken())
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [signedIn, user]);

  const startSession = useCallback((auth: AuthResponse) => {
    setUser(auth.user);
    setAccessToken(auth.token);
    return auth.user;
  }, []);

  const login = useCallback(
    async (email: string, password: string) => {
      const res = await api.post<AuthResponse>(endpoints.auth.login, { email, password });
      return startSession(res.data);
    },
    [startSession],
  );

  const logout = useCallback(() => {
    clearAccessToken();
    setUser(null);
  }, []);

  const value = useMemo<AuthState>(
    () => ({
      user,
      loading,
      signedIn: signedIn && !!user,
      hasRole: (...roles) => !!user && roles.includes(user.role),
      login,
      startSession,
      logout,
    }),
    [user, loading, signedIn, login, startSession, logout],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside <AuthProvider>");
  return ctx;
}
