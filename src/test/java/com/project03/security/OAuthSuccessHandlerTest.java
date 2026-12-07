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
import org.springframework.security.core.Authentication;
import org.springframework.security.web.RedirectStrategy;

class OAuthSuccessHandlerTest {

  @Test
  @DisplayName("success redirects to FRONTEND_BASE_URL/?oauth=ok with no HTML body")
  void redirectsToFrontendOauthOk() throws Exception {
    OAuthSuccessHandler handler = new OAuthSuccessHandler("https://app.example.com/");
    assertThat(handler.redirectTarget()).isEqualTo("https://app.example.com/?oauth=ok");

    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    Authentication authentication = mock(Authentication.class);

    handler.onAuthenticationSuccess(request, response, authentication);

    assertThat(response.getStatus()).isEqualTo(302);
    assertThat(response.getRedirectedUrl()).isEqualTo("https://app.example.com/?oauth=ok");
    assertThat(response.getContentAsString()).isEmpty();
  }

  @Test
  @DisplayName("success redirect strips trailing slashes from frontend.base")
  void stripsTrailingSlash() {
    OAuthSuccessHandler handler = new OAuthSuccessHandler("https://app.example.com///");
    assertThat(handler.redirectTarget()).isEqualTo("https://app.example.com/?oauth=ok");
  }

  @Test
  @DisplayName("success uses configured RedirectStrategy target")
  void usesRedirectStrategy() throws Exception {
    OAuthSuccessHandler handler = new OAuthSuccessHandler("https://fe.example.com");
    RedirectStrategy strategy = mock(RedirectStrategy.class);
    handler.setRedirectStrategy(strategy);

    HttpServletRequest request = new MockHttpServletRequest();
    HttpServletResponse response = new MockHttpServletResponse();
    Authentication authentication = mock(Authentication.class);

    handler.onAuthenticationSuccess(request, response, authentication);

    verify(strategy).sendRedirect(request, response, "https://fe.example.com/?oauth=ok");
  }
}
