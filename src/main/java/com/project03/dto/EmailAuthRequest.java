package com.project03.dto;

/**
 * Body for POST /api/auth/signup and POST /api/auth/login.
 * Signup uses name + email + password; login uses email + password.
 */
public class EmailAuthRequest {

  private String name;
  private String email;
  private String password;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
