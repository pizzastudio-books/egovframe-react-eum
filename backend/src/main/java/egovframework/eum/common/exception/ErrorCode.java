package egovframework.eum.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 업무, 시스템 오류 코드. 프론트는 code로 분기하고, message를 사용자에게 노출한다.
 */
@Getter
public enum ErrorCode {

    // 공통
    INVALID_INPUT(400, HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    UNAUTHORIZED(401, HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
    FORBIDDEN(403, HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    NOT_FOUND(404, HttpStatus.NOT_FOUND, "대상을 찾을 수 없습니다."),
    INTERNAL_ERROR(500, HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),

    // 인증
    LOGIN_FAILED(1001, HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."),
    TOKEN_EXPIRED(1002, HttpStatus.UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요."),

    // 신청 업무
    APPLICATION_NOT_FOUND(2001, HttpStatus.NOT_FOUND, "신청 건을 찾을 수 없습니다."),
    INVALID_STATUS_TRANSITION(2002, HttpStatus.BAD_REQUEST, "현재 상태에서는 처리할 수 없는 작업입니다."),
    EXCEED_SUPPORT_LIMIT(2003, HttpStatus.BAD_REQUEST, "신청 금액이 지원 한도를 초과했습니다."),
    DUPLICATE_APPLICATION(2004, HttpStatus.BAD_REQUEST, "이미 같은 사업에 중복 수급 신청이 있습니다."),
    NOT_ASSIGNED_REVIEWER(2005, HttpStatus.FORBIDDEN, "배정된 심사 건이 아닙니다."),

    // 파일
    FILE_UPLOAD_FAILED(3001, HttpStatus.INTERNAL_SERVER_ERROR, "파일 업로드에 실패했습니다."),
    FILE_NOT_FOUND(3002, HttpStatus.NOT_FOUND, "파일을 찾을 수 없습니다."),
    INVALID_FILE_TYPE(3003, HttpStatus.BAD_REQUEST, "허용되지 않는 파일 형식입니다.");

    private final int code;
    private final HttpStatus httpStatus;
    private final String message;

    ErrorCode(int code, HttpStatus httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
