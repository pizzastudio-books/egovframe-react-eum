package egovframework.eum.application;

import egovframework.eum.application.domain.Application;
import egovframework.eum.application.domain.ApplicationAction;
import egovframework.eum.application.domain.ApplicationHistory;
import egovframework.eum.application.domain.ApplicationStatus;
import egovframework.eum.application.dto.ApplicationCreateRequest;
import egovframework.eum.application.dto.ApplicationDetail;
import egovframework.eum.application.dto.ApplicationSearchCondition;
import egovframework.eum.application.dto.ApplicationSummary;
import egovframework.eum.application.dto.StatusCount;
import egovframework.eum.application.dto.TransitionRequest;
import egovframework.eum.application.mapper.ApplicationMapper;
import egovframework.eum.common.exception.BusinessException;
import egovframework.eum.common.exception.ErrorCode;
import egovframework.eum.file.mapper.FileMapper;
import egovframework.eum.program.domain.SupportProgram;
import egovframework.eum.program.mapper.ProgramMapper;
import egovframework.eum.security.LoginUser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 신청, 심사 업무 로직. 신청 생성 시 한도, 중복 검증을, 상태 전이 시 워크플로 규칙과 권한을 강제한다.
 * 상태 전이 규칙은 ApplicationAction에 정의한다.
 */
@Service
public class ApplicationService {

    /** 처리 사유가 필요한 액션 */
    private static final Set<ApplicationAction> NEEDS_COMMENT =
            EnumSet.of(ApplicationAction.REQUEST_SUPPLEMENT, ApplicationAction.REJECT);

    private final ApplicationMapper applicationMapper;
    private final ProgramMapper programMapper;
    private final FileMapper fileMapper;

    public ApplicationService(ApplicationMapper applicationMapper, ProgramMapper programMapper,
                              FileMapper fileMapper) {
        this.applicationMapper = applicationMapper;
        this.programMapper = programMapper;
        this.fileMapper = fileMapper;
    }

