package egovframework.eum.program.web;

import egovframework.eum.common.response.ListResult;
import egovframework.eum.common.response.ResponseService;
import egovframework.eum.common.response.SingleResult;
import egovframework.eum.program.ProgramService;
import egovframework.eum.program.domain.SupportProgram;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 지원사업 조회 API. 로그인 없이 볼 수 있다(신청 전 둘러보기).
 */
@RestController
@RequestMapping("/api/v1/support-programs")
public class ProgramController {

    private final ProgramService programService;
    private final ResponseService responseService;

    public ProgramController(ProgramService programService, ResponseService responseService) {
        this.programService = programService;
        this.responseService = responseService;
    }

    @GetMapping
    public ListResult<SupportProgram> list(@RequestParam(required = false) String programType) {
        List<SupportProgram> programs = programService.findAll(programType);
        return responseService.getListResult(programs, 0, programs.size(), programs.size());
    }

    @GetMapping("/{programId}")
    public SingleResult<SupportProgram> detail(@PathVariable Long programId) {
        return responseService.getSingleResult(programService.findById(programId));
    }
}
