package egovframework.eum.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * 지원금 신청 요청. 프론트의 React Hook Form + Zod 스키마와 1:1로 맞물린다(10장).
 * 형식 검증(@Pattern·@NotBlank)은 여기서, 한도 초과·중복 수급 같은 업무 검증은 서비스에서 한다.
 */
public record ApplicationCreateRequest(

        @NotNull(message = "지원사업을 선택해 주세요.")
        Long programId,

        @NotBlank(message = "사업자등록번호를 입력해 주세요.")
        @Pattern(regexp = "\\d{3}-\\d{2}-\\d{5}", message = "사업자등록번호 형식이 올바르지 않습니다. (예: 123-45-67890)")
        String bizNo,

        @NotBlank(message = "상호명을 입력해 주세요.")
        String bizName,

        @NotBlank(message = "대표자명을 입력해 주세요.")
        String ownerName,

        @NotBlank(message = "업종을 선택해 주세요.")
        String industryCode,

        @NotBlank(message = "사업장 소재지를 선택해 주세요.")
        String regionCode,

        @NotNull(message = "신청 금액을 입력해 주세요.")
        @Positive(message = "신청 금액은 0보다 커야 합니다.")
        Long requestAmount,

        @NotBlank(message = "입금 계좌를 입력해 주세요.")
        String accountNo) {
}
