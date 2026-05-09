import React, { createContext, useContext, useMemo, useState } from 'react';
import { api } from '../api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('elp_user');
    return raw ? JSON.parse(raw) : null;
  });

  async function login(credentials) {
    const response = await api.login(credentials);
    localStorage.setItem('elp_user', JSON.stringify(response));
    setUser(response);
  }

  async function signup(payload) {
    const response = await api.signup(payload);
    localStorage.setItem('elp_user', JSON.stringify(response));
    setUser(response);
  }

  function logout() {
    localStorage.removeItem('elp_user');
    setUser(null);
  }

  const value = useMemo(() => ({ user, login, signup, logout }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
