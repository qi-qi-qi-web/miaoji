package edu.nxu.miaoji.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 将本地上传目录以只读静态资源形式暴露在 /uploads/**。
 *
 * <p>只映射服务端配置的 upload-dir；不开放目录列表，也不映射工程根目录。
 * 数据库只保存 /uploads/cats/... 相对路径，文件本体由 FileStorageService 后续写入。</p>
 */
@Configuration(proxyBeanMethods = false)
public class StaticResourceConfig implements WebMvcConfigurer {

    public static final String UPLOAD_PATTERN = "/uploads/**";

    private final Path uploadRoot;

    public StaticResourceConfig(@Value("${miaoji.upload-dir:./uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = uploadRoot.toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        // 只读 GET/HEAD 由 Spring MVC 的 ResourceHttpRequestHandler 处理；没有上传或删除的 HTTP 入口。
        registry.addResourceHandler(UPLOAD_PATTERN)
                .addResourceLocations(location)
                .setCacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePrivate())
                .setUseLastModified(true);
    }

    /** 供启动自检与后续 FileStorageService 复用同一绝对路径基准。 */
    public Path getUploadRoot() {
        return uploadRoot;
    }
}
