import React, { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import type { AuthState } from '../types';

interface AuthContextType extends AuthState {
  login: (token: string, username: string, role: string, userId: string) => void;
  logout: () => void;
  isLoggedIn: boolean;
}

const AuthContext = createContext<AuthContextType | null>(null);

function parseJwt(token: string) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(window.atob(base64));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [auth, setAuth] = useState<AuthState>(() => {
    const token = localStorage.getItem('tt_token');
    if (token) {
      const payload = parseJwt(token);
      if (payload && payload.exp * 1000 > Date.now()) {
        return {
          token,
          username: localStorage.getItem('tt_username'),
          role: localStorage.getItem('tt_role') as AuthState['role'],
          userId: localStorage.getItem('tt_userId'),
        };
      }
    }
    return { token: null, username: null, role: null, userId: null };
  });

  const login = (token: string, username: string, role: string, userId: string) => {
    localStorage.setItem('tt_token', token);
    localStorage.setItem('tt_username', username);
    localStorage.setItem('tt_role', role);
    localStorage.setItem('tt_userId', userId);
    setAuth({ token, username, role: role as AuthState['role'], userId });
  };

  const logout = () => {
    localStorage.removeItem('tt_token');
    localStorage.removeItem('tt_username');
    localStorage.removeItem('tt_role');
    localStorage.removeItem('tt_userId');
    setAuth({ token: null, username: null, role: null, userId: null });
  };

  return (
    <AuthContext.Provider value={{ ...auth, login, logout, isLoggedIn: !!auth.token }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
