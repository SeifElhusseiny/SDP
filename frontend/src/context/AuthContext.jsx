import { createContext, useContext, useEffect, useState } from "react";
import { api } from "../api/client";

const AuthContext = createContext(null);

// Holds the logged-in user for the whole app and offers login/logout.
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Ask the server who we are on first load (cookie session).
    api
      .get("/api/auth/me")
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, []);

  async function login(email, password, role = "") {
    const payload = role ? { email, password, role } : { email, password };
    const logged = await api.post("/api/auth/login", payload);
    setUser(logged);
    return logged;
  }

  async function signup(form) {
    const result = await api.post("/api/auth/signup", form);
    return result.user;
  }

  async function logout() {
    try {
      await api.post("/api/auth/logout");
    } finally {
      setUser(null);
    }
  }

  async function refreshUser() {
    try {
      setUser(await api.get("/api/auth/me"));
    } catch {
      setUser(null);
    }
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, signup, logout, refreshUser, setUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
