package com.nexusplay.repository;

import com.nexusplay.model.Achievement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {
  List<Achievement> findByPointsRequiredLessThanEqual(int points);
}
