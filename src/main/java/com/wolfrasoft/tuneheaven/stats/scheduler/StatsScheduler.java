package com.wolfrasoft.tuneheaven.stats.scheduler;

import com.wolfrasoft.tuneheaven.stats.service.DailyRoutineService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class StatsScheduler {

    @Autowired
    DailyRoutineService dailyRoutineService;

    @Scheduled(cron = "0 0 23 * * *")
    public void performDailyRoutine() {
        dailyRoutineService.performDailyRoutine();
    }
}
