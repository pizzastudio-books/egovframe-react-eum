package egovframework.eum.application;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 신청 건의 접근 권한과 처리 사유 검증.
 *
 * <p>data.sql의 대표 신청을 사용한다. 1번(접수)과 2번(서류검토)은 kim,
 * 3번(보완요청)과 4번(승인)은 lee의 신청이고, park은 심사자다.
 */
@SpringBootTest(properties = "eum.file.upload-dir=target/test-files")
@AutoConfigureMockMvc
@Transactional
class ApplicationAccessTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("신청자는 본인 신청만 조회한다")
    void applicantReadsOwnApplicationOnly() throws Exception {
        read("kim", "/api/v1/applications/1").andExpect(status().isOk());
        read("kim", "/api/v1/applications/3").andExpect(status().isForbidden());
        read("park", "/api/v1/applications/3").andExpect(status().isOk());
    }

    @Test
    @DisplayName("신청자는 본인 신청의 첨부파일에만 접근한다")
    void applicantAccessesOwnFilesOnly() throws Exception {
        read("kim", "/api/v1/applications/3/files").andExpect(status().isForbidden());
        upload("kim", 3).andExpect(status().isForbidden());

        String uploaded = upload("lee", 3).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        int fileId = JsonPath.read(uploaded, "$.data.fileId");
        read("lee", "/api/v1/files/" + fileId + "/download").andExpect(status().isOk());
        read("kim", "/api/v1/files/" + fileId + "/download").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("다른 신청자의 신청은 처리하지 못한다")
    void applicantCannotProcessOthersApplication() throws Exception {
        transition("kim", 3, "SUBMIT_SUPPLEMENT", "제출").andExpect(status().isForbidden());
        transition("lee", 3, "SUBMIT_SUPPLEMENT", "제출").andExpect(status().isOk());
    }

    @Test
    @DisplayName("다른 신청자의 신청 상태를 오류 메시지로 알려 주지 않는다")
    void doesNotExposeStatusOfOthersApplication() throws Exception {
        transition("kim", 4, "SUBMIT_SUPPLEMENT", "제출")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(not(containsString("승인"))));
    }

    @Test
    @DisplayName("보완요청에는 500자 이내의 사유가 필요하다")
    void supplementRequestNeedsReason() throws Exception {
        transition("park", 2, "REQUEST_SUPPLEMENT", "  ").andExpect(status().isBadRequest());
        transition("park", 2, "REQUEST_SUPPLEMENT", "가".repeat(501)).andExpect(status().isBadRequest());
        transition("park", 2, "REQUEST_SUPPLEMENT", "가".repeat(500)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("반려에는 500자 이내의 사유가 필요하다")
    void rejectNeedsReason() throws Exception {
        transition("park", 2, "REJECT", "  ").andExpect(status().isBadRequest());
        transition("park", 2, "REJECT", "가".repeat(501)).andExpect(status().isBadRequest());
        transition("park", 2, "REJECT", "가".repeat(500)).andExpect(status().isOk());
    }

    private ResultActions read(String username, String path) throws Exception {
        return mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, bearer(username)));
    }

    private ResultActions upload(String username, long applicationId) throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "license.pdf", "application/pdf", "%PDF-1.4".getBytes());
        return mvc.perform(multipart("/api/v1/applications/{id}/files", applicationId).file(file)
                .param("docType", "BIZ_LICENSE")
                .header(HttpHeaders.AUTHORIZATION, bearer(username)));
    }

    private ResultActions transition(String username, long applicationId, String action, String comment)
            throws Exception {
        return mvc.perform(post("/api/v1/applications/{id}/transitions", applicationId)
                .header(HttpHeaders.AUTHORIZATION, bearer(username))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"action\": \"%s\", \"comment\": \"%s\"}".formatted(action, comment)));
    }

    private String bearer(String username) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"%s\", \"password\": \"Password1!\"}".formatted(username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.data.accessToken");
    }
}
