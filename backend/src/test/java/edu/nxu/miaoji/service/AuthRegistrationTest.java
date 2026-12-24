package edu.nxu.miaoji.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import edu.nxu.miaoji.common.BusinessException;
import edu.nxu.miaoji.common.ErrorCode;
import edu.nxu.miaoji.dto.LoginResponse;
import edu.nxu.miaoji.dto.RegisterRequest;
import edu.nxu.miaoji.entity.User;
import edu.nxu.miaoji.repository.UserRepository;

class AuthRegistrationTest {

    private UserRepository users;
    private AuthTokenStore tokens;
    private AuthService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        tokens = mock(AuthTokenStore.class);
        service = new AuthService(users, tokens);
    }

    @Test
    void newStudentGetsHashedPersistedAccountAndImmediateSession() {
        when(users.findByUsername("new_student")).thenReturn(Optional.empty());
        when(users.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User value = invocation.getArgument(0);
            value.setId(42L);
            return value;
        });
        when(tokens.issue(42L)).thenReturn("issued-token");

        LoginResponse response = service.register(new RegisterRequest(" new_student ", " 新同学 ", "StrongPass1"));

        assertThat(response.token()).isEqualTo("issued-token");
        assertThat(response.user().id()).isEqualTo(42L);
        assertThat(response.user().username()).isEqualTo("new_student");
        assertThat(response.user().nickname()).isEqualTo("新同学");
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).startsWith("pbkdf2_sha256$120000$")
                .doesNotContain("StrongPass1");
        assertThat(AuthService.verifyPassword("StrongPass1", saved.getValue().getPasswordHash())).isTrue();
        assertThat(saved.getValue().getCreatedAt()).isNotNull();
    }

    @Test
    void duplicateUsernameIsRejectedBeforeHashingOrWriting() {
        when(users.findByUsername("qiqi")).thenReturn(Optional.of(new User()));

        assertBusiness(() -> service.register(new RegisterRequest("qiqi", "另一位同学", "StrongPass1")),
                ErrorCode.CONFLICT, "用户名已被使用，请换一个");
        verify(users, never()).saveAndFlush(any(User.class));
        verify(tokens, never()).issue(anyLong());
    }

    @Test
    void registrationValidatesWhitelistFieldsWithoutCreatingAccounts() {
        assertBusiness(() -> service.register(new RegisterRequest("ab", "同学", "StrongPass1")),
                ErrorCode.BAD_REQUEST, "用户名须为 3–30 位字母、数字或下划线");
        assertBusiness(() -> service.register(new RegisterRequest("bad name", "同学", "StrongPass1")),
                ErrorCode.BAD_REQUEST, "用户名须为 3–30 位字母、数字或下划线");
        assertBusiness(() -> service.register(new RegisterRequest("new_user", " ", "StrongPass1")),
                ErrorCode.BAD_REQUEST, "昵称长度须为 2–30 个字符");
        assertBusiness(() -> service.register(new RegisterRequest("new_user", "同学", "short7!")),
                ErrorCode.BAD_REQUEST, "密码长度须为 8–64 个字符");
        assertBusiness(() -> service.register(new RegisterRequest("new_user", "同学", "        ")),
                ErrorCode.BAD_REQUEST, "密码不能全为空格");
        verify(users, never()).saveAndFlush(any(User.class));
    }

    private static void assertBusiness(Runnable call, ErrorCode code, String message) {
        assertThatThrownBy(call::run).isInstanceOfSatisfying(BusinessException.class, ex -> {
            assertThat(ex.getErrorCode()).isEqualTo(code);
            assertThat(ex.getMessage()).isEqualTo(message);
        });
    }
}
