package com.project03.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.project03.dto.EmailAuthRequest;
import com.project03.model.User;
import com.project03.service.AuthRateLimiter;
import com.project03.service.EmailPasswordAuthService;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.server.ResponseStatusException;

class AuthControllerTest {

  private EmailPasswordAuthService authService;
  private AuthRateLimiter rateLimiter;
  private AuthController controller;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    authService = mock(EmailPasswordAuthService.class);
    rateLimiter = mock(AuthRateLimiter.class);
    when(rateLimiter.tryAcquire(any())).thenReturn(true);
    controller = new AuthController(authService, rateLimiter);
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @Test
  @DisplayName("POST /api/auth/signup returns 201 with me JSON")
  void signupCreated() {
    EmailAuthRequest body = new EmailAuthRequest();
    body.setName("Ada");
    body.setEmail("ada@example.com");
    body.setPassword("password1");

    User user = new User();
    user.setId(1L);
    user.setEmail("ada@example.com");
    user.setName("Ada");
    user.setOauthProvider("local");
    user.setTutorialSeen(false);

    when(authService.signup(eq("Ada"), eq("ada@example.com"), eq("password1"), any(), any()))
        .thenReturn(new EmailPasswordAuthService.AuthResult(user, true));

    ResponseEntity<?> res = controller.signup(body, request, response);

    assertThat(res.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    @SuppressWarnings("unchecked")
    Map<String, Object> json = (Map<String, Object>) res.getBody();
    assertThat(json.get("authenticated")).isEqualTo(true);
    assertThat(json.get("justCreated")).isEqualTo(true);
    assertThat(json.get("userId")).isEqualTo(1L);
  }

  @Test
  @DisplayName("rate limit returns 429")
  void rateLimited() {
    when(rateLimiter.tryAcquire(any())).thenReturn(false);
    EmailAuthRequest body = new EmailAuthRequest();
    body.setEmail("a@b.com");
    body.setPassword("password1");

    assertThatThrownBy(() -> controller.login(body, request, response))
        .isInstanceOf(ResponseStatusException.class)
        .satisfies(ex ->
            assertThat(((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS));
  }
}
