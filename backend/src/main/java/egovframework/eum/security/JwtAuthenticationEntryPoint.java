package egovframework.eum.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import egovframework.eum.common.exception.ErrorCode;
import egovframework.eum.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * 인증되지 않은 요청이 보호 경로에 닿았을 때 401과 함께 일관된 오류 본문을 돌려준다.
 * 프론트 axios 인터셉터는 401을 받아 자동 로그아웃·재로그인 유도에 쓴다(8장).
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        ErrorResponse body = new ErrorResponse();
        body.setSuccess(false);
        body.setCode(ErrorCode.UNAUTHORIZED.getCode());
        body.setMessage(ErrorCode.UNAUTHORIZED.getMessage());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), body);
    }
}
