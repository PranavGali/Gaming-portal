package com.nexusplay.repository;

import com.nexusplay.model.Game;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {
  List<Game> findByActiveTrue();
  List<Game> findByFeaturedTrueAndActiveTrue();
  List<Game> findByTitleContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndActiveTrue(String title, String category);
}
