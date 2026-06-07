package com.nexusplay.repository;

import com.nexusplay.model.Score;
import com.nexusplay.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreRepository extends JpaRepository<Score, Long> {
  List<Score> findTop6ByUserOrderByPlayedAtDesc(User user);
  long countByUser(User user);
}
