package egovframework.eum.common.response;

import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 응답 래퍼 생성 도우미. 컨트롤러는 데이터만 넘기고, 일관된 래핑은 이 서비스가 맡는다.
 */
@Service
public class ResponseService {

    /** 단건 성공 응답 */
    public <T> SingleResult<T> getSingleResult(T data) {
        SingleResult<T> result = new SingleResult<>();
        result.setData(data);
        setSuccess(result);
        return result;
    }

    /** 목록(페이징) 성공 응답 */
    public <T> ListResult<T> getListResult(List<T> list, int page, int size, long totalElements) {
        ListResult<T> result = new ListResult<>();
        result.setData(list);
        result.setPage(page);
        result.setSize(size);
        result.setTotalElements(totalElements);
        result.setTotalPages(size > 0 ? (int) Math.ceil((double) totalElements / size) : 0);
        setSuccess(result);
        return result;
    }

    /** 데이터 없는 성공 응답(삭제, 상태 전이 등) */
    public CommonResult getSuccessResult() {
        CommonResult result = new CommonResult();
        setSuccess(result);
        return result;
    }

    /** 실패 응답 */
    public CommonResult getFailResult(int code, String message) {
        CommonResult result = new CommonResult();
        result.setSuccess(false);
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    private void setSuccess(CommonResult result) {
        result.setSuccess(true);
        result.setCode(0);
        result.setMessage("정상 처리되었습니다.");
    }
}
