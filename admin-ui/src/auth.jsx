import { createContext, useContext, useEffect, useState } from 'react';
import { api } from './api.js';

const AuthContext = createContext(null);

// Only staff may use this app.
export const STAFF_ROLES = ['ADMIN', 'LIBRARIAN'];

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [checking, setChecking] = useState(true);

  // Restore an existing session (JSESSIONID cookie) on page load.
  useEffect(() => {
    api.me()
      .then((u) => setUser(STAFF_ROLES.includes(u?.role) ? u : null))
      .catch(() => setUser(null))
      .finally(() => setChecking(false));
  }, []);

  async function login(email, password) {
    const u = await api.login(email, password);
    if (!STAFF_ROLES.includes(u.role)) {
      await api.logout().catch(() => {});
      throw new Error('This account is a member account. Only admins and librarians can sign in here.');
    }
    setUser(u);
  }

  async function logout() {
    await api.logout().catch(() => {});
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{
      user, checking, login, logout,
      isAdmin: user?.role === 'ADMIN',
      // The library a librarian is limited to (undefined = admin, sees everything;
      // -1 = librarian with no library yet, sees nothing).
      scope: user?.role === 'ADMIN' ? undefined : (user?.libraryId ?? -1),
    }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
