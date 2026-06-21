package egovframework.eum.auth.web;

import egovframework.eum.auth.AuthService;
import egovframework.eum.auth.dto.LoginRequest;
import egovframework.eum.auth.dto.TokenResponse;
import egovframework.eum.common.response.ResponseService;
import egovframework.eum.common.response.SingleResult;
import egovframework.eum.security.LoginUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 인증 API. 로그인과 "내 정보 조회"를 제공한다.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final ResponseService responseService;

    public AuthController(AuthService authService, ResponseService responseService) {
        this.authService = authService;
        this.responseService = responseService;
    }

    @PostMapping("/login")
    public SingleResult<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return responseService.getSingleResult(authService.login(request));
    }

    /** 토큰으로 식별된 현재 로그인 사용자. 프론트 새로고침 시 인증 복원에 쓴다. */
    @GetMapping("/me")
    public SingleResult<LoginUser> me(@AuthenticationPrincipal LoginUser loginUser) {
        return responseService.getSingleResult(loginUser);
    }
}
