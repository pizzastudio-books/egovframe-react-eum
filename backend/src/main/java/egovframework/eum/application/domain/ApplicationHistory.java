package egovframework.eum.application.domain;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 심사 이력. 상태 전이 한 번이 한 행이다. 신청자 타임라인과 심사자 이력 탭이 이 데이터를 읽는다.
 */
@Getter
@Setter
@NoArgsConstructor
public class ApplicationHistory {

    private Long historyId;
    private Long applicationId;
    private String fromStatus;
    private String toStatus;
    private Long actorId;
    private String comment;
    private LocalDateTime createdAt;
}
