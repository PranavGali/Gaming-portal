package com.nexusplay.controller;

import com.nexusplay.dto.PlatformDtos.GameDto;
import com.nexusplay.dto.PlatformDtos.PlayRequest;
import com.nexusplay.service.GameService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/games")
public class GameController {
  private final GameService games;

  public GameController(GameService games) {
    this.games = games;
  }

  @GetMapping
  public List<GameDto> all(@RequestParam(required = false) String q, @RequestParam(required = false) String category) {
    return games.search(q, category);
  }

  @GetMapping("/featured")
  public List<GameDto> featured() {
    return games.featured();
  }

  @GetMapping("/popular")
  public List<GameDto> popular() {
    return games.popular();
  }

  @GetMapping("/{id}")
  public GameDto one(@PathVariable Long id) {
    return games.byId(id);
  }

  @PostMapping("/{id}/play")
  public Map<String, String> play(@PathVariable Long id, @RequestBody PlayRequest request, Principal principal) {
    games.recordPlay(id, principal.getName(), request);
    return Map.of("message", "Session recorded");
  }
}
