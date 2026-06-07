package com.nexusplay.config;

import com.nexusplay.model.*;
import com.nexusplay.repository.*;
import com.nexusplay.service.LeaderboardService;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
  @Bean
  CommandLineRunner seedData(UserRepository users, GameRepository games, ScoreRepository scores,
      AchievementRepository achievements, PasswordEncoder encoder, LeaderboardService leaderboard) {
    return args -> {
      if (users.count() > 0) {
        leaderboard.refresh();
        return;
      }

      Achievement firstBlood = achievement("FIRST_WIN", "First Victory", "Complete your first ranked session.", "Trophy", 100);
      Achievement sharpshooter = achievement("SHARPSHOOTER", "Sharpshooter", "Earn 2,500 lifetime points.", "Crosshair", 2500);
      Achievement legend = achievement("LEGEND", "Arena Legend", "Reach 7,500 lifetime points.", "Crown", 7500);
      achievements.saveAll(List.of(firstBlood, sharpshooter, legend));

      User admin = user("admin", "admin@nexusplay.dev", "Admin@123", "Studio Admin", Role.ROLE_ADMIN, 9800, encoder);
      User nova = user("nova", "nova@nexusplay.dev", "Player@123", "Nova Striker", Role.ROLE_USER, 6420, encoder);
      User pulse = user("pulse", "pulse@nexusplay.dev", "Player@123", "Pulse Runner", Role.ROLE_USER, 5160, encoder);
      User vega = user("vega", "vega@nexusplay.dev", "Player@123", "Vega Prime", Role.ROLE_USER, 3910, encoder);
      User drift = user("drift", "drift@nexusplay.dev", "Player@123", "Drift Zero", Role.ROLE_USER, 2480, encoder);
      users.saveAll(List.of(admin, nova, pulse, vega, drift));

      List<Game> seededGames = List.of(
          game("Neon Rift", "neon-rift", "Shooter", "NexusPlay", "A tactical sci-fi arena shooter with luminous maps, squads, and ranked seasons.", "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&w=1600&q=80", 4.9, 18420, true),
          game("Void Racers", "void-racers", "Racing", "Vector Forge", "Anti-gravity racing through black-hole tunnels and orbital city circuits.", "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1552820728-8b83bb6b773f?auto=format&fit=crop&w=1600&q=80", 4.8, 13780, true),
          game("Cyber Siege", "cyber-siege", "Strategy", "HexLab", "Build a neon command grid, defend nodes, and raid enemy data vaults.", "https://images.unsplash.com/photo-1560253023-3ec5d502959f?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1547394765-185e1e68f34e?auto=format&fit=crop&w=1600&q=80", 4.7, 9820, true),
          game("Starbound Arena", "starbound-arena", "MOBA", "Orbit Nine", "Hero-based cosmic battles with relic builds and fast objective control.", "https://images.unsplash.com/photo-1519669556878-63bdad8a1a49?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1614728263952-84ea256f9679?auto=format&fit=crop&w=1600&q=80", 4.6, 11200, false),
          game("Dungeon.exe", "dungeon-exe", "RPG", "Night Packet", "A roguelite RPG where cursed code mutates every dungeon run.", "https://images.unsplash.com/photo-1535223289827-42f1e9919769?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=1600&q=80", 4.5, 7650, false),
          game("Mecha Protocol", "mecha-protocol", "Action", "Iron Cloud", "Customize colossal mechs and execute co-op operations across a ruined megacity.", "https://images.unsplash.com/photo-1605979399824-51f7a7f5b9f1?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1551103782-8ab07afd45c1?auto=format&fit=crop&w=1600&q=80", 4.4, 6890, false));
      games.saveAll(seededGames);

      scores.saveAll(List.of(
          score(nova, seededGames.get(0), 820),
          score(nova, seededGames.get(1), 760),
          score(pulse, seededGames.get(2), 690),
          score(vega, seededGames.get(3), 580),
          score(drift, seededGames.get(4), 430),
          score(admin, seededGames.get(5), 990)));

      users.findAll().forEach(user -> {
        user.getAchievements().addAll(achievements.findByPointsRequiredLessThanEqual(user.getTotalPoints()));
        users.save(user);
      });
      leaderboard.refresh();
    };
  }

  private User user(String username, String email, String password, String display, Role role, int points,
      PasswordEncoder encoder) {
    User user = new User();
    user.setUsername(username);
    user.setEmail(email);
    user.setPassword(encoder.encode(password));
    user.setDisplayName(display);
    user.setAvatarUrl("https://api.dicebear.com/8.x/bottts-neutral/svg?seed=" + username);
    user.setBio("Competitive player on the NexusPlay network.");
    user.setRole(role);
    user.setTotalPoints(points);
    user.setLevel(points / 1000 + 1);
    return user;
  }

  private Game game(String title, String slug, String category, String studio, String description, String cover,
      String hero, double rating, int plays, boolean featured) {
    Game game = new Game();
    game.setTitle(title);
    game.setSlug(slug);
    game.setCategory(category);
    game.setStudio(studio);
    game.setDescription(description);
    game.setCoverUrl(cover);
    game.setHeroUrl(hero);
    game.setRating(rating);
    game.setPlays(plays);
    game.setFeatured(featured);
    game.setActive(true);
    return game;
  }

  private Achievement achievement(String code, String name, String description, String icon, int points) {
    Achievement achievement = new Achievement();
    achievement.setCode(code);
    achievement.setName(name);
    achievement.setDescription(description);
    achievement.setIcon(icon);
    achievement.setPointsRequired(points);
    return achievement;
  }

  private Score score(User user, Game game, int points) {
    Score score = new Score();
    score.setUser(user);
    score.setGame(game);
    score.setPoints(points);
    return score;
  }
}
