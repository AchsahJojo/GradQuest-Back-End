package com.project03.controller;

import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

  private final ClientRegistrationRepository registrations;

  public HomeController(ClientRegistrationRepository registrations) {
    this.registrations = registrations;
  }

  @GetMapping("/")
  public String index() {
    StringBuilder links = new StringBuilder();
    if (registrations instanceof Iterable<?> iterable) {
      for (Object item : iterable) {
        if (item instanceof ClientRegistration reg) {
          String id = reg.getRegistrationId();
          String name = reg.getClientName() != null ? reg.getClientName() : id;
          links.append("<p><a href=\"/oauth2/authorization/")
              .append(id)
              .append("\">Login with ")
              .append(escape(name))
              .append("</a></p>\n");
        }
      }
    }
    if (links.isEmpty()) {
      links.append("<p>No OAuth providers are registered.</p>\n");
    }
    return """
      <html>
        <head><title>GradQuest API</title></head>
        <body style="font-family: sans-serif;">
          <h1>GradQuest API</h1>
          %s
          <p>Check auth status: <a href="/api/me">/api/me</a></p>
          <p>Providers JSON: <a href="/api/auth/providers">/api/auth/providers</a></p>
        </body>
      </html>
      """.formatted(links);
  }

  private static String escape(String s) {
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }
}
