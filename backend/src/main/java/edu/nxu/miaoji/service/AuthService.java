package edu.nxu.miaoji.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Pattern;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.dto.LoginRequest;
import edu.nxu.miaoji.dto.LoginResponse;
import edu.nxu.miaoji.dto.RegisterRequest;
import edu.nxu.miaoji.entity.User;
import edu.nxu.miaoji.repository.UserRepository;

/**
 * 认证业务：PBKDF2-HMAC-SHA256 口令校验和内存会话签发。
 */
@Service
public class AuthService {

    public static final String ALGORITHM = "pbkdf2_sha256";
    public static final int ITERATIONS = 120_000;
    public static final int SALT_BYTES = 16;
    public static final int HASH_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,30}$");

    private final UserRepository userRepository;
    private final AuthTokenStore tokenStore;

    public AuthService(UserRepository userRepository, AuthTokenStore tokenStore) {
        this.userRepository = userRepository;
        this.tokenStore = tokenStore;
    }

    /**
     * 生成数据库使用的编码串；调用方不得把明文口令或结果写入日志。
     */
    public static String hashPassword(String rawPassword) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = derive(rawPassword, salt, ITERATIONS, HASH_BITS);
        return ALGORITHM + "$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(String rawPassword, String encoded) {
        if (rawPassword == null || encoded == null) {
            return false;
        }
        String[] parts = encoded.split("\\$");
        if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 1 || iterations > 2_000_000) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            if (salt.length < 8 || expected.length != 32) {
                return false;
            }
            byte[] actual = derive(rawPassword, salt, iterations, expected.length * 8);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt, int iterations, int bits) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, bits);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("当前 JDK 不支持 PBKDF2-HMAC-SHA256", ex);
        } finally {
            spec.clearPassword();
        }
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        if (request == null || isBlank(request.username()) || request.password() == null
                || request.password().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请输入用户名和密码");
        }
        String username = request.username().trim();
        if (username.length() > 50 || request.password().length() > 200) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户名或密码格式不正确");
        }
        Optional<User> found = userRepository.findByUsername(username);
        if (found.isEmpty()) {
            // 不存在账号也执行等成本派生，避免通过响应时间放大账号枚举差异。
            derive(request.password(), new byte[SALT_BYTES], ITERATIONS, HASH_BITS);
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        User user = found.get();
        if (!verifyPassword(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        String token = tokenStore.issue(user.getId());
        return new LoginResponse(token, new LoginResponse.UserInfo(user.getId(), user.getUsername(),
                user.getNickname(), user.getAvatarPath()));
    }

    /**
     * 学生自主注册普通用户，注册成功即签发会话；不接受客户端指定角色或权限。
     */
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请求体不能为空");
        }
        String username = request.username() == null ? "" : request.username().trim();
        String nickname = request.nickname() == null ? "" : request.nickname().trim();
        String password = request.password();
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户名须为 3–30 位字母、数字或下划线");
        }
        if (nickname.length() < 2 || nickname.length() > 30) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "昵称长度须为 2–30 个字符");
        }
        if (password == null || password.length() < 8 || password.length() > 64) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "密码长度须为 8–64 个字符");
        }
        if (password.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "密码不能全为空格");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已被使用，请换一个");
        }
        User user = new User();
        user.setUsername(username);
        user.setNickname(nickname);
        user.setPasswordHash(hashPassword(password));
        user.setCreatedAt(LocalDateTime.now());
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // 并发注册由数据库唯一约束兜底；事务回滚后返回可读冲突提示。
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已被使用，请换一个");
        }
        String token = tokenStore.issue(user.getId());
        return new LoginResponse(token, new LoginResponse.UserInfo(user.getId(), user.getUsername(),
                user.getNickname(), user.getAvatarPath()));
    }

    /** 退出只撤销当前 Bearer token，其他会话不受影响。 */
    public void logout(String token) {
        if (token != null) {
            tokenStore.revoke(token);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
