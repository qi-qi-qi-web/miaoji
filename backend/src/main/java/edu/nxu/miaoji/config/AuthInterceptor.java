package edu.nxu.miaoji.config;

import java.io.IOException;
import java.util.OptionalLong;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import edu.nxu.miaoji.service.AuthTokenStore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * /api/** 的 Bearer 认证拦截器（登录接口由 WebConfig 排除）。
 *
 * <p>认证失败遵循接口契约：HTTP 状态仍为 200，响应体 code=401。
 * 通过认证后把 user.id 写入 request attribute，Controller 无需重复解析 token。</p>
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String REQUEST_ATTRIBUTE_USER_ID = "userId";
    public static final String CODE_UNAUTHORIZED_JSON = "{\"code\":401,\"message\":\"未登录或登录已失效\",\"data\":null}";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthTokenStore tokenStore;

    public AuthInterceptor(AuthTokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        OptionalLong userId = tokenStore.findUserId(extractBearerToken(request.getHeader(HttpHeaders.AUTHORIZATION)));
        if (userId.isPresent()) {
            request.setAttribute(REQUEST_ATTRIBUTE_USER_ID, userId.getAsLong());
            return true;
        }
        response.setStatus(HttpStatus.OK.value());
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(CODE_UNAUTHORIZED_JSON);
        return false;
    }

    /**
     * 仅接受 Authorization: Bearer &lt;token&gt;；scheme 不区分大小写，前后空白会被清理。
     */
    static String extractBearerToken(String authorization) {
        if (authorization == null || authorization.length() < BEARER_PREFIX.length()
                || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return null;
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }
}
