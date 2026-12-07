package com.project03.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.RedirectStrategy;

class OAuthFailureHandlerTest {

  @Test
  @DisplayName("failure redirects to FRONTEND_BASE_URL/?login=failed")
  void redirectsToFrontendLoginFailed() throws Exception {
    OAuthFailureHandler handler = new OAuthFailureHandler("https://app.example.com/");
    RedirectStrategy strategy = mock(RedirectStrategy.class);
    handler.setRedirectStrategy(strategy);

    HttpServletRequest request = new MockHttpServletRequest();
    HttpServletResponse response = new MockHttpServletResponse();
    AuthenticationException exception = mock(AuthenticationException.class);

    handler.onAuthenticationFailure(request, response, exception);

    verify(strategy).sendRedirect(request, response, "https://app.example.com/?login=failed");
  }

  @Test
  @DisplayName("failure redirect strips trailing slashes from frontend.base")
  void stripsTrailingSlash() throws Exception {
    OAuthFailureHandler handler = new OAuthFailureHandler("https://app.example.com///");
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    AuthenticationException exception = mock(AuthenticationException.class);

    handler.onAuthenticationFailure(request, response, exception);

    assertThat(response.getStatus()).isEqualTo(302);
    assertThat(response.getRedirectedUrl()).isEqualTo("https://app.example.com/?login=failed");
  }
}
