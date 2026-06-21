package egovframework.eum.common.response;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * 오류 응답. 공통 메시지에 더해 필드 단위 오류 목록을 함께 담아,
 * 프론트가 폼 필드별로 오류를 표시할 수 있게 한다.
 */
@Getter
@Setter
public class ErrorResponse extends CommonResult {

    /** 필드 단위 오류. 폼 검증 실패가 아니면 비어 있다. */
    private List<FieldErrorItem> errors = List.of();
}
