package egovframework.eum.user.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 사용자. 신청자(APPLICANT), 심사자(REVIEWER), 부서 관리자(MANAGER) 세 역할을 role로 구분한다.
 */
@Getter
@Setter
@NoArgsConstructor
public class User {

    private Long userId;
    private String username;
    private String password;   // BCrypt 해시
    private String name;
    private String role;       // APPLICANT / REVIEWER / MANAGER
    private String bizNo;      // 신청자 사업자번호
    private String deptName;   // 심사자 소속 부서
}
