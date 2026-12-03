package com.project03.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

public final class CookieUtils {

  private CookieUtils() {}

  public static Optional<Cookie> getCookie(HttpServletRequest request, String name) {
    if (request.getCookies() == null) return Optional.empty();
    return Arrays.stream(request.getCookies())
        .filter(c -> c.getName().equals(name))
        .findFirst();
  }

  /**
   * Write an HttpOnly cookie. On HTTPS (or when {@code forceSecure}), uses
   * {@code Secure; SameSite=None} so cross-origin FE↔API OAuth round-trips work.
   * On plain HTTP (local), uses {@code SameSite=Lax} without Secure so localhost works.
   */
  public static void addCookie(
      HttpServletRequest request,
      HttpServletResponse response,
      String name,
      String value,
      int maxAgeSeconds
  ) {
    boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
    ResponseCookie cookie = ResponseCookie.from(name, value)
        .path("/")
        .httpOnly(true)
        .maxAge(Duration.ofSeconds(maxAgeSeconds))
        .secure(secure)
        .sameSite(secure ? "None" : "Lax")
        .build();
    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
  }

  public static void deleteCookie(HttpServletRequest request, HttpServletResponse response, String name) {
    boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
    ResponseCookie cookie = ResponseCookie.from(name, "")
        .path("/")
        .httpOnly(true)
        .maxAge(Duration.ZERO)
        .secure(secure)
        .sameSite(secure ? "None" : "Lax")
        .build();
    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
  }
}
