package edu.nxu.miaoji.service;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * 高德 Web 服务逆地理的隔离适配器。Key 只存在后端环境变量，失败只返回空地址，不影响点位排序。
 */
@Service
public class AmapService {

    private static final Duration TOTAL_TIMEOUT = Duration.ofSeconds(3);
    private final String webKey;
    private final JsonMapper jsonMapper;
    private final HttpClient httpClient;

    public AmapService(@Value("${AMAP_WEB_KEY:}") String webKey, JsonMapper jsonMapper) {
        this.webKey = webKey == null ? "" : webKey.trim();
        this.jsonMapper = jsonMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(TOTAL_TIMEOUT).build();
    }

    /** 只有高德明确成功且 formatted_address 为非空文本时才返回地址。 */
    public Optional<String> reverseGeocode(BigDecimal longitude, BigDecimal latitude) {
        if (webKey.isEmpty()) {
            return Optional.empty();
        }
        CompletableFuture<HttpResponse<String>> future = null;
        try {
            String location = longitude.stripTrailingZeros().toPlainString() + ","
                    + latitude.stripTrailingZeros().toPlainString();
            String url = "https://restapi.amap.com/v3/geocode/regeo?key="
                    + URLEncoder.encode(webKey, StandardCharsets.UTF_8) + "&location="
                    + URLEncoder.encode(location, StandardCharsets.UTF_8) + "&extensions=base&output=JSON";
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(TOTAL_TIMEOUT)
                    .header("Accept", "application/json").GET().build();
            future = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            HttpResponse<String> response = future.get(TOTAL_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            if (response.statusCode() != 200 || response.body() == null) {
                return Optional.empty();
            }
            JsonNode root = jsonMapper.readTree(response.body());
            if (!"1".equals(root.path("status").asString()) || !"10000".equals(root.path("infocode").asString())) {
                return Optional.empty();
            }
            JsonNode address = root.path("regeocode").path("formatted_address");
            if (!address.isString()) {
                return Optional.empty();
            }
            String formatted = address.asString().trim();
            return formatted.isEmpty() ? Optional.empty() : Optional.of(formatted);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            cancel(future);
            return Optional.empty();
        } catch (TimeoutException | ExecutionException | RuntimeException ex) {
            cancel(future);
            return Optional.empty();
        }
    }

    private static void cancel(CompletableFuture<?> future) {
        if (future != null) {
            future.cancel(true);
        }
    }
}
