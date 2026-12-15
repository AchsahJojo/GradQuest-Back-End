package com.project03.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.project03.model.User;
import com.project03.repository.UserRepository;
import com.project03.security.LocalUserPrincipal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

class CurrentUserServiceLocalTest {

  private UserRepository userRepository;
  private OAuthUserService oauthUserService;
  private CurrentUserService currentUser;

  @BeforeEach
  void setUp() {
    userRepository = mock(UserRepository.class);
    oauthUserService = mock(OAuthUserService.class);
    currentUser = new CurrentUserService(userRepository, oauthUserService);
  }

  @Test
  @DisplayName("find resolves LocalUserPrincipal by users.id")
  void findsLocalPrincipal() {
    User user = new User();
    user.setId(11L);
    user.setEmail("local@example.com");
    when(userRepository.findById(11L)).thenReturn(Optional.of(user));

    LocalUserPrincipal principal = new LocalUserPrincipal(11L, "local@example.com", "Local");
    UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

    assertThat(currentUser.find(auth)).contains(user);
    assertThat(currentUser.require(auth).getId()).isEqualTo(11L);
  }
}
