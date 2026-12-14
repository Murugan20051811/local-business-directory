import { useCallback, useEffect, useMemo, useState } from "react";
import { AuthContext } from "./auth-context";
import { login } from "../services/authApi";
import { setUnauthorizedHandler } from "../services/api";
import { clearAuth, loadAuth, saveAuth } from "../services/authStorage";

export default function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => loadAuth());

   const signIn = useCallback(async (email, password) => {
    const { token, user } = await login(email, password);
    saveAuth({ token, user });
    setAuth({ token, user });
    return user;
  }, []);

  const signOut = useCallback(() => {
    clearAuth();
    setAuth(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(signOut);
    return () => setUnauthorizedHandler(null);
  }, [signOut]);

  const value = useMemo(
    () => ({
      user: auth?.user ?? null,
      isLoggedIn: Boolean(auth?.token),
      signIn,
      signOut,
    }),
    [auth, signIn, signOut]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
