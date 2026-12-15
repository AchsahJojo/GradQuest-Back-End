package com.project03.controller;

import com.project03.dto.EmailAuthRequest;
import com.project03.service.AuthRateLimiter;
import com.project03.service.EmailPasswordAuthService;
import com.project03.service.EmailPasswordAuthService.AuthResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
public class AuthController {

  private final EmailPasswordAuthService authService;
  private final AuthRateLimiter rateLimiter;

  public AuthController(EmailPasswordAuthService authService, AuthRateLimiter rateLimiter) {
    this.authService = authService;
    this.rateLimiter = rateLimiter;
  }

  @PostMapping("/api/auth/signup")
  public ResponseEntity<?> signup(
      @RequestBody(required = false) EmailAuthRequest body,
      HttpServletRequest request,
      HttpServletResponse response) {
    enforceRateLimit(request, body == null ? null : body.getEmail());
    if (body == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email, and password are required");
    }
    AuthResult result =
        authService.signup(body.getName(), body.getEmail(), body.getPassword(), request, response);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(EmailPasswordAuthService.toMeJson(result.user(), result.justCreated()));
  }

  @PostMapping("/api/auth/login")
  public ResponseEntity<?> login(
      @RequestBody(required = false) EmailAuthRequest body,
      HttpServletRequest request,
      HttpServletResponse response) {
    enforceRateLimit(request, body == null ? null : body.getEmail());
    if (body == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
    AuthResult result =
        authService.login(body.getEmail(), body.getPassword(), request, response);
    return ResponseEntity.ok(EmailPasswordAuthService.toMeJson(result.user(), result.justCreated()));
  }

  private void enforceRateLimit(HttpServletRequest request, String email) {
    String ip = clientIp(request);
    String emailPart = email == null ? "" : email.trim().toLowerCase();
    if (!rateLimiter.tryAcquire(ip + ":" + emailPart)) {
      throw new ResponseStatusException(
          HttpStatus.TOO_MANY_REQUESTS, "Too many attempts. Try again later.");
    }
  }

  private static String clientIp(HttpServletRequest request) {
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
      return forwarded.split(",")[0].trim();
    }
    return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
  }
}
