package com.nexusplay.service;

import com.nexusplay.dto.PlatformDtos.LeaderboardDto;
import com.nexusplay.model.*;
import com.nexusplay.repository.LeaderboardRepository;
import com.nexusplay.repository.UserRepository;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaderboardService {
  private final LeaderboardRepository leaderboards;
  private final UserRepository users;
  private final MapperService mapper;

  public LeaderboardService(LeaderboardRepository leaderboards, UserRepository users, MapperService mapper) {
    this.leaderboards = leaderboards;
    this.users = users;
    this.mapper = mapper;
  }

  public List<LeaderboardDto> entries(LeaderboardPeriod period) {
    refresh();
    return leaderboards.findTop50ByPeriodOrderByRankPositionAsc(period).stream().map(mapper::leaderboard).toList();
  }

  @Transactional
  @Scheduled(fixedDelay = 30000)
  public void refresh() {
    List<User> ranked = users.findAll().stream()
        .filter(user -> !user.isBanned())
        .sorted(Comparator.comparingInt(User::getTotalPoints).reversed())
        .toList();
    leaderboards.deleteAll();
    for (LeaderboardPeriod period : LeaderboardPeriod.values()) {
      for (int i = 0; i < ranked.size(); i++) {
        User user = ranked.get(i);
        LeaderboardEntry entry = new LeaderboardEntry();
        entry.setUser(user);
        entry.setPeriod(period);
        entry.setRankPosition(i + 1);
        int modifier = period == LeaderboardPeriod.WEEKLY ? 3 : period == LeaderboardPeriod.MONTHLY ? 2 : 1;
        entry.setPoints(Math.max(50, user.getTotalPoints() / modifier));
        entry.setUpdatedAt(Instant.now());
        leaderboards.save(entry);
      }
    }
  }
}
