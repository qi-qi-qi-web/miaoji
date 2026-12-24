package edu.nxu.miaoji.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AuthServiceTest {

    @Test
    void hashesWithRandomSaltAndVerifiesCorrectPassword() {
        String first = AuthService.hashPassword("demo123");
        String second = AuthService.hashPassword("demo123");

        assertThat(first).startsWith("pbkdf2_sha256$120000$").isNotEqualTo(second);
        assertThat(first).doesNotContain("demo123");
        assertThat(AuthService.verifyPassword("demo123", first)).isTrue();
        assertThat(AuthService.verifyPassword("wrong", first)).isFalse();
    }

    @Test
    void rejectsMalformedOrUnsupportedEncodedPasswordsWithoutThrowing() {
        assertThat(AuthService.verifyPassword("demo123", null)).isFalse();
        assertThat(AuthService.verifyPassword(null, AuthService.hashPassword("demo123"))).isFalse();
        assertThat(AuthService.verifyPassword("demo123", "plain-text")).isFalse();
        assertThat(AuthService.verifyPassword("demo123", "md5$1$AAAA$AAAA")).isFalse();
        assertThat(AuthService.verifyPassword("demo123", "pbkdf2_sha256$0$AAAA$AAAA")).isFalse();
        assertThat(AuthService.verifyPassword("demo123", "pbkdf2_sha256$120000$not-base64$AAAA")).isFalse();
    }
}
