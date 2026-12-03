package com.project03.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OAuthFinalControllerTest {

  @Test
  @DisplayName("/oauth2/final links back to the configured frontend")
  void linksToFrontend() {
    OAuthFinalController controller = new OAuthFinalController("https://app.example.com/");
    String html = controller.done();
    assertThat(html).contains("https://app.example.com/?oauth=ok");
    assertThat(html).contains("Signed in");
  }
}
