package com.wolfrasoft.tuneheaven.stats.domain;

public class SongStats {

    public String songName;
    public String artistName;
    public String artistId;
    public String genre;
    public String musicalKey;
    public int primaryTempo;
    public long count;
    public long sum;

    public void add(
            String name,
            int rating,
            String artistId,
            String artistName,
            String genre,
            String musicalKey,
            int primaryTempo
    ) {
        this.songName = name;
        this.artistId = artistId;
        this.artistName = artistName;
        this.genre = genre;
        this.musicalKey = musicalKey;
        this.primaryTempo = primaryTempo;
        this.count++;
        this.sum += rating;
    }
}
