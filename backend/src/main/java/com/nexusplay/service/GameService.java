package com.nexusplay.service;

import com.nexusplay.dto.PlatformDtos.GameDto;
import com.nexusplay.dto.PlatformDtos.PlayRequest;
import com.nexusplay.model.*;
import com.nexusplay.repository.*;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameService {
  private final GameRepository games;
  private final UserRepository users;
  private final ScoreRepository scores;
  private final AchievementRepository achievements;
  private final MapperService mapper;

  public GameService(GameRepository games, UserRepository users, ScoreRepository scores,
      AchievementRepository achievements, MapperService mapper) {
    this.games = games;
    this.users = users;
    this.scores = scores;
    this.achievements = achievements;
    this.mapper = mapper;
  }

  public List<GameDto> search(String q, String category) {
    String title = q == null ? "" : q;
    String cat = category == null || category.equalsIgnoreCase("All") ? "" : category;
    return games.findByTitleContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndActiveTrue(title, cat)
        .stream().map(mapper::game).toList();
  }

  public List<GameDto> featured() {
    return games.findByFeaturedTrueAndActiveTrue().stream().map(mapper::game).toList();
  }

  public GameDto byId(Long id) {
    return mapper.game(games.findById(id).orElseThrow());
  }

  @Transactional
  public void recordPlay(Long gameId, String email, PlayRequest request) {
    User user = users.findByEmail(email).orElseThrow();
    Game game = games.findById(gameId).orElseThrow();
    int points = Math.max(10, request.points());

    Score score = new Score();
    score.setGame(game);
    score.setUser(user);
    score.setPoints(points);
    score.setPlayedAt(Instant.now());
    scores.save(score);

    game.setPlays(game.getPlays() + 1);
    user.setTotalPoints(user.getTotalPoints() + points);
    user.setLevel(Math.max(1, user.getTotalPoints() / 1000 + 1));
    user.getAchievements().addAll(achievements.findByPointsRequiredLessThanEqual(user.getTotalPoints()));
  }

  public List<GameDto> popular() {
    return games.findByActiveTrue().stream()
        .sorted(Comparator.comparingInt(Game::getPlays).reversed())
        .limit(8)
        .map(mapper::game)
        .toList();
  }
}
