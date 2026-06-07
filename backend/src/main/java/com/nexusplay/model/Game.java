package com.nexusplay.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "games")
public class Game {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false, unique = true)
  private String slug;

  @Column(nullable = false)
  private String category;

  private String studio;

  @Column(columnDefinition = "TEXT")
  private String description;

  private String coverUrl;
  private String heroUrl;
  private double rating;
  private int plays;
  private boolean featured;
  private boolean active = true;
}
