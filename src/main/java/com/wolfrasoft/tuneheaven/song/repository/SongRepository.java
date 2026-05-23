package com.wolfrasoft.tuneheaven.song.repository;

import com.wolfrasoft.tuneheaven.song.domain.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SongRepository extends JpaRepository<Song, UUID> {

    @Modifying
    @Query(value = """
        INSERT INTO songs (id, name)
        VALUES (:id, :name)
        ON CONFLICT (id) DO NOTHING
        """, nativeQuery = true)
    void insertIgnore(@Param("id") UUID id,
                      @Param("name") String name);

    default void insertBatchIgnore(List<Song> songs) {
        for (Song a : songs) {
            insertIgnore(a.getId(), a.getName());
        }
    }
}
