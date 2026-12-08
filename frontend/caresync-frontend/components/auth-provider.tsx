"use client";
import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { authApi, CurrentUser, LoginPayload, RegisterPayload } from "@/lib/api";

type AuthContextValue = {
  user: CurrentUser | null; loading: boolean; error: string;
  login: (payload: LoginPayload) => Promise<CurrentUser>;
  register: (payload: RegisterPayload) => Promise<CurrentUser>;
  logout: () => Promise<void>; refresh: () => Promise<void>;
};
const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<CurrentUser | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const refresh = useCallback(async () => {
    try { setUser(await authApi.me()); }
    catch { setUser(null); }
    finally { setLoading(false); }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  const login = async (payload: LoginPayload) => {
    setError("");
    const account = await authApi.login(payload);
    setUser(account);
    return account;
  };
  const register = async (payload: RegisterPayload) => {
    setError("");
    const account = await authApi.register(payload);
    setUser(account);
    return account;
  };
  const logout = async () => {
    await authApi.logout();
    setUser(null);
  };
  return <AuthContext.Provider value={{ user, loading, error, login, register, logout, refresh }}>
    {children}
  </AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error("useAuth must be used inside AuthProvider");
  return value;
}
