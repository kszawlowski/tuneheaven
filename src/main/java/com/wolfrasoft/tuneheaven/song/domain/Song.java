package com.wolfrasoft.tuneheaven.song.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import com.wolfrasoft.tuneheaven.artist.domain.Artist;

@Entity
@Table(name = "songs")
public class Song {
  @Id
  @Column(nullable = false, updatable = false)
  private UUID id;

  private String name;

  private String genre;

  private int primaryTempo;

  @Enumerated(EnumType.STRING)
  private MusicalKey musicalKey;

  @ManyToOne(optional = false)
  @JoinColumn(name = "artist_id")
  private Artist artist;

  public UUID getId() {
      
      return id;
  }

  public void setId(UUID id) {
      this.id = id;
  }

  public String getName() {
      return this.name;
  }

  public void setName(String name) {
      this.name = name;
  }

  public String getGenre() {
      return this.genre;
  }

  public void setGenre(String genre) {
      this.genre = genre;
  }

  public int getPrimaryTempo() {
      return this.primaryTempo;
  }

  public void setPrimaryTempo(int primaryTempo) {
      this.primaryTempo = primaryTempo;
  }

  public MusicalKey getMusicalKey() {
      return this.musicalKey;
  }

  public void setMusicalKey(MusicalKey musicalKey) {
      this.musicalKey = musicalKey;
  }

  public Artist getArtist(){
      return this.artist;
  }

  public void setArtist(Artist artist){
      this.artist = artist;
  }
}
