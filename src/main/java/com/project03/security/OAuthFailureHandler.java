package com.project03.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * IMPORTANT:
 * Do NOT include exception messages in redirect URLs.
 * Tomcat will 400 if the URL contains illegal characters.
 *
 * We log the detailed error, and redirect to the frontend with a stable query flag.
 */
@Component
public class OAuthFailureHandler extends SimpleUrlAuthenticationFailureHandler {

  private static final Logger log = LoggerFactory.getLogger(OAuthFailureHandler.class);

  private final String frontendBase;

  public OAuthFailureHandler(@Value("${frontend.base:http://localhost:8081}") String frontendBase) {
    this.frontendBase = stripTrailingSlash(frontendBase == null ? "http://localhost:8081" : frontendBase.trim());
  }

  @Override
  public void onAuthenticationFailure(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException exception
  ) throws IOException, ServletException {

    log.error("OAuth login failed: {}", exception.getMessage(), exception);

    getRedirectStrategy().sendRedirect(request, response, frontendBase + "/?login=failed");
  }

  private static String stripTrailingSlash(String s) {
    while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
    return s;
  }
}
