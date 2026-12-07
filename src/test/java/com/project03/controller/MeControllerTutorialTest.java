package com.project03.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.project03.model.User;
import com.project03.repository.UserRepository;
import com.project03.service.CurrentUserService;
import com.project03.service.OAuthUserService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

class MeControllerTutorialTest {

    private final OAuthUserService oauthUserService = mock(OAuthUserService.class);
    private final CurrentUserService currentUser = mock(CurrentUserService.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private MeController controller;

    @BeforeEach
    void setUp() {
        controller = new MeController(oauthUserService, currentUser, userRepository);
    }

    @Test
    @DisplayName("GET /api/me includes tutorialSeen and justCreated from upsert result")
    void getMeExposesTutorialFields() {
        User user = new User();
        user.setId(7L);
        user.setEmail("new@example.com");
        user.setName("New User");
        user.setOauthProvider("github");
        user.setAvatarUrl("https://example.com/a.png");
        user.setTutorialSeen(false);

        OAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of(
                        "id", 42,
                        "login", "newbie",
                        "name", "New User",
                        "email", "new@example.com",
                        "avatar_url", "https://example.com/a.png"),
                "id");
        OAuth2AuthenticationToken auth =
                new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "github");

        when(oauthUserService.getOrCreateUserResult(eq(principal), eq("github")))
                .thenReturn(new OAuthUserService.GetOrCreateResult(user, true));

        Map<String, Object> json = controller.me(principal, auth);

        assertThat(json.get("authenticated")).isEqualTo(true);
        assertThat(json.get("userId")).isEqualTo(7L);
        assertThat(json.get("tutorialSeen")).isEqualTo(false);
        assertThat(json.get("justCreated")).isEqualTo(true);
    }

    @Test
    @DisplayName("GET /api/me reports justCreated false for returning users")
    void getMeReturningUser() {
        User user = new User();
        user.setId(3L);
        user.setEmail("old@example.com");
        user.setName("Old User");
        user.setOauthProvider("github");
        user.setTutorialSeen(true);

        OAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of(
                        "id", 3,
                        "login", "oldie",
                        "name", "Old User",
                        "email", "old@example.com"),
                "id");
        OAuth2AuthenticationToken auth =
                new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "github");

        when(oauthUserService.getOrCreateUserResult(any(), eq("github")))
                .thenReturn(new OAuthUserService.GetOrCreateResult(user, false));

        Map<String, Object> json = controller.me(principal, auth);

        assertThat(json.get("tutorialSeen")).isEqualTo(true);
        assertThat(json.get("justCreated")).isEqualTo(false);
    }
}
