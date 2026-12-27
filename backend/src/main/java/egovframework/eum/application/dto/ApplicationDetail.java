package egovframework.eum.application.dto;

import egovframework.eum.application.domain.ApplicationHistory;
import egovframework.eum.file.domain.AttachFile;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 신청 상세. 신청자 상세 화면과 심사자 심사 화면에서 함께 사용한다.
 * 본문 정보, 심사 이력(타임라인), 증빙파일, 현재 가능한 액션을 함께 반환한다.
 */
@Getter
@Setter
@NoArgsConstructor
public class ApplicationDetail {

    private Long applicationId;
    private Long applicantId;
    private Long programId;
    private String programName;
    private String programType;
    private String bizNo;
    private String bizName;
    private String ownerName;
    private String industryCode;
    private String regionCode;
    private Long requestAmount;
    private String accountNo;
    private String status;
    private String statusLabel;
    private Long assigneeId;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 심사 이력(타임라인). 최신순/오래된순은 화면에서 정한다. */
    private List<ApplicationHistory> histories = List.of();

    /** 증빙 첨부파일 목록 */
    private List<AttachFile> files = List.of();

    /**
     * 현재 사용자가 지금 이 신청에 적용할 수 있는 액션 이름 목록.
     * 화면은 이 목록으로 처리 버튼을 표시한다.
     */
    private List<String> availableActions = List.of();
}
