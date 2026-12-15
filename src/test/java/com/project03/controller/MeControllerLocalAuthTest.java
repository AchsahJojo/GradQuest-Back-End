package com.project03.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.project03.model.User;
import com.project03.repository.UserRepository;
import com.project03.security.LocalUserPrincipal;
import com.project03.service.CurrentUserService;
import com.project03.service.OAuthUserService;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

class MeControllerLocalAuthTest {

  private OAuthUserService oauthUserService;
  private CurrentUserService currentUser;
  private UserRepository userRepository;
  private MeController controller;

  @BeforeEach
  void setUp() {
    oauthUserService = mock(OAuthUserService.class);
    currentUser = mock(CurrentUserService.class);
    userRepository = mock(UserRepository.class);
    controller = new MeController(oauthUserService, currentUser, userRepository);
  }

  @Test
  @DisplayName("GET /api/me works for email/password LocalUserPrincipal sessions")
  void meForLocalSession() {
    User user = new User();
    user.setId(5L);
    user.setEmail("local@example.com");
    user.setName("Local User");
    user.setOauthProvider("local");
    user.setTutorialSeen(false);

    LocalUserPrincipal principal = new LocalUserPrincipal(5L, "local@example.com", "Local User");
    UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    when(currentUser.find(auth)).thenReturn(Optional.of(user));

    Map<String, Object> json = controller.me(principal, auth);

    assertThat(json.get("authenticated")).isEqualTo(true);
    assertThat(json.get("userId")).isEqualTo(5L);
    assertThat(json.get("email")).isEqualTo("local@example.com");
    assertThat(json.get("provider")).isEqualTo("local");
    assertThat(json.get("tutorialSeen")).isEqualTo(false);
    assertThat(json.get("justCreated")).isEqualTo(false);
  }

  @Test
  @DisplayName("GET /api/me returns authenticated false when anonymous")
  void meAnonymous() {
    Map<String, Object> json = controller.me(null, null);
    assertThat(json.get("authenticated")).isEqualTo(false);
  }
}
