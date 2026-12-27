package egovframework.eum.application.mapper;

import egovframework.eum.application.domain.Application;
import egovframework.eum.application.domain.ApplicationHistory;
import egovframework.eum.application.dto.ApplicationDetail;
import egovframework.eum.application.dto.ApplicationSearchCondition;
import egovframework.eum.application.dto.ApplicationSummary;
import egovframework.eum.application.dto.StatusCount;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ApplicationMapper {

    /** 신청 저장. useGeneratedKeys로 applicationId가 채워진다. */
    int insert(Application application);

    /** 신청자 본인 신청 목록 */
    List<ApplicationSummary> findMyList(@Param("applicantId") Long applicantId);

    /** 심사자 접수 목록(서버 페이징, 정렬, 필터) */
    List<ApplicationSummary> search(@Param("c") ApplicationSearchCondition condition);

    /** 검색 조건에 맞는 전체 건수(페이징 totalElements) */
    long countSearch(@Param("c") ApplicationSearchCondition condition);

    /** 상세(지원사업명 조인). 이력, 파일은 별도 조회해 합친다. */
    ApplicationDetail findDetail(@Param("applicationId") Long applicationId);

    /** 상태 전이 반영 */
    int updateStatus(@Param("applicationId") Long applicationId,
                     @Param("status") String status,
                     @Param("assigneeId") Long assigneeId,
                     @Param("rejectReason") String rejectReason);

    /** 이력 추가 */
    int insertHistory(ApplicationHistory history);

    /** 이력 목록(오래된 순) */
    List<ApplicationHistory> findHistories(@Param("applicationId") Long applicationId);

    /** 상태별 건수(KPI). assigneeId가 null이면 전체. */
    List<StatusCount> statsByStatus(@Param("assigneeId") Long assigneeId);

    /** 동일 사업, 사업자번호 중복 신청 수(중복 수급 검증) */
    long countDuplicate(@Param("programId") Long programId, @Param("bizNo") String bizNo);
}
