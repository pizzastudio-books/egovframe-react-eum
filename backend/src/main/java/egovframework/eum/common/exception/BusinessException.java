package egovframework.eum.common.exception;

import lombok.Getter;

/**
 * 업무 규칙 위반 예외. 자격 미달, 중복 수급, 잘못된 상태 전이처럼
 * "정상 흐름에서 거를 수 있는" 오류에 쓴다. GlobalExceptionHandler가 받아 응답으로 변환한다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    /** 필드 단위 오류(폼 검증 결과를 프론트 필드에 매핑할 때). 없으면 null. */
    private final String field;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMessage(), null);
    }

    public BusinessException(ErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }

    public BusinessException(ErrorCode errorCode, String message, String field) {
        super(message);
        this.errorCode = errorCode;
        this.field = field;
    }
}
