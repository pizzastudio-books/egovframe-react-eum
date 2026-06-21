package egovframework.eum.code.web;

import egovframework.eum.code.domain.CommonCode;
import egovframework.eum.code.mapper.CodeMapper;
import egovframework.eum.common.response.ListResult;
import egovframework.eum.common.response.ResponseService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 공통코드 조회 API. 프론트는 한 번 받아 캐시하고 폼·필터·배지에서 재사용한다(11장).
 */
@RestController
@RequestMapping("/api/v1/common-codes")
public class CodeController {

    private final CodeMapper codeMapper;
    private final ResponseService responseService;

    public CodeController(CodeMapper codeMapper, ResponseService responseService) {
        this.codeMapper = codeMapper;
        this.responseService = responseService;
    }

    /** 그룹 전체. 예: /api/v1/common-codes/PROGRAM_TYPE */
    @GetMapping("/{codeGroup}")
    public ListResult<CommonCode> byGroup(@PathVariable String codeGroup,
                                          @RequestParam(required = false) String parentCode) {
        List<CommonCode> codes = (parentCode == null || parentCode.isBlank())
                ? codeMapper.findByGroup(codeGroup)
                : codeMapper.findByParent(codeGroup, parentCode);
        return responseService.getListResult(codes, 0, codes.size(), codes.size());
    }
}
