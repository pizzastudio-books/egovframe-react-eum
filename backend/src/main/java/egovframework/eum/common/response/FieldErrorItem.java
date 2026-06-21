package egovframework.eum.common.response;

/**
 * 필드 단위 오류. 프론트(React Hook Form)가 폼 필드에 1:1로 매핑한다.
 *
 * @param field   오류가 난 입력 필드 이름(폼 스키마 키와 일치)
 * @param message 사용자에게 보여 줄 오류 메시지
 */
public record FieldErrorItem(String field, String message) {
}
