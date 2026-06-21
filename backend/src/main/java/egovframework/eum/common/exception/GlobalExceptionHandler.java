package egovframework.eum.common.exception;

import egovframework.eum.common.response.ErrorResponse;
import egovframework.eum.common.response.FieldErrorItem;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 전역 예외 처리. 업무 예외·검증 실패·시스템 오류를 일관된 ErrorResponse로 변환한다.
 * 특히 검증 실패는 필드 단위 오류 목록을 채워, 프론트가 폼 필드에 매핑할 수 있게 한다(10장).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 업무 규칙 위반(자격 미달·중복 수급·잘못된 상태 전이 등) */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode ec = e.getErrorCode();
        ErrorResponse body = error(ec.getCode(), e.getMessage());
        if (e.getField() != null) {
            body.setErrors(List.of(new FieldErrorItem(e.getField(), e.getMessage())));
        }
        return ResponseEntity.status(ec.getHttpStatus()).body(body);
    }

    /** @Valid 검증 실패 — 필드별 메시지를 모아 프론트 폼에 매핑한다. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        List<FieldErrorItem> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        ErrorResponse body = error(ErrorCode.INVALID_INPUT.getCode(), "입력값을 확인해 주세요.");
        body.setErrors(fieldErrors);
        return ResponseEntity.status(ErrorCode.INVALID_INPUT.getHttpStatus()).body(body);
    }

    /** 그 밖의 예상치 못한 오류 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleEtc(Exception e) {
        ErrorResponse body = error(ErrorCode.INTERNAL_ERROR.getCode(), ErrorCode.INTERNAL_ERROR.getMessage());
        return ResponseEntity.status(ErrorCode.INTERNAL_ERROR.getHttpStatus()).body(body);
    }

    private FieldErrorItem toFieldError(FieldError fe) {
        String message = fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "올바르지 않은 값입니다.";
        return new FieldErrorItem(fe.getField(), message);
    }

    private ErrorResponse error(int code, String message) {
        ErrorResponse body = new ErrorResponse();
        body.setSuccess(false);
        body.setCode(code);
        body.setMessage(message);
        return body;
    }
}
