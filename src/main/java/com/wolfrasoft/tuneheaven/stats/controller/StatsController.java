package com.wolfrasoft.tuneheaven.stats.controller;

import com.wolfrasoft.tuneheaven.alert.AlertEvents;
import com.wolfrasoft.tuneheaven.alert.service.AlertService;
import com.wolfrasoft.tuneheaven.monitoring.service.MonitoringService;
import com.wolfrasoft.tuneheaven.stats.domain.AgeGroup;
import com.wolfrasoft.tuneheaven.stats.dto.MonthlyAverageResponse;
import com.wolfrasoft.tuneheaven.stats.dto.SongVoteStatsResponse;
import com.wolfrasoft.tuneheaven.stats.domain.TopRatingMusicalKey;
import com.wolfrasoft.tuneheaven.stats.service.SongStatsService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@RestController
@RequestMapping(path="/api")
public class StatsController {

  @Autowired
  private SongStatsService songStatsService;

  @Autowired
  private AlertService alertService;

  @Autowired
  MonitoringService monitoringService;

  @GetMapping(path="/{id}/avg")
  public @ResponseBody SongVoteStatsResponse getAvg(
          @PathVariable UUID id,
          @RequestParam 
          @DateTimeFormat(pattern = "yyyyMMdd")
          LocalDate since,
          @RequestParam 
          @DateTimeFormat(pattern = "yyyyMMdd")
          LocalDate until 
  ) {
      return this.songStatsService.countAverage(id, since, until);
  }

  @GetMapping(path="/{id}/avg-three-months")
  public @ResponseBody List<MonthlyAverageResponse> getAvg(
          @PathVariable UUID id
  ) {
      return this.songStatsService.countAverageThreeMonths(id);
  }

  @GetMapping(path="/stats/{ageGroup}/musical-key")
  public @ResponseBody List<TopRatingMusicalKey> getMusicalKeyStats(
          @PathVariable AgeGroup ageGroup
  ) {
      return this.songStatsService.countTopRatedMusicalKey(ageGroup);
  }

  // kszawlowski: all endpoints below are for testing purposes only

  @GetMapping(path="/perform-routine")
  public @ResponseBody String performRoutine() {
      this.songStatsService.loadTodaysCSV();
      return "200";
  }

  @GetMapping(path="/load-csv")
  public @ResponseBody String loadCsv(
          @RequestParam 
          @DateTimeFormat(pattern = "yyyyMMdd")
          LocalDate date
  ) {
      this.songStatsService.loadCsvForDate(date);
      return "200";
  }

  @GetMapping(path="/alert-40")
  public @ResponseBody String alert40() {
      alertService.notifyEvent(AlertEvents.UNDER_40_YEARS_ACTIVITY_LOW);
      return "200";
  }

  @GetMapping(path="/alert-25")
  public @ResponseBody String alert25() {
      alertService.notifyEvent(AlertEvents.UNDER_25_YEARS_ACTIVITY_LOW);
      return "200";
  }

  @GetMapping(path="/generate-trending-songs")
  public @ResponseBody String generateTrendingSongs() {
      this.songStatsService.generateTrendingSongsReport();
      return "200";
  }

  @GetMapping(path="/generate-losing-songs")
  public @ResponseBody String generateLosingSongs() {
      this.songStatsService.generateLosingSongsReport();
      return "200";
  }

}
