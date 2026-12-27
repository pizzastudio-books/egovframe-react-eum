package egovframework.eum.application.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * 상태 전이 액션. 각 액션에 "어느 상태에서 어느 상태로,
 * 누가" 전이할 수 있는지 정의한다. 서비스는 이 정의로 전이 가능 여부를 확인한다.
 */
public enum ApplicationAction {

    START_REVIEW("서류검토 시작", ApplicationStatus.RECEIVED, ApplicationStatus.UNDER_REVIEW, "REVIEWER"),
    REQUEST_SUPPLEMENT("보완요청", ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SUPPLEMENT_REQUESTED, "REVIEWER"),
    SUBMIT_SUPPLEMENT("보완제출", ApplicationStatus.SUPPLEMENT_REQUESTED, ApplicationStatus.SUPPLEMENTED, "APPLICANT"),
    RESUME_REVIEW("검토 재개", ApplicationStatus.SUPPLEMENTED, ApplicationStatus.UNDER_REVIEW, "REVIEWER"),
    APPROVE("승인", ApplicationStatus.UNDER_REVIEW, ApplicationStatus.APPROVED, "REVIEWER"),
    REJECT("반려", ApplicationStatus.UNDER_REVIEW, ApplicationStatus.REJECTED, "REVIEWER"),
    GRANT("교부", ApplicationStatus.APPROVED, ApplicationStatus.GRANTED, "MANAGER");

    private final String label;
    private final ApplicationStatus from;
    private final ApplicationStatus to;
    private final String requiredRole;

    ApplicationAction(String label, ApplicationStatus from, ApplicationStatus to, String requiredRole) {
        this.label = label;
        this.from = from;
        this.to = to;
        this.requiredRole = requiredRole;
    }

    public String getLabel() {
        return label;
    }

    public ApplicationStatus getFrom() {
        return from;
    }

    public ApplicationStatus getTo() {
        return to;
    }

    public String getRequiredRole() {
        return requiredRole;
    }

    /** 이름으로 액션을 찾는다(없으면 비어 있음). */
    public static Optional<ApplicationAction> from(String name) {
        return Arrays.stream(values())
                .filter(a -> a.name().equals(name))
                .findFirst();
    }
}
