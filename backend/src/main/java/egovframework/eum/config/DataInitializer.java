package egovframework.eum.config;

import egovframework.eum.user.domain.User;
import egovframework.eum.user.mapper.UserMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 시드 초기화. data.sql이 채우지 못하는 두 가지를 채운다.
 *   1) 사용자 — 비밀번호를 BCrypt로 암호화해 넣어야 하므로 코드에서 처리한다.
 *   2) 대량 신청 더미 — 그리드 페이징(9장) 시연을 위해 수백 건을 생성한다.
 * 이미 사용자가 있으면(재기동) 건너뛴다.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder,
                           JdbcTemplate jdbcTemplate) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        if (userMapper.count() > 0) {
            return;
        }
        seedUsers();
        seedBulkApplications();
    }

    /** 신청자 2명·심사자 1명·관리자 1명. 비밀번호는 모두 'Password1!'. */
    private void seedUsers() {
        String pw = passwordEncoder.encode("Password1!");
        List<User> users = List.of(
                user(1L, "kim", pw, "김소상", "APPLICANT", "123-45-67890", null),
                user(2L, "lee", pw, "이상점", "APPLICANT", "222-33-44455", null),
                user(3L, "park", pw, "박심사", "REVIEWER", null, "소상공인지원과"),
                user(4L, "choi", pw, "최관리", "MANAGER", null, "소상공인지원과"));
        users.forEach(userMapper::insert);
    }

    private User user(Long id, String username, String pw, String name, String role,
                      String bizNo, String dept) {
        User u = new User();
        u.setUserId(id);
        u.setUsername(username);
        u.setPassword(pw);
        u.setName(name);
        u.setRole(role);
        u.setBizNo(bizNo);
        u.setDeptName(dept);
        return u;
    }

    /** 그리드 페이징 시연용 더미 신청 300건(고정 ID 1~6 다음부터). 결정적 분포로 생성한다. */
    private void seedBulkApplications() {
        String[] industries = {"FOOD", "RETAIL", "SERVICE", "MANUFACTURE"};
        String[] regions = {"11680", "11110", "41135", "41115"};
        String[] statuses = {"RECEIVED", "RECEIVED", "UNDER_REVIEW", "SUPPLEMENT_REQUESTED",
                "APPROVED", "GRANTED"};
        for (int i = 0; i < 300; i++) {
            long programId = (i % 2) + 1;
            long applicantId = (i % 2) + 1;
            String industry = industries[i % industries.length];
            String region = regions[i % regions.length];
            String status = statuses[i % statuses.length];
            long amount = 2_000_000L + (i % 18) * 1_000_000L;
            String bizName = "더미상점-" + String.format("%03d", i);
            LocalDateTime created = LocalDateTime.of(2026, 5, 1, 9, 0).plusMinutes(i * 7L);
            jdbcTemplate.update(
                    "INSERT INTO application (program_id, applicant_id, biz_no, biz_name, owner_name, "
                            + "industry_code, region_code, request_amount, account_no, status, assignee_id, created_at) "
                            + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                    programId, applicantId, "999-99-" + String.format("%05d", i), bizName, "대표" + i,
                    industry, region, amount, "100-200-" + String.format("%06d", i), status, 3L, created);
        }
    }
}
