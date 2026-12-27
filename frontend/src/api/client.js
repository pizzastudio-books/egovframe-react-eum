import axios from 'axios';
import { useAuthStore } from '@/store/authStore';

// 이음 axios 클라이언트. 인터셉터로
// 토큰 첨부와 공통 에러 처리를 한 파일에서 관리한다.
// (공식 simple-react는 fetch 래퍼 egovFetch.js를 사용한다.)
export const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
});

// 요청 인터셉터: 인증 토큰을 Authorization 헤더에 자동으로 추가한다.
client.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 응답 인터셉터: 성공이면 CommonResult 본문을 그대로 돌려주고,
// 실패하면 서버의 code, message, 필드 오류를 공통 형식의 에러로 변환한다.
client.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const res = error.response;
    // 401: 인증 만료, 미인증 → 로그아웃 처리. 화면 전환은 라우터 가드에서 처리한다.
    if (res?.status === 401) {
      useAuthStore.getState().clearAuth();
    }
    const body = res?.data ?? {};
    return Promise.reject({
      code: body.code ?? -1,
      message: body.message ?? '요청 처리 중 오류가 발생했습니다.',
      fieldErrors: body.errors ?? [], // [{ field, message }], 폼 필드 매핑용
      status: res?.status,
    });
  },
);
