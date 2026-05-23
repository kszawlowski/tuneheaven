package com.wolfrasoft.tuneheaven.artist.repository;

import com.wolfrasoft.tuneheaven.artist.domain.Artist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, UUID> {

    @Modifying
    @Query(value = """
        INSERT INTO artists (id, name)
        VALUES (:id, :name)
        ON CONFLICT (id) DO NOTHING
        """, nativeQuery = true)
    void insertIgnore(@Param("id") UUID id,
                      @Param("name") String name);

    default void insertBatchIgnore(List<Artist> artists) {
        for (Artist a : artists) {
            insertIgnore(a.getId(), a.getName());
        }
    }
}
