package com.wolfrasoft.tuneheaven.monitoring.scheduler;

import com.wolfrasoft.tuneheaven.monitoring.service.MonitoringService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class MonitoringScheduler {

    @Autowired
    MonitoringService monitoringService;

    @Scheduled(cron = "0 0 17 * * FRI")
    public void performDailyRoutine() {
        monitoringService.runUserbaseMonitoring1();
        monitoringService.runUserbaseMonitoring2();
    }
}
