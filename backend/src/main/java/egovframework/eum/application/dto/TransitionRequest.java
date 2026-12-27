package egovframework.eum.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 상태 전이 요청. 적용할 액션과 코멘트(반려 사유, 보완요청 내용)를 받는다.
 *
 * @param action  ApplicationAction 이름(START_REVIEW, APPROVE, REJECT 등)
 * @param comment 처리 코멘트. 반려, 보완요청 때 사용자에게 노출된다.
 */
public record TransitionRequest(
        @NotBlank(message = "처리할 작업을 지정해 주세요.") String action,
        @Size(max = 500, message = "처리 사유는 500자 이내로 입력해 주세요.") String comment) {
}
