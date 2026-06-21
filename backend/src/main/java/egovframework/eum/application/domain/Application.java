package egovframework.eum.application.domain;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 신청. 한 소상공인이 한 지원사업에 낸 한 건이다.
 */
@Getter
@Setter
@NoArgsConstructor
public class Application {

    private Long applicationId;
    private Long programId;
    private Long applicantId;
    private String bizNo;
    private String bizName;
    private String ownerName;
    private String industryCode;
    private String regionCode;
    private Long requestAmount;
    private String accountNo;
    private String status;        // ApplicationStatus 이름
    private Long assigneeId;      // 배정 심사자
    private String rejectReason;  // 반려 사유 코드
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
