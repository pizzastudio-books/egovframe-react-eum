package egovframework.eum;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 이음(eum) 백엔드 진입점.
 *
 * 소상공인 지원금 신청 및 심사 시스템의 REST API 서버다. React SPA(eum-frontend)가
 * 별도로 떠서 이 서버의 /api/v1/**를 호출한다. 공식 egovframe-template-simple-backend의
 * 분리형 구조를 따른다.
 */
@SpringBootApplication
@MapperScan("egovframework.eum.**.mapper")
public class EumApplication {

    public static void main(String[] args) {
        SpringApplication.run(EumApplication.class, args);
    }
}
