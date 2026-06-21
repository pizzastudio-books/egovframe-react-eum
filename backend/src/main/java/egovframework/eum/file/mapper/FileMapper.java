package egovframework.eum.file.mapper;

import egovframework.eum.file.domain.AttachFile;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FileMapper {

    int insert(AttachFile file);

    List<AttachFile> findByApplication(@Param("applicationId") Long applicationId);

    AttachFile findById(@Param("fileId") Long fileId);
}