    /** 신청 생성. 형식 검증은 DTO(@Valid)에서, 한도와 중복 같은 업무 검증은 서비스에서 처리한다. */
    @Transactional
    public Long create(LoginUser applicant, ApplicationCreateRequest req) {
        SupportProgram program = programMapper.findById(req.programId());
        if (program == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "지원사업을 찾을 수 없습니다.", "programId");
        }
        if (req.requestAmount() > program.getSupportLimit()) {
            throw new BusinessException(ErrorCode.EXCEED_SUPPORT_LIMIT,
                    "신청 금액이 지원 한도(" + program.getSupportLimit() + "원)를 초과했습니다.", "requestAmount");
        }
        if (applicationMapper.countDuplicate(req.programId(), req.bizNo()) > 0) {
            throw new BusinessException(ErrorCode.DUPLICATE_APPLICATION,
                    "이미 같은 사업에 신청 내역이 있습니다.", "bizNo");
        }
        Application application = new Application();
        application.setProgramId(req.programId());
        application.setApplicantId(applicant.userId());
        application.setBizNo(req.bizNo());
        application.setBizName(req.bizName());
        application.setOwnerName(req.ownerName());
        application.setIndustryCode(req.industryCode());
        application.setRegionCode(req.regionCode());
        application.setRequestAmount(req.requestAmount());
        application.setAccountNo(req.accountNo());
        application.setStatus(ApplicationStatus.RECEIVED.name());
        applicationMapper.insert(application);
        return application.getApplicationId();
    }

    /** 신청자 본인 신청 목록 */
    public List<ApplicationSummary> findMyList(LoginUser applicant) {
        return withLabels(applicationMapper.findMyList(applicant.userId()));
    }

    /** 심사자 접수 목록(서버 페이징). totalElements와 함께 돌려준다. */
    public List<ApplicationSummary> search(ApplicationSearchCondition condition) {
        return withLabels(applicationMapper.search(condition));
    }

    public long countSearch(ApplicationSearchCondition condition) {
        return applicationMapper.countSearch(condition);
    }

    /** 상세 조회. 신청자의 본인 신청 여부를 확인하고 이력, 파일, 가능한 액션을 함께 반환한다. */
    public ApplicationDetail getDetail(LoginUser user, Long applicationId) {
        ApplicationDetail detail = applicationMapper.findDetail(applicationId);
        if (detail == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        checkOwner(user, detail);
        detail.setStatusLabel(labelOf(detail.getStatus()));
        detail.setHistories(applicationMapper.findHistories(applicationId));
        detail.setFiles(fileMapper.findByApplication(applicationId));
        detail.setAvailableActions(availableActions(user.role(), detail.getStatus()));
        return detail;
    }

    /** 상태 전이. 액션 표로 가능 여부와 권한을 확인한다. */
    @Transactional
    public void transition(LoginUser actor, Long applicationId, TransitionRequest req) {
        ApplicationDetail current = applicationMapper.findDetail(applicationId);
        if (current == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        checkOwner(actor, current);   // 신청자는 본인 신청만 처리한다
        ApplicationAction action = ApplicationAction.from(req.action())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION));

        // 1) 현재 상태에서 가능한 전이인가
        if (!action.getFrom().name().equals(current.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION,
                    "현재 '" + labelOf(current.getStatus()) + "' 상태에서는 '" + action.getLabel() + "'을(를) 할 수 없습니다.");
        }
        // 2) 역할이 맞는가
        if (!action.getRequiredRole().equals(actor.role())) {
            throw new BusinessException(ErrorCode.FORBIDDEN,
                    "'" + action.getLabel() + "'은(는) 권한이 없습니다.");
        }

        // 보완요청과 반려에는 사유가 필요하다.
        if (NEEDS_COMMENT.contains(action) && (req.comment() == null || req.comment().isBlank())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "처리 사유를 입력해 주세요.", "comment");
        }

        // 3) 반영: START_REVIEW는 심사자를 배정한다. REJECT는 반려 사유를 남긴다.
        Long assigneeId = action == ApplicationAction.START_REVIEW ? actor.userId() : current.getAssigneeId();
        String rejectReason = action == ApplicationAction.REJECT ? req.comment() : current.getRejectReason();
        applicationMapper.updateStatus(applicationId, action.getTo().name(), assigneeId, rejectReason);

        ApplicationHistory history = new ApplicationHistory();
        history.setApplicationId(applicationId);
        history.setFromStatus(action.getFrom().name());
        history.setToStatus(action.getTo().name());
        history.setActorId(actor.userId());
        history.setComment(req.comment());
        applicationMapper.insertHistory(history);
    }

    /** 첨부파일 API에서 사용하는 접근 권한 확인. 신청자는 본인 신청에만 접근한다. */
    public void checkAccess(LoginUser user, Long applicationId) {
        ApplicationDetail detail = applicationMapper.findDetail(applicationId);
        if (detail == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        checkOwner(user, detail);
    }

    /** 상태별 건수(KPI). 모든 상태를 0으로 채운 뒤 실제 값을 덮어, 화면이 빈 칸 없이 그리게 한다. */
    public List<StatusCount> stats(LoginUser user) {
        Long scope = "REVIEWER".equals(user.role()) ? user.userId() : null;
        Map<String, Long> counts = applicationMapper.statsByStatus(scope).stream()
                .collect(Collectors.toMap(StatusCount::getStatus, StatusCount::getCount));
        List<StatusCount> result = new ArrayList<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            StatusCount sc = new StatusCount();
            sc.setStatus(status.name());
            sc.setStatusLabel(status.getLabel());
            sc.setCount(counts.getOrDefault(status.name(), 0L));
            result.add(sc);
        }
        return result;
    }

    /** 현재 상태와 역할에서 가능한 액션 이름 목록(프론트 버튼 활성화용). */
    private List<String> availableActions(String role, String status) {
        return Arrays.stream(ApplicationAction.values())
                .filter(a -> a.getFrom().name().equals(status))
                .filter(a -> a.getRequiredRole().equals(role))
                .map(Enum::name)
                .toList();
    }

    /** 신청자이면 본인 신청인지 확인한다. 심사자와 관리자는 모든 신청에 접근한다. */
    private void checkOwner(LoginUser user, ApplicationDetail detail) {
        if ("APPLICANT".equals(user.role()) && !user.userId().equals(detail.getApplicantId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    private List<ApplicationSummary> withLabels(List<ApplicationSummary> list) {
        list.forEach(s -> s.setStatusLabel(labelOf(s.getStatus())));
        return list;
    }

    private String labelOf(String status) {
        return Optional.ofNullable(status)
                .map(s -> {
                    try {
                        return ApplicationStatus.valueOf(s).getLabel();
                    } catch (IllegalArgumentException e) {
                        return s;
                    }
                })
                .orElse("");
    }
}
