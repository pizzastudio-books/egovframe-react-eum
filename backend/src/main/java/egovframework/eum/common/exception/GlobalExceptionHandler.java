package egovframework.eum.common.exception;

import egovframework.eum.common.response.ErrorResponse;
import egovframework.eum.common.response.FieldErrorItem;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 전역 예외 처리. 업무 예외, 검증 실패, 시스템 오류를 일관된 ErrorResponse로 변환한다.
 * 검증에 실패하면 필드 단위 오류 목록을 반환해 프론트에서 폼 필드에 매핑한다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 업무 규칙 위반(자격 미달, 중복 수급, 잘못된 상태 전이 등) */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode ec = e.getErrorCode();
        ErrorResponse body = error(ec.getCode(), e.getMessage());
        if (e.getField() != null) {
            body.setErrors(List.of(new FieldErrorItem(e.getField(), e.getMessage())));
        }
        return ResponseEntity.status(ec.getHttpStatus()).body(body);
    }

    /** @Valid 검증 실패: 필드별 메시지를 모아 프론트 폼에 매핑한다. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        List<FieldErrorItem> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        ErrorResponse body = error(ErrorCode.INVALID_INPUT.getCode(), "입력값을 확인해 주세요.");
        body.setErrors(fieldErrors);
        return ResponseEntity.status(ErrorCode.INVALID_INPUT.getHttpStatus()).body(body);
    }

    /** @PreAuthorize에서 거부된 요청 */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException e) {
        return respond(ErrorCode.FORBIDDEN, ErrorCode.FORBIDDEN.getMessage());
    }

    /** spring.servlet.multipart 한도를 넘은 업로드. 컨트롤러에 도달하기 전에 발생한다. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleUploadSize(MaxUploadSizeExceededException e) {
        return respond(ErrorCode.INVALID_FILE_TYPE, "파일 용량은 10MB 이하여야 합니다.");
    }

    /** 매핑되지 않은 주소 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException e) {
        return respond(ErrorCode.NOT_FOUND, ErrorCode.NOT_FOUND.getMessage());
    }

    /** 그 밖의 예상치 못한 오류. 원인은 서버 로그에만 남긴다. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleEtc(Exception e) {
        log.error("처리하지 못한 예외", e);
        return respond(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getMessage());
    }

    private ResponseEntity<ErrorResponse> respond(ErrorCode ec, String message) {
        return ResponseEntity.status(ec.getHttpStatus()).body(error(ec.getCode(), message));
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
