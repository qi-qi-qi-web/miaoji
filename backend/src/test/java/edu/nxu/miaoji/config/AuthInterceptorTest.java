package edu.nxu.miaoji.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import edu.nxu.miaoji.service.AuthTokenStore;

class AuthInterceptorTest {

    private final AuthTokenStore tokenStore = new AuthTokenStore();
    private final AuthInterceptor interceptor = new AuthInterceptor(tokenStore);

    @Test
    void validBearerTokenExposesUserIdAndContinuesTheRequest() throws Exception {
        String token = tokenStore.issue(7L);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
        assertThat(request.getAttribute(AuthInterceptor.REQUEST_ATTRIBUTE_USER_ID)).isEqualTo(7L);
        assertThat(response.getContentAsString()).isEmpty();
    }

    @Test
    void missingOrInvalidTokenReturnsHttp200WithBusinessCode401() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer not-a-session");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isFalse();
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(MediaType.parseMediaType(response.getContentType()).isCompatibleWith(MediaType.APPLICATION_JSON)).isTrue();
        assertThat(response.getContentAsString()).isEqualTo(AuthInterceptor.CODE_UNAUTHORIZED_JSON);
    }

    @Test
    void revokedTokenIsRejected() throws Exception {
        String token = tokenStore.issue(9L);
        assertThat(tokenStore.findUserId(token)).hasValue(9L);
        assertThat(tokenStore.revoke(token)).isTrue();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThat(interceptor.preHandle(request, response, new Object())).isFalse();
        assertThat(tokenStore.findUserId(token)).isEmpty();
    }
}
