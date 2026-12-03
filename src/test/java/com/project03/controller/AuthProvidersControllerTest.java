package com.project03.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

class AuthProvidersControllerTest {

  @Test
  @DisplayName("GET /api/auth/providers lists registered OAuth ids only")
  void listsGithubOnlyWhenDiscordMissing() {
    ClientRegistration github = ClientRegistration.withRegistrationId("github")
        .clientId("id")
        .clientSecret("secret")
        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
        .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
        .authorizationUri("https://github.com/login/oauth/authorize")
        .tokenUri("https://github.com/login/oauth/access_token")
        .userInfoUri("https://api.github.com/user")
        .userNameAttributeName("id")
        .clientName("GitHub")
        .build();

    Environment env = mock(Environment.class);
    when(env.acceptsProfiles(org.springframework.core.env.Profiles.of("dev"))).thenReturn(false);

    AuthProvidersController controller =
        new AuthProvidersController(new InMemoryClientRegistrationRepository(List.of(github)), env);

    Map<String, Object> body = controller.providers();

    assertThat(body.get("providers")).isEqualTo(List.of("github"));
    assertThat(body.get("devLoginAvailable")).isEqualTo(false);
  }
}
