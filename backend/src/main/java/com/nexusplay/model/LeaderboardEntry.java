package com.nexusplay.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "leaderboards")
public class LeaderboardEntry {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private User user;

  @Enumerated(EnumType.STRING)
  private LeaderboardPeriod period;

  private int points;
  private int rankPosition;
  private Instant updatedAt = Instant.now();
}
