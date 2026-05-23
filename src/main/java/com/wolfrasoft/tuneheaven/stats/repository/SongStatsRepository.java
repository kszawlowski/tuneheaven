package com.wolfrasoft.tuneheaven.stats.repository;

import com.wolfrasoft.tuneheaven.stats.domain.SongAgeStatsEntity;
import com.wolfrasoft.tuneheaven.stats.domain.SongVotesStats;
import com.wolfrasoft.tuneheaven.stats.domain.TopRatingMusicalKey;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface SongStatsRepository extends JpaRepository<SongAgeStatsEntity, UUID> {

    @Query("""
        select new com.wolfrasoft.tuneheaven.stats.domain.SongVotesStats(
            coalesce(sum(s.voteCount), 0L),
            coalesce(sum(s.voteSum), 0L)
        )
        from SongAgeStatsEntity s
        where s.songId = :songId
            and s.date >= :sinceDate
            and s.date <= :untilDate
    """)
    public SongVotesStats countAverage(
        @Param("songId") UUID songId,
        @Param("sinceDate") LocalDate sinceDate,
        @Param("untilDate") LocalDate untilDate
    );


    @Query("""
        SELECT new com.wolfrasoft.tuneheaven.stats.domain.TopRatingMusicalKey(
            s.musicalKey, 
            (CAST(SUM(sas.voteSum) AS double) / SUM(sas.voteCount))
        )
        FROM Song s
        JOIN SongAgeStatsEntity sas ON s.id = sas.songId
        WHERE s.id IN (
            SELECT subSas.songId
            FROM SongAgeStatsEntity subSas
            WHERE subSas.date BETWEEN :minDate AND :maxDate
            GROUP BY subSas.songId
            HAVING SUM(subSas.voteCount) > :minVotes
        )
        AND sas.date BETWEEN :minDate AND :maxDate
        AND sas.age BETWEEN :minAge AND :maxAge
        GROUP BY s.musicalKey
        ORDER BY (CAST(SUM(sas.voteSum) AS double) / SUM(sas.voteCount)) DESC
    """)
    public List<TopRatingMusicalKey> topTrendingMusicKeys(
        @Param("minAge") int minAge,
        @Param("maxAge") int maxAge,
        @Param("minDate") LocalDate minDate,
        @Param("maxDate") LocalDate maxDate,
        @Param("minVotes") int minVotes
    );

    @Query("""
        select 
            coalesce(sum(s.voteCount), 0)
        from SongAgeStatsEntity s
        where s.date >= :minDate
            and s.date <= :maxDate
    """)
    public int getVotesCountInRange(
        @Param("minDate") LocalDate minDate,
        @Param("maxDate") LocalDate maxDate
    );

    @Query("""
        select 
            coalesce(sum(s.voteCount), 0)
        from SongAgeStatsEntity s
        where s.date >= :startDate
            and s.date <= :endDate
            and s.age <= :maxAge 
            and s.age >= :minAge 
    """)
    public int getVotesCountInRange(
        @Param("minAge") int minAge,
        @Param("maxAge") int maxAge,
        @Param("minDate") LocalDate minDate,
        @Param("maxDate") LocalDate maxDate
    );

    @Query(value = """
    WITH previous_period1 AS (
        SELECT
            song_id,
            SUM(vote_count) AS vote_count,
            SUM(vote_sum) * 1.0
                / NULLIF(SUM(vote_count), 0) AS avg_rating
        FROM song_age_stats
        WHERE date >= :p2Start
          AND date <  :currentStart
        GROUP BY song_id
    ),

    previous_period2 AS (
        SELECT
            song_id,
            SUM(vote_count) AS vote_count,
            SUM(vote_sum) * 1.0
                / NULLIF(SUM(vote_count), 0) AS avg_rating
        FROM song_age_stats
        WHERE date >= :p1Start
          AND date <  :p2Start
        GROUP BY song_id
    ),

    current_period AS (
        SELECT
            song_id,
            SUM(vote_count) AS vote_count,
            SUM(vote_sum) * 1.0
                / NULLIF(SUM(vote_count), 0) AS avg_rating
        FROM song_age_stats
        WHERE date >= :currentStart
          AND date <  :currentEnd
        GROUP BY song_id
    )

    SELECT
        s.name,
        hex(s.id) as songId,
        COALESCE(c.avg_rating, 0.0) AS currentRating,
        COALESCE(p1.avg_rating, 0.0) AS previou1Rating,
        COALESCE(p2.avg_rating, 0.0) AS previou2Rating,

        COALESCE(c.avg_rating, 0.0) - COALESCE(p1.avg_rating, 0.0) AS ratingBump

    FROM previous_period1 p1
    JOIN current_period c
        ON c.song_id = p1.song_id
    JOIN previous_period2 p2
        ON p2.song_id = p1.song_id

    JOIN songs s
        ON s.id = COALESCE(p1.song_id, c.song_id)

    WHERE COALESCE(ratingBump, 0.0) > 0

    ORDER BY ratingBump DESC
    LIMIT :limit;
        """, nativeQuery = true)
    List<Object[]> findTrendingSongs(
            @Param("p1Start") LocalDate p1Start,
            @Param("p2Start") LocalDate p2Start,
            @Param("currentStart") LocalDate currentStart,
            @Param("currentEnd") LocalDate currentEnd,
            @Param("minVotes") long minVotes,
            @Param("limit") int limit
    );

    @Query(value = """
    WITH previous_period1 AS (
        SELECT
            song_id,
            SUM(vote_count) AS vote_count,
            SUM(vote_sum) * 1.0
                / NULLIF(SUM(vote_count), 0) AS avg_rating
        FROM song_age_stats
        WHERE date >= :p2Start
          AND date <  :currentStart
        GROUP BY song_id
    ),

    previous_period2 AS (
        SELECT
            song_id,
            SUM(vote_count) AS vote_count,
            SUM(vote_sum) * 1.0
                / NULLIF(SUM(vote_count), 0) AS avg_rating
        FROM song_age_stats
        WHERE date >= :p1Start
          AND date <  :p2Start
        GROUP BY song_id
    ),

    current_period AS (
        SELECT
            song_id,
            SUM(vote_count) AS vote_count,
            SUM(vote_sum) * 1.0
                / NULLIF(SUM(vote_count), 0) AS avg_rating
        FROM song_age_stats
        WHERE date >= :currentStart
          AND date <  :currentEnd
        GROUP BY song_id
    )

    SELECT
        s.name,
        hex(s.id) as songId,
        COALESCE(c.avg_rating, 0.0) AS currentRating,
        COALESCE(p1.avg_rating, 0.0) AS previou1Rating,
        COALESCE(p2.avg_rating, 0.0) AS previou2Rating,
        COALESCE(c.avg_rating, 0.0) - COALESCE(p1.avg_rating, 0.0) AS ratingBump

    FROM previous_period1 p1
    JOIN current_period c
        ON c.song_id = p1.song_id
    JOIN previous_period2 p2
        ON p2.song_id = p1.song_id

    JOIN songs s
        ON s.id = COALESCE(p1.song_id, c.song_id)

    WHERE COALESCE(ratingBump, 0.0) <= :minLost

    ORDER BY ratingBump ASC
        """, nativeQuery = true)
    List<Object[]> findLosingSongs(
            @Param("p1Start") LocalDate p1Start,
            @Param("p2Start") LocalDate p2Start,
            @Param("currentStart") LocalDate currentStart,
            @Param("currentEnd") LocalDate currentEnd,
            @Param("minLost") double minLost
    );
}
