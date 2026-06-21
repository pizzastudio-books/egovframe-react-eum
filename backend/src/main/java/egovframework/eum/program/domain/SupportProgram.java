package egovframework.eum.program.domain;

import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 지원사업. 신청자가 고르는 대상이다(예: 경영안정자금, 재난·위기 지원금).
 */
@Getter
@Setter
@NoArgsConstructor
public class SupportProgram {

    private Long programId;
    private String programName;
    private String programType;
    private String regionCode;
    private Long supportLimit;     // 지원 한도(원)
    private LocalDate applyStart;
    private LocalDate applyEnd;
    private String status;         // OPEN / CLOSED
    private String description;
}
