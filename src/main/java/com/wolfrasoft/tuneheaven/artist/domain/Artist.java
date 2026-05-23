package com.wolfrasoft.tuneheaven.artist.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;

@Entity
@Table(name = "artists")
public class Artist {
  @Id
  @Column(nullable = false, updatable = false) // check if it is required
  private UUID id;

  private String name;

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
}
