package com.nexusplay.controller;

import com.nexusplay.dto.PlatformDtos.*;
import com.nexusplay.model.User;
import com.nexusplay.repository.UserRepository;
import com.nexusplay.service.DashboardService;
import com.nexusplay.service.MapperService;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
  private final UserRepository users;
  private final MapperService mapper;
  private final DashboardService dashboard;

  public ProfileController(UserRepository users, MapperService mapper, DashboardService dashboard) {
    this.users = users;
    this.mapper = mapper;
    this.dashboard = dashboard;
  }

  @GetMapping("/me")
  public UserDto me(Principal principal) {
    return mapper.user(users.findByEmail(principal.getName()).orElseThrow());
  }

  @PutMapping("/me")
  public UserDto update(@RequestBody ProfileUpdateRequest request, Principal principal) {
    User user = users.findByEmail(principal.getName()).orElseThrow();
    user.setDisplayName(request.displayName());
    user.setAvatarUrl(request.avatarUrl());
    user.setBio(request.bio());
    return mapper.user(users.save(user));
  }

  @GetMapping("/dashboard")
  public DashboardDto dashboard(Principal principal) {
    return dashboard.dashboard(principal.getName());
  }
}
