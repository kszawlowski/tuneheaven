package com.wolfrasoft.tuneheaven.stats.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashMap;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.wolfrasoft.tuneheaven.artist.domain.Artist;
import com.wolfrasoft.tuneheaven.artist.repository.ArtistRepository;
import com.wolfrasoft.tuneheaven.config.AppProperties;
import com.wolfrasoft.tuneheaven.stats.domain.AgeGroup;
import com.wolfrasoft.tuneheaven.stats.dto.MonthlyAverageResponse;
import com.wolfrasoft.tuneheaven.song.domain.MusicalKey;
import com.wolfrasoft.tuneheaven.song.domain.Song;
import com.wolfrasoft.tuneheaven.stats.domain.SongAgeKey;
import com.wolfrasoft.tuneheaven.stats.domain.SongAgeStatsEntity;
import com.wolfrasoft.tuneheaven.stats.domain.SongStats;
import com.wolfrasoft.tuneheaven.stats.domain.SongVotesStats;
import com.wolfrasoft.tuneheaven.stats.dto.SongVoteStatsResponse;
import com.wolfrasoft.tuneheaven.stats.domain.TopRatingMusicalKey;
import com.wolfrasoft.tuneheaven.song.repository.SongRepository;
import com.wolfrasoft.tuneheaven.stats.repository.SongStatsRepository;

record AgeRange(int start, int end){};

@Service
public class SongStatsService {

    public final static int DEFAULT_MIN_VOTES_COUNT_FOR_MUSICAL_KEY = 10000;

    @Autowired
    AppProperties appProperties;

    @Autowired
    ArtistRepository artistRepository;

    @Autowired
    SongRepository songRepository;

    @Autowired
    SongStatsRepository songStatsRepository;

    private static final Logger log = LoggerFactory.getLogger(SongStatsService.class);

