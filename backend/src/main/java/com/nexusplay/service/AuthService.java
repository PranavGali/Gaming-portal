package com.nexusplay.service;

import com.nexusplay.dto.AuthDtos.*;
import com.nexusplay.model.Role;
import com.nexusplay.model.User;
import com.nexusplay.repository.UserRepository;
import com.nexusplay.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final AuthenticationManager authenticationManager;
  private final UserDetailsService userDetailsService;
  private final JwtService jwtService;

  public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager,
      UserDetailsService userDetailsService, JwtService jwtService) {
    this.users = users;
    this.encoder = encoder;
    this.authenticationManager = authenticationManager;
    this.userDetailsService = userDetailsService;
    this.jwtService = jwtService;
  }

  public AuthResponse signup(SignupRequest request) {
    if (users.existsByEmail(request.email()) || users.existsByUsername(request.username())) {
      throw new IllegalArgumentException("Email or username already exists");
    }
    User user = new User();
    user.setUsername(request.username());
    user.setEmail(request.email());
    user.setDisplayName(request.displayName() == null ? request.username() : request.displayName());
    user.setPassword(encoder.encode(request.password()));
    user.setRole(Role.ROLE_USER);
    users.save(user);
    return response(user);
  }

  public AuthResponse login(LoginRequest request) {
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
    User user = users.findByEmail(request.email()).orElseThrow();
    return response(user);
  }

  private AuthResponse response(User user) {
    String token = jwtService.generateToken(userDetailsService.loadUserByUsername(user.getEmail()));
    return new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(), user.getRole());
  }
}
