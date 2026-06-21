package egovframework.eum.auth.dto;

/**
 * 로그인 성공 응답. 액세스 토큰과 함께, 프론트가 화면을 그리는 데 필요한 최소 사용자 정보를 담는다.
 *
 * @param accessToken JWT 액세스 토큰
 * @param userId      사용자 PK
 * @param name        표시 이름
 * @param role        역할(APPLICANT/REVIEWER/MANAGER) — 프론트 권한별 메뉴 분기에 쓴다
 */
public record TokenResponse(String accessToken, Long userId, String name, String role) {
}
