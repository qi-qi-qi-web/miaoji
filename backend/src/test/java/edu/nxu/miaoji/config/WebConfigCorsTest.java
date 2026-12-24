package edu.nxu.miaoji.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import edu.nxu.miaoji.service.AuthTokenStore;

/** H5 联调依赖的浏览器预检：只允许显式配置的本机开发来源。 */
class WebConfigCorsTest {

    private CorsConfiguration cors;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        WebConfig config = new WebConfig(new AuthInterceptor(new AuthTokenStore()));
        ReflectionTestUtils.setField(config, "allowedOriginPatterns",
                new String[] { "http://localhost:*", "http://127.0.0.1:*" });
        CorsRegistry registry = new CorsRegistry();
        config.addCorsMappings(registry);
        Map<String, CorsConfiguration> mappings =
                (Map<String, CorsConfiguration>) ReflectionTestUtils.invokeMethod(registry, "getCorsConfigurations");
        cors = mappings.get("/api/**");
    }

    @Test
    void localH5OriginCanUseBearerJsonApi() {
        assertThat(cors).isNotNull();
        assertThat(cors.checkOrigin("http://127.0.0.1:8766")).isEqualTo("http://127.0.0.1:8766");
        assertThat(cors.checkOrigin("http://localhost:5173")).isEqualTo("http://localhost:5173");
        assertThat(cors.checkHttpMethod(HttpMethod.OPTIONS)).isNotNull();
        assertThat(cors.checkHttpMethod(HttpMethod.POST)).contains(HttpMethod.POST);
        assertThat(cors.checkHeaders(java.util.List.of("authorization", "content-type")))
                .containsExactlyInAnyOrder("authorization", "content-type");
        assertThat(cors.getAllowCredentials()).isNotEqualTo(Boolean.TRUE);
    }

    @Test
    void unrelatedWebOriginIsNotAllowed() {
        assertThat(cors).isNotNull();
        assertThat(cors.checkOrigin("https://not-campus.example")).isNull();
    }
}
