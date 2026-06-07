package com.nexusplay.controller;

import com.nexusplay.dto.PlatformDtos.*;
import com.nexusplay.model.LeaderboardPeriod;
import com.nexusplay.model.User;
import com.nexusplay.repository.*;
import com.nexusplay.service.MapperService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final UserRepository users;
  private final GameRepository games;
  private final ScoreRepository scores;
  private final LeaderboardRepository leaderboards;
  private final MapperService mapper;

  public AdminController(UserRepository users, GameRepository games, ScoreRepository scores,
      LeaderboardRepository leaderboards, MapperService mapper) {
    this.users = users;
    this.games = games;
    this.scores = scores;
    this.leaderboards = leaderboards;
    this.mapper = mapper;
  }

  @GetMapping("/users")
  public List<UserDto> users() {
    return users.findAll().stream().map(mapper::user).toList();
  }

  @PostMapping("/users/{id}/ban")
  public UserDto ban(@PathVariable Long id) {
    User user = users.findById(id).orElseThrow();
    user.setBanned(true);
    return mapper.user(users.save(user));
  }

  @PostMapping("/users/{id}/unban")
  public UserDto unban(@PathVariable Long id) {
    User user = users.findById(id).orElseThrow();
    user.setBanned(false);
    return mapper.user(users.save(user));
  }

  @GetMapping("/games")
  public List<GameDto> games() {
    return games.findAll().stream().map(mapper::game).toList();
  }

  @PostMapping("/games")
  public GameDto saveGame(@RequestBody GameDto dto) {
    com.nexusplay.model.Game game = new com.nexusplay.model.Game();
    game.setTitle(dto.title());
    game.setSlug(dto.slug());
    game.setCategory(dto.category());
    game.setStudio(dto.studio());
    game.setDescription(dto.description());
    game.setCoverUrl(dto.coverUrl());
    game.setHeroUrl(dto.heroUrl());
    game.setRating(dto.rating());
    game.setFeatured(dto.featured());
    game.setActive(true);
    return mapper.game(games.save(game));
  }

  @GetMapping("/analytics")
  public AnalyticsDto analytics() {
    int totalPlays = games.findAll().stream().mapToInt(com.nexusplay.model.Game::getPlays).sum();
    List<LeaderboardDto> top = leaderboards.findTop50ByPeriodOrderByRankPositionAsc(LeaderboardPeriod.GLOBAL)
        .stream().limit(5).map(mapper::leaderboard).toList();
    return new AnalyticsDto(users.count(), games.count(), scores.count(), totalPlays, top);
  }
}
