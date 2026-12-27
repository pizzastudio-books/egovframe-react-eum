package egovframework.eum.application.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 상태별 건수. 심사 현황의 KPI 카드와
 * 상태별 분포 차트에서 사용한다.
 */
@Getter
@Setter
@NoArgsConstructor
public class StatusCount {

    private String status;
    private String statusLabel;
    private long count;
}
