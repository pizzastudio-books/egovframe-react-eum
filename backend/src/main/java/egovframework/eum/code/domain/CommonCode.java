package egovframework.eum.code.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 공통코드. 사업유형·신청상태·행정구역·반려사유·업종을 한 테이블로 관리한다.
 * 행정구역은 parentCode로 시도→시군구 계층을 표현한다(11장 의존 셀렉트).
 */
@Getter
@Setter
@NoArgsConstructor
public class CommonCode {

    private String codeGroup;
    private String code;
    private String codeName;
    private String parentCode;
    private int sortOrder;
    private String useYn;
}
