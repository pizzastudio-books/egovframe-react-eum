# 이음 (eum) — egovframe-react-eum

『공공 SI 개발자를 위한 Spring + React』(피자스튜디오) 예제 앱.

소상공인 지원금 신청·심사 시스템 "이음"을 eGovFrame 5.0 백엔드와 React 프런트엔드로 구현한 예제입니다.

- `frontend/` — React 18 + Vite 5 + react-router-dom 6 (순수 JS/JSX)
- `backend/` — eGovFrame 5.0 경량환경 + Spring Boot 3.5 + Java 17 + MyBatis + Spring Security(STATELESS·JWT)

## 실행

```bash
# 프런트엔드 (frontend/.env.example 을 .env.development 로 복사 후)
cd frontend && npm install && npm run dev          # http://localhost:5173
# 백엔드 (H2 인메모리)
cd backend && ./mvnw -s eum-settings.xml spring-boot:run   # http://localhost:8080
```

테스트 계정: `kim`·`lee`(신청자) / `park`(심사자) / `choi`(관리자) — 비밀번호 `Password1!`
