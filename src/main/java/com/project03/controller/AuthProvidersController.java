package com.project03.controller;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Public list of OAuth providers actually registered for this process.
 * Discord is omitted when {@code DISCORD_CLIENT_ID}/{@code DISCORD_CLIENT_SECRET} are unset.
 */
@RestController
public class AuthProvidersController {

  private final ClientRegistrationRepository registrations;
  private final Environment environment;

  public AuthProvidersController(ClientRegistrationRepository registrations, Environment environment) {
    this.registrations = registrations;
    this.environment = environment;
  }

  @GetMapping("/api/auth/providers")
  public Map<String, Object> providers() {
    List<String> ids = new ArrayList<>();
    if (registrations instanceof Iterable<?> iterable) {
      for (Object item : iterable) {
        if (item instanceof ClientRegistration reg) {
          String id = reg.getRegistrationId();
          if (id != null && !"dev".equalsIgnoreCase(id)) {
            ids.add(id.toLowerCase());
          }
        }
      }
    } else {
      for (String id : List.of("github", "discord")) {
        try {
          if (registrations.findByRegistrationId(id) != null) {
            ids.add(id);
          }
        } catch (Exception ignored) {
          // not registered
        }
      }
    }

    Map<String, Object> out = new LinkedHashMap<>();
    out.put("providers", ids);
    // FE still gates the button on EXPO_PUBLIC_DEV_LOGIN; this mirrors whether the route exists.
    out.put("devLoginAvailable", environment.acceptsProfiles(Profiles.of("dev")));
    return out;
  }
}
