package egovframework.eum.program;

import egovframework.eum.common.exception.BusinessException;
import egovframework.eum.common.exception.ErrorCode;
import egovframework.eum.program.domain.SupportProgram;
import egovframework.eum.program.mapper.ProgramMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProgramService {

    private final ProgramMapper programMapper;

    public ProgramService(ProgramMapper programMapper) {
        this.programMapper = programMapper;
    }

    public List<SupportProgram> findAll(String programType) {
        return programMapper.findAll(programType);
    }

    public SupportProgram findById(Long programId) {
        SupportProgram program = programMapper.findById(programId);
        if (program == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "지원사업을 찾을 수 없습니다.");
        }
        return program;
    }
}
