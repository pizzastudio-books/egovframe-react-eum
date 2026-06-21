package egovframework.eum.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

/**
 * JWT 발급·검증. STATELESS 환경에서 로그인 상태를 토큰에 담아 주고받는다(8장).
 * 서버는 세션을 두지 않고, 매 요청의 토큰으로 사용자를 식별한다.
 */
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long accessTokenValiditySeconds;

    public JwtTokenProvider(
            @Value("${eum.jwt.secret}") String secret,
            @Value("${eum.jwt.access-token-validity-seconds}") long accessTokenValiditySeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValiditySeconds = accessTokenValiditySeconds;
    }

    /** 액세스 토큰 발급. subject=username, 클레임에 userId·role·name. */
    public String createAccessToken(Long userId, String username, String role, String name) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenValiditySeconds * 1000);
        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .claim("role", role)
                .claim("name", name)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /** 토큰 검증. 유효하면 true. */
    public boolean validateToken(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** 토큰에서 Spring Security Authentication 생성. */
    public Authentication getAuthentication(String token) {
        Claims claims = parse(token);
        Long userId = claims.get("userId", Long.class);
        String role = claims.get("role", String.class);
        String name = claims.get("name", String.class);
        LoginUser principal = new LoginUser(userId, claims.getSubject(), role, name);
        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
        return new UsernamePasswordAuthenticationToken(principal, token, authorities);
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
