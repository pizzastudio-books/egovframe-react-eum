package egovframework.eum.common.response;

import lombok.Getter;
import lombok.Setter;

/**
 * 모든 API 응답의 공통 골격. 성공 여부, 결과 코드, 메시지를 담는다.
 * eGovFrame 공공 사업에서 널리 쓰는 응답 래퍼 형태를 따른다.
 * 프론트(axios 인터셉터)는 success, code를 보고 분기한다.
 */
@Getter
@Setter
public class CommonResult {

    /** 처리 성공 여부 */
    private boolean success;

    /** 결과 코드 (0=성공, 그 외=업무, 시스템 오류 코드) */
    private int code;

    /** 사용자에게 보여 줄 메시지 */
    private String message;
}
