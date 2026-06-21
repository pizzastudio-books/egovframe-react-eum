package egovframework.eum.application.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 상태 전이 요청(12장). 어떤 액션을 적용할지와 코멘트(반려 사유·보완 요청 내용)를 담는다.
 *
 * @param action  ApplicationAction 이름(START_REVIEW·APPROVE·REJECT 등)
 * @param comment 처리 코멘트. 반려·보완요청 때 사용자에게 노출된다.
 */
public record TransitionRequest(
        @NotBlank(message = "처리할 작업을 지정해 주세요.") String action,
        String comment) {
}
