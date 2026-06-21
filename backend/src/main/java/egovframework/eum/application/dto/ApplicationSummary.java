package egovframework.eum.application.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 목록 한 줄. 신청자의 "내 신청 목록"과 심사자의 접수 그리드(9장)가 공유한다.
 * 상세 전체가 아니라 목록에 필요한 컬럼만 담는다.
 */
@Getter
@Setter
@NoArgsConstructor
public class ApplicationSummary {

    private Long applicationId;
    private Long programId;
    private String programName;
    private String programType;
    private String bizName;
    private String ownerName;
    private String industryCode;
    private String regionCode;
    private Long requestAmount;
    private String status;
    private String statusLabel;
    private LocalDateTime createdAt;
}
