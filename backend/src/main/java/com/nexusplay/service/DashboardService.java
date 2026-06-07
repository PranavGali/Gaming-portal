package com.nexusplay.service;

import com.nexusplay.dto.PlatformDtos.DashboardDto;
import com.nexusplay.model.LeaderboardPeriod;
import com.nexusplay.model.User;
import com.nexusplay.repository.GameRepository;
import com.nexusplay.repository.LeaderboardRepository;
import com.nexusplay.repository.ScoreRepository;
import com.nexusplay.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
  private final UserRepository users;
  private final ScoreRepository scores;
  private final GameRepository games;
  private final LeaderboardRepository leaderboards;
  private final MapperService mapper;

  public DashboardService(UserRepository users, ScoreRepository scores, GameRepository games,
      LeaderboardRepository leaderboards, MapperService mapper) {
    this.users = users;
    this.scores = scores;
    this.games = games;
    this.leaderboards = leaderboards;
    this.mapper = mapper;
  }

  public DashboardDto dashboard(String email) {
    User user = users.findByEmail(email).orElseThrow();
    int rank = leaderboards.findTop50ByPeriodOrderByRankPositionAsc(LeaderboardPeriod.GLOBAL).stream()
        .filter(entry -> entry.getUser().getId().equals(user.getId()))
        .findFirst()
        .map(entry -> entry.getRankPosition())
        .orElse(0);
    return new DashboardDto(
        mapper.user(user),
        scores.findTop6ByUserOrderByPlayedAtDesc(user).stream().map(mapper::score).toList(),
        games.findByActiveTrue().stream().limit(4).map(mapper::game).toList(),
        scores.countByUser(user),
        rank);
  }
}
