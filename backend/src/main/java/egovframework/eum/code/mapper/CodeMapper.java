package egovframework.eum.code.mapper;

import egovframework.eum.code.domain.CommonCode;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CodeMapper {

    /** 그룹 전체(예: PROGRAM_TYPE, APP_STATUS, INDUSTRY) */
    List<CommonCode> findByGroup(@Param("codeGroup") String codeGroup);

    /** 부모 코드 하위(예: 시도 코드의 시군구). 행정구역 의존 셀렉트에 쓴다. */
    List<CommonCode> findByParent(@Param("codeGroup") String codeGroup,
                                  @Param("parentCode") String parentCode);
}
