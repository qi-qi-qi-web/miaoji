package edu.nxu.miaoji.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.config.StaticResourceConfig;

/**
 * 图片上传：扩展名、声明 MIME 与文件魔数必须一致，UUID 重写文件名，拒绝目录穿越。
 */
@Service
public class FileStorageService {

    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

    private final Path uploadRoot;

    public FileStorageService(StaticResourceConfig resourceConfig) {
        this.uploadRoot = resourceConfig.getUploadRoot();
    }

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "图片大小不能超过 5 MB");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.lastIndexOf('.') < 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "仅支持 JPG、PNG、WebP 图片");
        }
        String extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        String expectedMime = switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> null;
        };
        if (expectedMime == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "仅支持 JPG、PNG、WebP 图片");
        }
        String declaredMime = file.getContentType() == null ? "" : file.getContentType().trim().toLowerCase(Locale.ROOT);
        if (!expectedMime.equals(declaredMime)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "图片扩展名与文件类型不匹配");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "读取上传图片失败");
        }
        if (bytes.length == 0 || bytes.length > MAX_IMAGE_BYTES) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "图片为空或超过 5 MB 限制");
        }
        if (!matchesSignature(extension, bytes)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "文件内容不是合法声明的图片格式");
        }
        try {
            Path catsDirectory = uploadRoot.resolve("cats").normalize();
            if (!catsDirectory.startsWith(uploadRoot) || catsDirectory.equals(uploadRoot)) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR);
            }
            Files.createDirectories(catsDirectory);
            String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            Path target = catsDirectory.resolve(storedName).normalize();
            if (!target.startsWith(catsDirectory)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "图片文件名不合法");
            }
            try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
                Files.copy(input, target);
            }
            return "/uploads/cats/" + storedName;
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "图片保存失败，请稍后重试");
        }
    }

    private static boolean matchesSignature(String extension, byte[] bytes) {
        if ("png".equals(extension)) {
            byte[] signature = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
            if (bytes.length < signature.length) {
                return false;
            }
            for (int i = 0; i < signature.length; i++) {
                if (bytes[i] != signature[i]) {
                    return false;
                }
            }
            return true;
        }
        if ("jpg".equals(extension) || "jpeg".equals(extension)) {
            return bytes.length >= 3 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
        }
        if ("webp".equals(extension)) {
            return bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                    && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
        }
        return false;
    }
}
