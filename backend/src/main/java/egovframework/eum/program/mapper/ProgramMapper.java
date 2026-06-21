package egovframework.eum.program.mapper;

import egovframework.eum.program.domain.SupportProgram;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProgramMapper {

    List<SupportProgram> findAll(@Param("programType") String programType);

    SupportProgram findById(@Param("programId") Long programId);
}
