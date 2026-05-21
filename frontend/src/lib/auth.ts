import { create } from "zustand";
import { persist } from "zustand/middleware";
import type { AccountRole, LoginResponse } from "@/types/api";

interface AuthState {
  accessToken: string | null;
  account: Omit<LoginResponse, "accessToken" | "tokenType"> | null;
  isAuthenticated: boolean;
  login: (payload: LoginResponse) => void;
  logout: () => void;
  hasRole: (...roles: AccountRole[]) => boolean;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      accessToken: null,
      account: null,
      isAuthenticated: false,
      login: (payload) => {
        const { accessToken, tokenType: _t, ...account } = payload;
        set({ accessToken, account, isAuthenticated: true });
      },
      logout: () => set({ accessToken: null, account: null, isAuthenticated: false }),
      hasRole: (...roles) => {
        const role = get().account?.roleCd;
        return role ? roles.includes(role) : false;
      },
    }),
    { name: "rms-auth" },
  ),
);
