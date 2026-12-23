package edu.nxu.miaoji.service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Component;

/**
 * 后端进程内的登录会话存储。
 *
 * <p>只保存随机 Bearer token 到 user.id 的映射，不保存密码，也不把 token 写入日志。
 * 同一用户可以同时持有多个有效会话；退出只撤销当前 token。进程重启后会话清空，客户端回到登录页。</p>
 */
@Component
public class AuthTokenStore {

    private static final int TOKEN_BYTES = 32;

    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentMap<String, Long> sessions = new ConcurrentHashMap<>();

    /**
     * 签发不可预测的 URL-safe token，并原子地登记所属用户。
     */
    public String issue(long userId) {
        byte[] randomBytes = new byte[TOKEN_BYTES];
        for (;;) {
            secureRandom.nextBytes(randomBytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
            if (sessions.putIfAbsent(token, userId) == null) {
                return token;
            }
        }
    }

    /**
     * 校验 token；不存在或为空时返回空 Optional。
     */
    public OptionalLong findUserId(String token) {
        if (token == null || token.isEmpty()) {
            return OptionalLong.empty();
        }
        Long userId = sessions.get(token);
        return userId == null ? OptionalLong.empty() : OptionalLong.of(userId);
    }

    /**
     * 撤销一个会话；不存在时返回 false（退出接口保持幂等）。
     */
    public boolean revoke(String token) {
        return token != null && sessions.remove(token) != null;
    }
}
