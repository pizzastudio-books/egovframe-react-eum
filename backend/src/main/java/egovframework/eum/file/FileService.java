package egovframework.eum.file;

import egovframework.eum.common.exception.BusinessException;
import egovframework.eum.common.exception.ErrorCode;
import egovframework.eum.file.domain.AttachFile;
import egovframework.eum.file.mapper.FileMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 증빙서류 저장, 조회. 실제 파일은 업로드 경로에 저장하고 메타데이터만 DB에 등록한다.
 * 망분리에서는 upload-dir을 NAS, 전용 스토리지 경로로 바꾼다.
 */
@Service
public class FileService {

    /** 허용 확장자(증빙서류). 그 외 확장자는 거부한다. */
    private static final Set<String> ALLOWED_EXT = Set.of("pdf", "jpg", "jpeg", "png", "hwp", "hwpx");
    private static final long MAX_SIZE = 10L * 1024 * 1024; // 10MB

    private final FileMapper fileMapper;
    private final Path uploadDir;

    public FileService(FileMapper fileMapper, @Value("${eum.file.upload-dir}") String uploadDir) {
        this.fileMapper = fileMapper;
        // 상대 경로를 그대로 쓰면 transferTo가 톰캣 임시 디렉터리를 기준으로 저장하므로 절대 경로로 바꾼다.
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public AttachFile store(Long applicationId, String docType, MultipartFile multipartFile) {
        validate(multipartFile);
        String origName = multipartFile.getOriginalFilename();
        String ext = extensionOf(origName);
        String storedName = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        try {
            Files.createDirectories(uploadDir);
            Path target = uploadDir.resolve(storedName);
            multipartFile.transferTo(target.toFile());
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
        AttachFile file = new AttachFile();
        file.setApplicationId(applicationId);
        file.setDocType(docType);
        file.setOrigName(origName);
        file.setStoredName(storedName);
        file.setFileSize(multipartFile.getSize());
        file.setContentType(multipartFile.getContentType());
        fileMapper.insert(file);
        return file;
    }

    public List<AttachFile> findByApplication(Long applicationId) {
        return fileMapper.findByApplication(applicationId);
    }

    public AttachFile getMeta(Long fileId) {
        AttachFile file = fileMapper.findById(fileId);
        if (file == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }
        return file;
    }

    public Resource loadAsResource(AttachFile file) {
        Path path = uploadDir.resolve(file.getStoredName());
        if (!Files.exists(path)) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }
        return new PathResource(path);
    }

    private void validate(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED, "빈 파일은 업로드할 수 없습니다.");
        }
        if (multipartFile.getSize() > MAX_SIZE) {
            throw new BusinessException(ErrorCode.INVALID_FILE_TYPE, "파일 용량은 10MB 이하여야 합니다.");
        }
        String ext = extensionOf(multipartFile.getOriginalFilename());
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException(ErrorCode.INVALID_FILE_TYPE,
                    "허용 형식: " + String.join(", ", ALLOWED_EXT));
        }
    }

    private String extensionOf(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        return dot == -1 ? "" : filename.substring(dot + 1).toLowerCase();
    }
}
