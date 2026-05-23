package com.wolfrasoft.tuneheaven.stats.service;

import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DailyRoutineService {

    @Autowired
    SongStatsService songStatsService;

    public void performDailyRoutine() {
        this.songStatsService.loadTodaysCSV();

        if (this.isLastDayOfMonth()) {
            this.songStatsService.generateTrendingSongsReport();
            this.songStatsService.generateLosingSongsReport();
        }
    }

    private boolean isLastDayOfMonth() {
        LocalDate today = LocalDate.now();
        YearMonth yearMonth = YearMonth.from(today);
        LocalDate lastDayOfMonth = yearMonth.atEndOfMonth();
        return today.equals(lastDayOfMonth);
    }

}
