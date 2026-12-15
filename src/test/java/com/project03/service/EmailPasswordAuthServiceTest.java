package com.project03.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.project03.model.User;
import com.project03.repository.UserRepository;
import com.project03.security.LocalUserPrincipal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class EmailPasswordAuthServiceTest {

  private UserRepository userRepository;
  private PasswordEncoder passwordEncoder;
  private EmailPasswordAuthService service;
  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    userRepository = mock(UserRepository.class);
    passwordEncoder = new BCryptPasswordEncoder();
    service = new EmailPasswordAuthService(userRepository, passwordEncoder);
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("signup creates local user with BCrypt hash and session")
  void signupCreatesUser() {
    when(userRepository.findByEmailIgnoreCase("new@example.com")).thenReturn(Optional.empty());
    when(userRepository.save(any(User.class))).thenAnswer(inv -> {
      User u = inv.getArgument(0);
      u.setId(42L);
      return u;
    });

    EmailPasswordAuthService.AuthResult result =
        service.signup("Ada", "New@Example.com", "password1", request, response);

    assertThat(result.justCreated()).isTrue();
    assertThat(result.user().getEmail()).isEqualTo("new@example.com");
    assertThat(result.user().getName()).isEqualTo("Ada");
    assertThat(result.user().getOauthProvider()).isEqualTo("local");
    assertThat(result.user().getPasswordHash()).startsWith("$2");
    assertThat(result.user().isTutorialSeen()).isFalse();
    assertThat(passwordEncoder.matches("password1", result.user().getPasswordHash())).isTrue();

    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    assertThat(auth.getPrincipal()).isInstanceOf(LocalUserPrincipal.class);
    assertThat(((LocalUserPrincipal) auth.getPrincipal()).getUserId()).isEqualTo(42L);
  }

  @Test
  @DisplayName("signup rejects email that already belongs to a GitHub account")
  void signupRejectsGithubEmail() {
    User github = new User();
    github.setId(1L);
    github.setEmail("taken@example.com");
    github.setOauthProvider("github");
    github.setOauthProviderId("99");
    github.setPasswordHash(null);
    when(userRepository.findByEmailIgnoreCase("taken@example.com")).thenReturn(Optional.of(github));

    assertThatThrownBy(() ->
            service.signup("Bob", "taken@example.com", "password1", request, response))
        .isInstanceOf(ResponseStatusException.class)
        .satisfies(ex -> {
          ResponseStatusException rse = (ResponseStatusException) ex;
          assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
          assertThat(rse.getReason()).contains("Sign in with GitHub");
        });
  }

  @Test
  @DisplayName("login accepts matching password and establishes session")
  void loginSuccess() {
    User user = new User();
    user.setId(7L);
    user.setEmail("user@example.com");
    user.setName("User");
    user.setOauthProvider("local");
    user.setOauthProviderId("abc");
    user.setPasswordHash(passwordEncoder.encode("secret123"));
    user.setTutorialSeen(true);
    when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));

    EmailPasswordAuthService.AuthResult result =
        service.login("user@example.com", "secret123", request, response);

    assertThat(result.justCreated()).isFalse();
    assertThat(result.user().getId()).isEqualTo(7L);
    assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
        .isInstanceOf(LocalUserPrincipal.class);
  }

  @Test
  @DisplayName("login rejects wrong password with generic message")
  void loginWrongPassword() {
    User user = new User();
    user.setId(7L);
    user.setEmail("user@example.com");
    user.setPasswordHash(passwordEncoder.encode("secret123"));
    when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));

    assertThatThrownBy(() ->
            service.login("user@example.com", "wrong", request, response))
        .isInstanceOf(ResponseStatusException.class)
        .satisfies(ex -> {
          ResponseStatusException rse = (ResponseStatusException) ex;
          assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
          assertThat(rse.getReason()).isEqualTo("Invalid email or password");
        });
  }

  @Test
  @DisplayName("login rejects GitHub-only account with generic message")
  void loginGithubOnly() {
    User user = new User();
    user.setId(7L);
    user.setEmail("gh@example.com");
    user.setOauthProvider("github");
    user.setPasswordHash(null);
    when(userRepository.findByEmailIgnoreCase("gh@example.com")).thenReturn(Optional.of(user));

    assertThatThrownBy(() ->
            service.login("gh@example.com", "password1", request, response))
        .isInstanceOf(ResponseStatusException.class)
        .satisfies(ex ->
            assertThat(((ResponseStatusException) ex).getReason())
                .isEqualTo("Invalid email or password"));
  }

  @Test
  @DisplayName("toMeJson matches /api/me shape for local users")
  void meJsonShape() {
    User user = new User();
    user.setId(3L);
    user.setEmail("a@b.com");
    user.setName("A");
    user.setOauthProvider("local");
    user.setTutorialSeen(false);

    var json = EmailPasswordAuthService.toMeJson(user, true);
    assertThat(json.get("authenticated")).isEqualTo(true);
    assertThat(json.get("userId")).isEqualTo(3L);
    assertThat(json.get("tutorialSeen")).isEqualTo(false);
    assertThat(json.get("justCreated")).isEqualTo(true);
    assertThat(json.get("provider")).isEqualTo("local");
    assertThat(json.get("emailDeliverable")).isEqualTo(true);
  }
}
