package com.nexusplay.repository;

import com.nexusplay.model.LeaderboardEntry;
import com.nexusplay.model.LeaderboardPeriod;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {
  List<LeaderboardEntry> findTop50ByPeriodOrderByRankPositionAsc(LeaderboardPeriod period);
}
