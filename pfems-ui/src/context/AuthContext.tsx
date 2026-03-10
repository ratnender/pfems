import { createContext, useContext, useReducer, useEffect, type ReactNode } from 'react';
import type { AuthResponse } from '@/types';

/* ── State ────────────────────────────────────────────────── */
interface AuthState {
  token: string | null;
  user: Omit<AuthResponse, 'token'> | null;
  profileId: number;              // default profile
}

type Action =
  | { type: 'LOGIN'; payload: AuthResponse }
  | { type: 'LOGOUT' }
  | { type: 'SET_PROFILE'; payload: number };

const _storedUser = JSON.parse(localStorage.getItem('pfems_user') || 'null');
const initial: AuthState = {
  token: localStorage.getItem('pfems_token'),
  user: _storedUser,
  profileId: Number(localStorage.getItem('pfems_profileId') || _storedUser?.profileId || '0'),
};

function reducer(state: AuthState, action: Action): AuthState {
  switch (action.type) {
    case 'LOGIN': {
      const { token, ...user } = action.payload;
      localStorage.setItem('pfems_token', token);
      localStorage.setItem('pfems_user', JSON.stringify(user));
      localStorage.setItem('pfems_profileId', String(user.profileId));
      return { ...state, token, user, profileId: user.profileId };
    }
    case 'LOGOUT':
      localStorage.removeItem('pfems_token');
      localStorage.removeItem('pfems_user');
      localStorage.removeItem('pfems_profileId');
      return { ...state, token: null, user: null, profileId: 0 };
    case 'SET_PROFILE':
      localStorage.setItem('pfems_profileId', String(action.payload));
      return { ...state, profileId: action.payload };
    default:
      return state;
  }
}

/* ── Context ──────────────────────────────────────────────── */
interface AuthCtx extends AuthState {
  login: (data: AuthResponse) => void;
  logout: () => void;
  setProfileId: (id: number) => void;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthCtx | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, dispatch] = useReducer(reducer, initial);

  const login       = (data: AuthResponse) => dispatch({ type: 'LOGIN', payload: data });
  const logout      = ()                   => dispatch({ type: 'LOGOUT' });
  const setProfileId = (id: number)        => dispatch({ type: 'SET_PROFILE', payload: id });

  const value: AuthCtx = { ...state, login, logout, setProfileId, isAuthenticated: !!state.token };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}

