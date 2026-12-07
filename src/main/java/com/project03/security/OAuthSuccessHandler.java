package com.project03.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * After a successful OAuth login, redirect straight to the frontend with a
 * stable query flag. No interstitial HTML page — the session cookie is already
 * set by Spring Security before this handler runs.
 */
@Component
public class OAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

  private final String frontendBase;

  public OAuthSuccessHandler(@Value("${frontend.base:http://localhost:8081}") String frontendBase) {
    this.frontendBase = stripTrailingSlash(frontendBase == null ? "http://localhost:8081" : frontendBase.trim());
    setDefaultTargetUrl(this.frontendBase + "/?oauth=ok");
    setAlwaysUseDefaultTargetUrl(true);
  }

  @Override
  public void onAuthenticationSuccess(
      HttpServletRequest request,
      HttpServletResponse response,
      Authentication authentication
  ) throws IOException, ServletException {
    getRedirectStrategy().sendRedirect(request, response, frontendBase + "/?oauth=ok");
    clearAuthenticationAttributes(request);
  }

  String redirectTarget() {
    return frontendBase + "/?oauth=ok";
  }

  private static String stripTrailingSlash(String s) {
    while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
    return s;
  }
}
