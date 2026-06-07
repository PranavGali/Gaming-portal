package com.nexusplay.dto;

import com.nexusplay.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
  public record SignupRequest(
      @NotBlank String username,
      @Email String email,
      @NotBlank String password,
      String displayName) {}

  public record LoginRequest(@Email String email, @NotBlank String password) {}

  public record AuthResponse(String token, Long id, String username, String email, String displayName, Role role) {}

  public record ForgotPasswordRequest(@Email String email) {}
}
