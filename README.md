# 이음(eum): egovframe-react-eum

『공공 SI 개발자를 위한 Spring + React』(피자스튜디오)의 예제 앱입니다. 소상공인 지원금의 신청과 심사를 처리하는 "이음"을 eGovFrame 5.0 백엔드와 React 프론트엔드로 구현했습니다.

- `frontend/`: React 18, Vite 7, react-router-dom 6 (순수 JS/JSX)
- `frontend/examples-ts/`: TypeScript 전환 샘플
- `backend/`: eGovFrame 5.0 경량환경, Spring Boot 3.5, Java 17, MyBatis, Spring Security(STATELESS, JWT)

## 준비

- JDK 17
- Node.js 20.19 이상의 20.x 또는 22.12 이상

## 실행

터미널 두 개를 열고 백엔드를 먼저 실행합니다. 데이터베이스는 H2 인메모리라 따로 설치하지 않습니다.

```bash
# 백엔드: http://localhost:8080
cd backend
./mvnw -s eum-settings.xml spring-boot:run

# 프론트엔드: http://localhost:5173
cd frontend
npm install
npm run dev
```

윈도우에서는 `./mvnw` 대신 `mvnw.cmd`를 사용합니다. API 문서는 `http://localhost:8080/swagger-ui/index.html`에서 확인합니다.

| 아이디 | 역할 |
| --- | --- |
| `kim`, `lee` | 신청자 |
| `park` | 심사자 |
| `choi` | 관리자 |

비밀번호는 모두 `Password1!`입니다.

## 검사와 시험

```bash
cd backend
./mvnw -s eum-settings.xml test

cd ../frontend
npm run lint
npm test
npm run build
```

## 책의 초판과 달라진 부분

초판에 수록된 시점의 코드는 `book-1st` 태그에 있습니다. 현재 코드에서 달라진 내용은 다음과 같습니다.

- `eum-settings.xml`의 eGovFrame 저장소 주소를 `https://maven.egovframe.go.kr/maven/`으로 수정했습니다. 이전 주소(`/maven2/`)로는 부모 POM을 받을 수 없습니다.
- 신청자는 본인 신청의 상세 정보와 첨부파일에만 접근하고, 본인 신청만 보완제출할 수 있습니다.
- 보완요청과 반려의 처리 사유가 없거나 500자를 넘으면 서버에서 거부합니다.
- 권한이 없는 요청은 500 대신 403으로, 없는 주소는 404로 응답합니다.
- 업로드 경로를 절대 경로로 처리하고, 파일당 한도를 10MB로 설정했습니다.
- springdoc-openapi를 Spring Boot 3.5와 호환되는 버전으로 올렸습니다.
- `.env.development`, `.env.production`, `eslint.config.js`를 추가했습니다.
