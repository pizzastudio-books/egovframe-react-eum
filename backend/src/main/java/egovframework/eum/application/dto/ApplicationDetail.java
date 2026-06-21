package egovframework.eum.application.dto;

import egovframework.eum.application.domain.ApplicationHistory;
import egovframework.eum.file.domain.AttachFile;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 신청 상세. 신청자 상세 화면과 심사자 심사 화면이 함께 쓴다(10·12장).
 * 본문 정보 + 심사 이력(타임라인) + 증빙파일 + 현재 가능한 액션을 한 번에 담는다.
 */
@Getter
@Setter
@NoArgsConstructor
public class ApplicationDetail {

    private Long applicationId;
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
     * 심사자 화면은 이 목록으로 버튼 활성화를 결정한다(12장 enabled-action).
     */
    private List<String> availableActions = List.of();
}
