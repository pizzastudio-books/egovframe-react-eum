package egovframework.eum.security;

/**
 * 인증된 사용자 정보. Spring Security의 Authentication principal로 들어가,
 * 컨트롤러에서 현재 로그인 사용자(누가 신청, 심사하는지)를 알 수 있게 한다.
 *
 * @param userId   사용자 PK
 * @param username 로그인 아이디
 * @param role     역할(APPLICANT/REVIEWER/MANAGER)
 * @param name     표시 이름
 */
public record LoginUser(Long userId, String username, String role, String name) {
}
