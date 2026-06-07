package com.nexusplay.service;

import com.nexusplay.dto.PlatformDtos.*;
import com.nexusplay.model.*;
import org.springframework.stereotype.Service;

@Service
public class MapperService {
  public UserDto user(User user) {
    return new UserDto(
        user.getId(),
        user.getUsername(),
        user.getEmail(),
        user.getDisplayName(),
        user.getAvatarUrl(),
        user.getBio(),
        user.getRole(),
        user.isBanned(),
        user.getTotalPoints(),
        user.getLevel(),
        user.getAchievements().stream().map(this::achievement).toList());
  }

  public AchievementDto achievement(Achievement achievement) {
    return new AchievementDto(achievement.getCode(), achievement.getName(), achievement.getDescription(),
        achievement.getIcon(), achievement.getPointsRequired());
  }

  public GameDto game(Game game) {
    return new GameDto(game.getId(), game.getTitle(), game.getSlug(), game.getCategory(), game.getStudio(),
        game.getDescription(), game.getCoverUrl(), game.getHeroUrl(), game.getRating(), game.getPlays(),
        game.isFeatured(), game.isActive());
  }

  public ScoreDto score(Score score) {
    return new ScoreDto(score.getId(), game(score.getGame()), score.getPoints(), score.getPlayedAt());
  }

  public LeaderboardDto leaderboard(LeaderboardEntry entry) {
    return new LeaderboardDto(entry.getRankPosition(), user(entry.getUser()), entry.getPoints(), entry.getPeriod());
  }
}
