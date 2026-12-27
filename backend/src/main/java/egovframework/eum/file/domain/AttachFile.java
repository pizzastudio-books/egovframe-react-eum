package egovframework.eum.file.domain;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 첨부파일(증빙서류) 메타데이터. 실제 파일은 업로드 경로에 저장한다.
 */
@Getter
@Setter
@NoArgsConstructor
public class AttachFile {

    private Long fileId;
    private Long applicationId;
    private String docType;       // BIZ_LICENSE / LEASE / SALES 등
    private String origName;      // 사용자가 올린 원본 파일명
    private String storedName;    // 서버에 저장한 이름
    private Long fileSize;
    private String contentType;
    private LocalDateTime createdAt;
}
