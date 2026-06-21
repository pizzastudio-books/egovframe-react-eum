package egovframework.eum.auth;

import egovframework.eum.auth.dto.LoginRequest;
import egovframework.eum.auth.dto.TokenResponse;
import egovframework.eum.common.exception.BusinessException;
import egovframework.eum.common.exception.ErrorCode;
import egovframework.eum.security.JwtTokenProvider;
import egovframework.eum.user.domain.User;
import egovframework.eum.user.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 로그인 처리. 아이디로 사용자를 찾아 비밀번호를 검증하고 JWT를 발급한다.
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public TokenResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.username());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        String token = tokenProvider.createAccessToken(
                user.getUserId(), user.getUsername(), user.getRole(), user.getName());
        return new TokenResponse(token, user.getUserId(), user.getName(), user.getRole());
    }
}
