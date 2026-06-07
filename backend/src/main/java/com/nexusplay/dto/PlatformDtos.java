package com.nexusplay.dto;

import com.nexusplay.model.LeaderboardPeriod;
import com.nexusplay.model.Role;
import java.time.Instant;
import java.util.List;

public class PlatformDtos {
  public record AchievementDto(String code, String name, String description, String icon, int pointsRequired) {}

  public record UserDto(Long id, String username, String email, String displayName, String avatarUrl, String bio,
      Role role, boolean banned, int totalPoints, int level, List<AchievementDto> achievements) {}

  public record ProfileUpdateRequest(String displayName, String avatarUrl, String bio) {}

  public record GameDto(Long id, String title, String slug, String category, String studio, String description,
      String coverUrl, String heroUrl, double rating, int plays, boolean featured, boolean active) {}

  public record ScoreDto(Long id, GameDto game, int points, Instant playedAt) {}

  public record LeaderboardDto(int rank, UserDto user, int points, LeaderboardPeriod period) {}

  public record DashboardDto(UserDto user, List<ScoreDto> recentlyPlayed, List<GameDto> favoriteGames,
      long sessions, int globalRank) {}

  public record PlayRequest(int points) {}

  public record AnalyticsDto(long users, long games, long scores, int totalPlays, List<LeaderboardDto> topPlayers) {}
}
