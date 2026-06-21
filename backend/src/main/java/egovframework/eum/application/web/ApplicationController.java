package egovframework.eum.application.web;

import egovframework.eum.application.ApplicationService;
import egovframework.eum.application.dto.ApplicationCreateRequest;
import egovframework.eum.application.dto.ApplicationDetail;
import egovframework.eum.application.dto.ApplicationSearchCondition;
import egovframework.eum.application.dto.ApplicationSummary;
import egovframework.eum.application.dto.StatusCount;
import egovframework.eum.application.dto.TransitionRequest;
import egovframework.eum.common.response.CommonResult;
import egovframework.eum.common.response.ListResult;
import egovframework.eum.common.response.ResponseService;
import egovframework.eum.common.response.SingleResult;
import egovframework.eum.security.LoginUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 신청·심사 API. 신청자·심사자·관리자가 한 컨트롤러를 권한으로 나눠 쓴다.
 * 권한은 @PreAuthorize로 1차, 서비스의 워크플로 규칙으로 2차 방어한다(백엔드가 최종 방어선).
 */
@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final ResponseService responseService;

    public ApplicationController(ApplicationService applicationService, ResponseService responseService) {
        this.applicationService = applicationService;
        this.responseService = responseService;
    }

    /** 신청 생성 — 신청자 */
    @PostMapping
    @PreAuthorize("hasRole('APPLICANT')")
    public SingleResult<Map<String, Long>> create(@AuthenticationPrincipal LoginUser user,
                                                   @Valid @RequestBody ApplicationCreateRequest request) {
        Long id = applicationService.create(user, request);
        return responseService.getSingleResult(Map.of("applicationId", id));
    }

    /** 내 신청 목록 — 신청자 */
    @GetMapping("/my")
    @PreAuthorize("hasRole('APPLICANT')")
    public ListResult<ApplicationSummary> myList(@AuthenticationPrincipal LoginUser user) {
        List<ApplicationSummary> list = applicationService.findMyList(user);
        return responseService.getListResult(list, 0, list.size(), list.size());
    }

    /** 접수 목록(그리드) — 심사자·관리자 */
    @GetMapping
    @PreAuthorize("hasAnyRole('REVIEWER','MANAGER')")
    public ListResult<ApplicationSummary> search(@ModelAttribute ApplicationSearchCondition condition) {
        List<ApplicationSummary> list = applicationService.search(condition);
        long total = applicationService.countSearch(condition);
        return responseService.getListResult(list, condition.getPage(), condition.getSize(), total);
    }

    /** 심사 현황 KPI — 심사자·관리자 */
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('REVIEWER','MANAGER')")
    public ListResult<StatusCount> stats(@AuthenticationPrincipal LoginUser user) {
        List<StatusCount> stats = applicationService.stats(user);
        return responseService.getListResult(stats, 0, stats.size(), stats.size());
    }

    /** 신청 상세 — 로그인 사용자(서비스에서 권한·범위 검사) */
    @GetMapping("/{applicationId}")
    public SingleResult<ApplicationDetail> detail(@AuthenticationPrincipal LoginUser user,
                                                  @PathVariable Long applicationId) {
        return responseService.getSingleResult(applicationService.getDetail(user, applicationId));
    }

    /** 상태 전이 — 액션·역할은 서비스가 검증 */
    @PostMapping("/{applicationId}/transitions")
    public CommonResult transition(@AuthenticationPrincipal LoginUser user,
                                   @PathVariable Long applicationId,
                                   @Valid @RequestBody TransitionRequest request) {
        applicationService.transition(user, applicationId, request);
        return responseService.getSuccessResult();
    }
}
