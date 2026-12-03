package com.project03.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Landing page after OAuth succeeds. Native WebView keys off this URL prefix;
 * browser tabs get a close-friendly page plus a link/redirect back to the app.
 */
@RestController
public class OAuthFinalController {

  private final String frontendBase;

  public OAuthFinalController(@Value("${frontend.base:http://localhost:8081}") String frontendBase) {
    this.frontendBase = stripTrailingSlash(frontendBase == null ? "http://localhost:8081" : frontendBase.trim());
  }

  @GetMapping("/oauth2/final")
  public String done() {
    String appUrl = frontendBase + "/?oauth=ok";
    String safeHref = escapeHtml(appUrl);
    return """
      <html>
        <head>
          <meta name="viewport" content="width=device-width,initial-scale=1"/>
          <meta http-equiv="refresh" content="1;url=%s"/>
          <title>Signed in</title>
        </head>
        <body style="font-family:sans-serif;padding:16px">
          <h2>Signed in</h2>
          <p>You can return to the GradQuest app.</p>
          <p><a href="%s">Continue in the app</a></p>
          <p><a href="/api/me">View session (/api/me)</a></p>
        </body>
      </html>
      """.formatted(safeHref, safeHref);
  }

  private static String stripTrailingSlash(String s) {
    while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
    return s;
  }

  private static String escapeHtml(String s) {
    return s.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
  }
}
