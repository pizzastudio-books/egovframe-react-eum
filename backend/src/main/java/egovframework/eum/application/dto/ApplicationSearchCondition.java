package egovframework.eum.application.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 접수 그리드 검색 조건. 상태, 사업유형, 지역, 키워드 필터와 서버 페이징, 정렬 값을 받는다.
 * 프론트의 검색 패널 + URL 쿼리스트링과 동기화된다.
 */
@Getter
@Setter
public class ApplicationSearchCondition {

    private String status;        // 신청 상태 필터
    private String programType;   // 사업유형 필터
    private String regionCode;    // 지역 필터
    private String keyword;       // 상호명, 대표자 검색어

    private int page = 0;         // 0부터
    private int size = 20;
    private String sort = "createdAt";   // 정렬 컬럼
    private String direction = "desc";   // asc / desc

    /** MyBatis LIMIT용 오프셋 */
    public int getOffset() {
        return page * size;
    }

    /** 정렬 컬럼 화이트리스트. SQL 인젝션을 막고 허용된 컬럼만 통과시킨다. */
    public String getSafeSortColumn() {
        return switch (sort) {
            case "requestAmount" -> "request_amount";
            case "status" -> "status";
            case "bizName" -> "biz_name";
            default -> "created_at";
        };
    }

    public String getSafeDirection() {
        return "asc".equalsIgnoreCase(direction) ? "ASC" : "DESC";
    }
}
