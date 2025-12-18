package xyz.demo.mymusic.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Lyrics entity to cache lyrics
 */
@Entity(tableName = "lyrics")
public class LyricsEntity {
    
    @PrimaryKey
    @NonNull
    private String songId;
    
    private String lyrics;
    private String syncedLyrics; // LRC format
    private String source; // "lrclib", "youtube", "musixmatch", etc.
    private long fetchedAt;
    
    public LyricsEntity(@NonNull String songId) {
        this.songId = songId;
        this.fetchedAt = System.currentTimeMillis();
    }
    
    // Getters
    @NonNull
    public String getSongId() {
        return songId;
    }
    
    public String getLyrics() {
        return lyrics;
    }
    
    public String getSyncedLyrics() {
        return syncedLyrics;
    }
    
    public String getSource() {
        return source;
    }
    
    public long getFetchedAt() {
        return fetchedAt;
    }
    
    // Setters
    public void setSongId(@NonNull String songId) {
        this.songId = songId;
    }
    
    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }
    
    public void setSyncedLyrics(String syncedLyrics) {
        this.syncedLyrics = syncedLyrics;
    }
    
    public void setSource(String source) {
        this.source = source;
    }
    
    public void setFetchedAt(long fetchedAt) {
        this.fetchedAt = fetchedAt;
    }
}
