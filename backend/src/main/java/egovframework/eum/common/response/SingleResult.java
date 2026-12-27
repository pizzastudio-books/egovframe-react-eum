package egovframework.eum.common.response;

import lombok.Getter;
import lombok.Setter;

/**
 * 단건 데이터 응답. 신청 상세, 로그인 결과처럼 객체 하나를 돌려줄 때 쓴다.
 */
@Getter
@Setter
public class SingleResult<T> extends CommonResult {

    /** 응답 본문 데이터 */
    private T data;
}
