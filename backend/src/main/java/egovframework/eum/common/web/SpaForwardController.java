package egovframework.eum.common.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 단일 JAR 배포 시 SPA 라우팅 폴백.
 *
 * React 빌드 결과물(index.html)을 Spring Boot 정적 리소스로 함께 배포하면,
 * 사용자가 /review 같은 클라이언트 라우트를 새로고침할 때 서버에는 그 경로의 정적 파일이 없어
 * 404가 발생한다. 이 컨트롤러에서 SPA 경로 요청을 index.html로 포워딩하면 React Router가 화면을 표시한다.
 *
 * REST API(/api/**), 정적 자원(.확장자), Swagger, H2 콘솔은 여기서 다루지 않고 원래대로 처리된다.
 * 새 최상위 라우트가 늘면 목록에 추가한다(차세대 라우트가 많아지면 정규식 폴백으로 확장).
 */
@Controller
public class SpaForwardController {

    @GetMapping({
            "/login", "/programs", "/apply", "/my",
            "/review", "/dashboard", "/applications/**",
    })
    public String forwardToSpa() {
        return "forward:/index.html";
    }
}
