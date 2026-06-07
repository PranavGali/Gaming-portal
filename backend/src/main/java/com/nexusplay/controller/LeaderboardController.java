package com.nexusplay.controller;

import com.nexusplay.dto.PlatformDtos.LeaderboardDto;
import com.nexusplay.model.LeaderboardPeriod;
import com.nexusplay.service.LeaderboardService;
import java.io.IOException;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/leaderboards")
public class LeaderboardController {
  private final LeaderboardService leaderboard;

  public LeaderboardController(LeaderboardService leaderboard) {
    this.leaderboard = leaderboard;
  }

  @GetMapping("/global")
  public List<LeaderboardDto> global() {
    return leaderboard.entries(LeaderboardPeriod.GLOBAL);
  }

  @GetMapping("/weekly")
  public List<LeaderboardDto> weekly() {
    return leaderboard.entries(LeaderboardPeriod.WEEKLY);
  }

  @GetMapping("/monthly")
  public List<LeaderboardDto> monthly() {
    return leaderboard.entries(LeaderboardPeriod.MONTHLY);
  }

  @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter stream() throws IOException {
    SseEmitter emitter = new SseEmitter(120000L);
    emitter.send(SseEmitter.event().name("leaderboard").data(global()));
    return emitter;
  }
}
