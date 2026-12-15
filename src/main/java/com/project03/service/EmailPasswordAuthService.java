package com.project03.service;

import com.project03.model.User;
import com.project03.repository.UserRepository;
import com.project03.security.LocalUserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Email + password sign-up / sign-in. Establishes the same HTTP session cookie
 * OAuth uses so /api/me and protected routes keep working.
 */
@Service
public class EmailPasswordAuthService {

  public static final String PROVIDER_LOCAL = "local";

  private static final Pattern BASIC_EMAIL =
      Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

  private static final int PASSWORD_MIN = 8;
  private static final int PASSWORD_MAX = 72;

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final SecurityContextRepository securityContextRepository =
      new HttpSessionSecurityContextRepository();

  public EmailPasswordAuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public record AuthResult(User user, boolean justCreated) {}

  @Transactional
  public AuthResult signup(
      String name,
      String email,
      String password,
      HttpServletRequest request,
      HttpServletResponse response) {
    String normalizedEmail = normalizeEmail(email);
    String trimmedName = name == null ? "" : name.trim();
    validateSignupFields(trimmedName, normalizedEmail, password);

    Optional<User> existing = userRepository.findByEmailIgnoreCase(normalizedEmail);
    if (existing.isPresent()) {
      User u = existing.get();
      if (u.getPasswordHash() == null || u.getPasswordHash().isBlank()) {
        String provider = u.getOauthProvider() == null ? "GitHub" : displayProvider(u.getOauthProvider());
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "An account with this email already exists. Sign in with " + provider + " instead.");
      }
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Could not create account");
    }

    User user = new User();
    user.setEmail(normalizedEmail);
    user.setName(trimmedName);
    user.setOauthProvider(PROVIDER_LOCAL);
    user.setOauthProviderId(UUID.randomUUID().toString());
    user.setPasswordHash(passwordEncoder.encode(password));
    user.setTutorialSeen(false);
    user = userRepository.save(user);

    establishSession(user, request, response);
    return new AuthResult(user, true);
  }

  @Transactional(readOnly = true)
  public AuthResult login(
      String email,
      String password,
      HttpServletRequest request,
      HttpServletResponse response) {
    String normalizedEmail = normalizeEmail(email);
    if (normalizedEmail == null || password == null || password.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    Optional<User> found = userRepository.findByEmailIgnoreCase(normalizedEmail);
    if (found.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
    User user = found.get();
    String hash = user.getPasswordHash();
    if (hash == null || hash.isBlank() || !passwordEncoder.matches(password, hash)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    establishSession(user, request, response);
    return new AuthResult(user, false);
  }

  public static Map<String, Object> toMeJson(User user, boolean justCreated) {
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("authenticated", true);
    out.put("userId", user.getId());
    out.put("id", user.getId());
    out.put("login", user.getEmail());
    out.put("name", user.getName());
    out.put("email", user.getEmail());
    out.put("avatar_url", user.getAvatarUrl());
    out.put("provider", user.getOauthProvider());
    out.put("emailDeliverable", EmailDeliverability.isDeliverable(user.getEmail()));
    out.put("tutorialSeen", user.isTutorialSeen());
    out.put("justCreated", justCreated);
    return out;
  }

  private void establishSession(User user, HttpServletRequest request, HttpServletResponse response) {
    LocalUserPrincipal principal =
        new LocalUserPrincipal(user.getId(), user.getEmail(), user.getName());
    UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(auth);
    SecurityContextHolder.setContext(context);
    securityContextRepository.saveContext(context, request, response);
  }

  private static void validateSignupFields(String name, String email, String password) {
    if (name == null || name.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
    }
    if (name.length() > 255) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is too long");
    }
    if (email == null || !BASIC_EMAIL.matcher(email).matches()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address");
    }
    String skip = EmailDeliverability.skipReason(email);
    if (skip != null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Use a real inbox — noreply addresses cannot sign up");
    }
    if (password == null || password.length() < PASSWORD_MIN) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Password must be at least " + PASSWORD_MIN + " characters");
    }
    if (password.length() > PASSWORD_MAX) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Password must be at most " + PASSWORD_MAX + " characters");
    }
  }

  public static String normalizeEmail(String email) {
    if (email == null) {
      return null;
    }
    String trimmed = email.trim();
    return trimmed.isEmpty() ? null : trimmed.toLowerCase();
  }

  private static String displayProvider(String oauthProvider) {
    if (oauthProvider == null || oauthProvider.isBlank() || PROVIDER_LOCAL.equalsIgnoreCase(oauthProvider)) {
      return "GitHub";
    }
    String lower = oauthProvider.toLowerCase();
    if ("github".equals(lower)) {
      return "GitHub";
    }
    if ("discord".equals(lower)) {
      return "Discord";
    }
    return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
  }
}
