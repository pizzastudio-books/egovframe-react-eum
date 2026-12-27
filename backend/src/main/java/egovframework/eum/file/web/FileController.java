package egovframework.eum.file.web;

import egovframework.eum.application.ApplicationService;
import egovframework.eum.common.response.ListResult;
import egovframework.eum.common.response.ResponseService;
import egovframework.eum.common.response.SingleResult;
import egovframework.eum.file.FileService;
import egovframework.eum.file.domain.AttachFile;
import egovframework.eum.security.LoginUser;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 증빙서류 업로드, 다운로드 API. 신청자는 본인 신청의 파일에만 접근한다.
 * 다운로드는 인증 토큰이 필요하며, 한글 파일명을 RFC 5987 방식으로 인코딩해 내려 준다.
 */
@RestController
public class FileController {

    private final FileService fileService;
    private final ApplicationService applicationService;
    private final ResponseService responseService;

    public FileController(FileService fileService, ApplicationService applicationService,
                          ResponseService responseService) {
        this.fileService = fileService;
        this.applicationService = applicationService;
        this.responseService = responseService;
    }

    @PostMapping("/api/v1/applications/{applicationId}/files")
    @PreAuthorize("hasRole('APPLICANT')")
    public SingleResult<AttachFile> upload(@AuthenticationPrincipal LoginUser user,
                                           @PathVariable Long applicationId,
                                           @RequestParam String docType,
                                           @RequestParam("file") MultipartFile file) {
        applicationService.checkAccess(user, applicationId);
        return responseService.getSingleResult(fileService.store(applicationId, docType, file));
    }

    @GetMapping("/api/v1/applications/{applicationId}/files")
    public ListResult<AttachFile> list(@AuthenticationPrincipal LoginUser user,
                                       @PathVariable Long applicationId) {
        applicationService.checkAccess(user, applicationId);
        List<AttachFile> files = fileService.findByApplication(applicationId);
        return responseService.getListResult(files, 0, files.size(), files.size());
    }

    @GetMapping("/api/v1/files/{fileId}/download")
    public ResponseEntity<Resource> download(@AuthenticationPrincipal LoginUser user,
                                             @PathVariable Long fileId) {
        AttachFile meta = fileService.getMeta(fileId);
        applicationService.checkAccess(user, meta.getApplicationId());
        Resource resource = fileService.loadAsResource(meta);
        String encodedName = URLEncoder.encode(meta.getOrigName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        String contentType = meta.getContentType() != null
                ? meta.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedName)
                .body(resource);
    }
}
