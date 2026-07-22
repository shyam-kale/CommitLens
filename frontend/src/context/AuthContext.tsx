import { createContext, useCallback, useMemo, useState, type ReactNode } from "react";
import { authApi, type LoginPayload, type RegisterPayload } from "@/api/auth";
import type { UserSummary } from "@/types";

interface AuthContextValue {
  user: UserSummary | null;
  isAuthenticated: boolean;
  login: (payload: LoginPayload) => Promise<void>;
  register: (payload: RegisterPayload) => Promise<void>;
  logout: () => void;
}

// eslint-disable-next-line react-refresh/only-export-components
export const AuthContext = createContext<AuthContextValue | undefined>(undefined);

function loadStoredUser(): UserSummary | null {
  const raw = localStorage.getItem("commitlens_user");
  if (!raw) return null;
  try {
    return JSON.parse(raw) as UserSummary;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserSummary | null>(loadStoredUser());

  const persist = useCallback((token: string, userSummary: UserSummary) => {
    localStorage.setItem("commitlens_token", token);
    localStorage.setItem("commitlens_user", JSON.stringify(userSummary));
    setUser(userSummary);
  }, []);

  const login = useCallback(
    async (payload: LoginPayload) => {
      const response = await authApi.login(payload);
      persist(response.accessToken, response.user);
    },
    [persist]
  );

  const register = useCallback(
    async (payload: RegisterPayload) => {
      const response = await authApi.register(payload);
      persist(response.accessToken, response.user);
    },
    [persist]
  );

  const logout = useCallback(() => {
    localStorage.removeItem("commitlens_token");
    localStorage.removeItem("commitlens_user");
    setUser(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ user, isAuthenticated: user !== null, login, register, logout }),
    [user, login, register, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
