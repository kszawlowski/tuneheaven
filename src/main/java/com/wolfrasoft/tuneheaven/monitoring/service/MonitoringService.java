package com.wolfrasoft.tuneheaven.monitoring.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Array;
import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import com.wolfrasoft.tuneheaven.stats.repository.SongStatsRepository;
import com.wolfrasoft.tuneheaven.alert.service.AlertService;
import com.wolfrasoft.tuneheaven.alert.AlertEvents;
import com.wolfrasoft.tuneheaven.config.AppProperties;

@Service
public class MonitoringService {

    public final static int VOLUME_ALERTING_TRESHOLD = 100000;
    public final static int VOLUME_ALERTING_MAX_AGE = 40;
    public final static int YOUTH_VOLUME_ALERTING_TRESHOLD = 30000;
    public final static int YOUTH_VOLUME_ALERTING_MAX_AGE = 25;

    @Autowired
    SongStatsRepository songStatsRepository;

    @Autowired
    AlertService alertService;

    public void runUserbaseMonitoring1(){
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        int last7DayVotes = this.songStatsRepository.getVotesCountInRange(
            0,
            VOLUME_ALERTING_MAX_AGE,
            startDate,
            endDate
        );
        if(last7DayVotes < VOLUME_ALERTING_TRESHOLD){
            alertService.notifyEvent(AlertEvents.UNDER_40_YEARS_ACTIVITY_LOW);
            return;
        }

        endDate = startDate;
        startDate = endDate.minusDays(7);
        int previous7DayVotes = this.songStatsRepository.getVotesCountInRange(
            0,
            VOLUME_ALERTING_MAX_AGE,
            startDate,
            endDate
        );
        if(previous7DayVotes > 0 && (double) last7DayVotes / (double) previous7DayVotes < 0.97) {
            alertService.notifyEvent(AlertEvents.UNDER_40_YEARS_ACTIVITY_LOW);
        }

    }

    public void runUserbaseMonitoring2(){
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        int last7DayVotes = this.songStatsRepository.getVotesCountInRange(
            0,
            YOUTH_VOLUME_ALERTING_MAX_AGE,
            startDate,
            endDate
        );
        if(last7DayVotes < YOUTH_VOLUME_ALERTING_TRESHOLD){
            alertService.notifyEvent(AlertEvents.UNDER_25_YEARS_ACTIVITY_LOW);
        }
    }

}
