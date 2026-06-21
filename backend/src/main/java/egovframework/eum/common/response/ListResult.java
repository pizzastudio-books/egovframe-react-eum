package egovframework.eum.common.response;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * 목록 데이터 응답. 신청 목록·접수 그리드처럼 페이징된 리스트를 돌려줄 때 쓴다.
 * 프론트의 데이터 그리드(서버 페이징)와 1:1로 맞물린다.
 */
@Getter
@Setter
public class ListResult<T> extends CommonResult {

    /** 현재 페이지의 데이터 목록 */
    private List<T> data;

    /** 현재 페이지 번호(0부터) */
    private int page;

    /** 페이지 크기 */
    private int size;

    /** 전체 건수 */
    private long totalElements;

    /** 전체 페이지 수 */
    private int totalPages;
}
