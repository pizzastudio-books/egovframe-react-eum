import { create } from 'zustand';
import { persist } from 'zustand/middleware';

// 전역 인증 상태. 토큰과 로그인 사용자를 보관하고, 새로고침해도 유지되도록 localStorage에 저장한다.
// axios 인터셉터는 이 스토어의 토큰을 요청 헤더에 추가한다.
export const useAuthStore = create(
  persist(
    (set, get) => ({
      accessToken: null,
      user: null, // { userId, name, role }

      setAuth: (accessToken, user) => set({ accessToken, user }),
      clearAuth: () => set({ accessToken: null, user: null }),

      isAuthenticated: () => !!get().accessToken,
      hasRole: (...roles) => roles.includes(get().user?.role),
    }),
    { name: 'eum-auth' },
  ),
);