    @Transactional
    public void loadCsvForDate(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        String formattedDate = date.format(formatter);
        String filename = appProperties.getSongExportPath()+"/tuneheaven-songs-"+formattedDate+".csv";

        Map<SongAgeKey, SongStats> aggregates = new HashMap<>();

        try {
            InputStream is = new FileInputStream(new File(filename));
            Reader reader = new InputStreamReader(is);

            CSVParser parser = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .parse(reader);

            for (CSVRecord record : parser) {
                try {
                String songId = record.get("song_id");
                String songName = record.get("song_name");
                String artistId = record.get("artist_id");
                String artistName = record.get("artist_name");
                String genre = record.get("genre");
                String musicalKey = record.get("musical_key");
                int primaryTempo = Integer.parseInt(record.get("primary_tempo"));

                int rating = Integer.parseInt(record.get("review_rating"));
                int birthYear = Integer.parseInt(record.get("user_birth_year").trim());

                int age = this.birthYearToCurrentAge(birthYear);

                SongAgeKey key = new SongAgeKey(songId, age);

                aggregates
                        .computeIfAbsent(key, k -> new SongStats())
                        .add(songName, rating, artistId, artistName, genre, musicalKey, primaryTempo);
                } catch (Exception e) {
                    log.warn("found invalid record: "+record);
                }
            }
        } catch (FileNotFoundException e) {
            log.warn("import file not found: "+filename);
            return;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        List<Artist> incomingArtists = aggregates.entrySet()
            .stream()
            .map(v -> {
                Artist artist = new Artist();
                artist.setId(UUID.fromString(v.getValue().artistId));
                artist.setName(v.getValue().artistName);
                return artist;
            })
            .distinct()
            .toList();
        artistRepository.saveAll(incomingArtists);

        List<Song> incomingSongs = aggregates.entrySet()
            .stream()
            .map(v -> {
                SongAgeKey key = v.getKey();
                SongStats stats = v.getValue();
                Song song = new Song();
                song.setId(UUID.fromString(key.songId()));
                song.setName(stats.songName);
                song.setPrimaryTempo(stats.primaryTempo);
                song.setGenre(stats.genre);
                song.setMusicalKey(MusicalKey.valueOf(stats.musicalKey));
                Artist artist = new Artist();
                artist.setId(UUID.fromString(stats.artistId));
                song.setArtist(artist);
                return song;
            })
            .distinct()
            .toList();

        songRepository.saveAll(incomingSongs);

        List<SongAgeStatsEntity> entities = aggregates.entrySet()
            .stream()
            .map(entry -> {

                SongAgeKey key = entry.getKey();
                SongStats stats = entry.getValue();

                SongAgeStatsEntity entity = new SongAgeStatsEntity();

                entity.setDate(date);
                entity.setSongId(UUID.fromString(key.songId()));
                entity.setAge(key.age());

                entity.setVoteCount(stats.count);
                entity.setVoteSum(stats.sum);

                return entity;
            })
            .toList();

        songStatsRepository.saveAll(entities);
    }

    @Transactional
    public void loadTodaysCSV(){
        this.loadCsvForDate(LocalDate.now());
    }

    private int birthYearToCurrentAge(int birthYear) {
        return Year.now().getValue() - birthYear;
    }

    @Transactional(readOnly = true)
    public SongVoteStatsResponse countAverage(UUID id, LocalDate since, LocalDate until){
        SongVotesStats songVotesStats = songStatsRepository.countAverage(id, since, until);
        if(songVotesStats.voteSum() < 1) {
            return new SongVoteStatsResponse(0);
        }
        return new SongVoteStatsResponse((double) songVotesStats.voteSum() / (double) songVotesStats.voteCount());
    }

    @Transactional(readOnly = true)
    public List<MonthlyAverageResponse> countAverageForMonthsSpan(UUID songId, YearMonth start, YearMonth end){
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start must not be after end");
        }
        List<MonthlyAverageResponse> result = new ArrayList<MonthlyAverageResponse>();

        for (YearMonth it = start; it.isAfter(end) == false; it = it.plusMonths(1)) {
            result.add(
                new MonthlyAverageResponse(
                    it.toString(),
                    this.countAverage(songId, it.atDay(1), it.atEndOfMonth()).average()
                ));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public List<MonthlyAverageResponse> countAverageThreeMonths(UUID songId){
        YearMonth current = YearMonth.now();
        return this.countAverageForMonthsSpan(songId, current.minusMonths(3), current.minusMonths(1));
    }

    @Transactional(readOnly = true)
    public List<TopRatingMusicalKey> countTopRatedMusicalKey(AgeGroup ageGroup, int minVotesCount){
        YearMonth monthToCheck = YearMonth.now();
        return songStatsRepository.topTrendingMusicKeys(
                ageGroup.min,
                ageGroup.max,
                monthToCheck.atDay(1),
                monthToCheck.atEndOfMonth(),
                minVotesCount
            )
            .stream()
            .limit(3)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TopRatingMusicalKey> countTopRatedMusicalKey(AgeGroup ageGroup){
        return this.countTopRatedMusicalKey(ageGroup, DEFAULT_MIN_VOTES_COUNT_FOR_MUSICAL_KEY);
    }

    @Transactional(readOnly = true)
    public void generateTrendingSongsReport(){
        YearMonth currentMonth = YearMonth.now();
        YearMonth previousMonth = currentMonth.minusMonths(1);
        YearMonth twoMonthsAgo = currentMonth.minusMonths(2);
        List<Object[]> trendingSongs = songStatsRepository.findTrendingSongs(
            twoMonthsAgo.atDay(1),
            previousMonth.atDay(1),
            currentMonth.atDay(1),
            currentMonth.atEndOfMonth(),
            0, 
            100
        );
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMM");
        LocalDate today = LocalDate.now();
        String formattedDate = today.format(formatter);
        String filename = appProperties.getReportExportPath()+"/trending100Songs-"+formattedDate+".csv";

        try (BufferedWriter writer = Files.newBufferedWriter(
            Paths.get(filename),
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING);
            CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            // HEADER
            csv.printRecord(
                "song_name",
                "song_uuid",
                "rating_this_month",
                "rating_previous_month",
                "rating_2months_back"
            );

            for (Object[] row : trendingSongs) {
                csv.printRecord(
                        row[0],
                        row[1],
                        row[2],
                        row[3],
                        row[4]
                );
            }

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Transactional(readOnly = true)
    public void generateLosingSongsReport(){
        YearMonth currentMonth = YearMonth.now();
        YearMonth previousMonth = currentMonth.minusMonths(1);
        YearMonth twoMonthsAgo = currentMonth.minusMonths(2);
        List<Object[]> losingSongs = songStatsRepository.findLosingSongs(
            twoMonthsAgo.atDay(1),
            previousMonth.atDay(1),
            currentMonth.atDay(1),
            currentMonth.atEndOfMonth(),
            -0.4
        );

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMM");
        LocalDate today = LocalDate.now();
        String formattedDate = today.format(formatter);
        String filename = appProperties.getReportExportPath()+"/songs-loosing-"+formattedDate+".csv";

        try (BufferedWriter writer = Files.newBufferedWriter(
            Paths.get(filename),
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING);
            CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            // HEADER
            csv.printRecord(
                "song_name",
                "song_uuid",
                "rating_this_month",
                "rating_previous_month",
                "rating_2months_back"
            );

            for (Object[] row : losingSongs) {
                csv.printRecord(
                        row[0],
                        row[1],
                        row[2],
                        row[3],
                        row[4]
                );
            }

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
