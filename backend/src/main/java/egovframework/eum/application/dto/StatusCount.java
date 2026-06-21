package egovframework.eum.application.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 상태별 건수. 심사자 메인의 KPI 카드(금일 접수·심사중·승인·반려·교부)와
 * 접수 추이 차트(9장)가 읽는다.
 */
@Getter
@Setter
@NoArgsConstructor
public class StatusCount {

    private String status;
    private String statusLabel;
    private long count;
}
