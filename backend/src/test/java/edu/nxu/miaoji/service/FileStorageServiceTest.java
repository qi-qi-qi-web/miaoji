package edu.nxu.miaoji.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.config.StaticResourceConfig;

class FileStorageServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};

    @TempDir
    Path tempDir;

    @Test
    void validPngIsRenamedAndStoredOnlyBelowCatsDirectory() throws Exception {
        FileStorageService service = new FileStorageService(new StaticResourceConfig(tempDir.resolve("uploads").toString()));
        MultipartFile input = new MockMultipartFile("file", "../../相册/我的猫.PNG", "image/png", PNG);

        String relative = service.storeImage(input);

        assertThat(relative).matches("^/uploads/cats/[0-9a-f]{32}\\.png$");
        assertThat(relative).doesNotContain("相册").doesNotContain("..");
        Path stored = tempDir.resolve(relative.substring(1));
        assertThat(stored).exists().startsWith(tempDir.toAbsolutePath().normalize());
        assertThat(Files.readAllBytes(stored)).isEqualTo(PNG);
    }

    @Test
    void rejectsMissingOversizeWrongTypeAndFakeMagic() {
        FileStorageService service = new FileStorageService(new StaticResourceConfig(tempDir.toString()));
        assertBusiness(() -> service.storeImage(null), "请选择要上传的图片");
        assertBusiness(() -> service.storeImage(new MockMultipartFile("file", "a.png", "image/png", new byte[0])),
                "请选择要上传的图片");
        byte[] tooBig = new byte[5 * 1024 * 1024 + 1];
        System.arraycopy(PNG, 0, tooBig, 0, PNG.length);
        assertBusiness(() -> service.storeImage(new MockMultipartFile("file", "a.png", "image/png", tooBig)),
                "图片大小不能超过 5 MB");
        assertBusiness(() -> service.storeImage(new MockMultipartFile("file", "a.png", "image/jpeg", PNG)),
                "图片扩展名与文件类型不匹配");
        assertBusiness(() -> service.storeImage(new MockMultipartFile("file", "a.png", "image/png", "not-an-image".getBytes())),
                "文件内容不是合法声明的图片格式");
        assertBusiness(() -> service.storeImage(new MockMultipartFile("file", "a.gif", "image/gif", PNG)),
                "仅支持 JPG、PNG、WebP 图片");
    }

    private static void assertBusiness(Runnable call, String message) {
        assertThatThrownBy(call::run).isInstanceOfSatisfying(BusinessException.class, ex -> {
            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.BAD_REQUEST);
            assertThat(ex.getMessage()).isEqualTo(message);
        });
    }
}
