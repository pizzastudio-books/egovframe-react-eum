package egovframework.eum.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 로그인 요청. 프론트 로그인 폼과 1:1로 맞물린다.
 */
public record LoginRequest(
        @NotBlank(message = "아이디를 입력해 주세요.") String username,
        @NotBlank(message = "비밀번호를 입력해 주세요.") String password) {
}
