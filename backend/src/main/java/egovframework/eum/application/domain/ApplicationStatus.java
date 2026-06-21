package egovframework.eum.application.domain;

/**
 * 신청 상태. 워크플로의 노드다.
 * 접수 → 서류검토 → (보완요청 ↔ 보완제출) → 승인/반려 → 교부완료.
 */
public enum ApplicationStatus {
    RECEIVED("접수"),
    UNDER_REVIEW("서류검토"),
    SUPPLEMENT_REQUESTED("보완요청"),
    SUPPLEMENTED("보완제출"),
    APPROVED("승인"),
    REJECTED("반려"),
    GRANTED("교부완료");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** 종료 상태(더 이상 전이 없음) */
    public boolean isTerminal() {
        return this == REJECTED || this == GRANTED;
    }
}
