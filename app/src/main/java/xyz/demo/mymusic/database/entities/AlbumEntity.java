package xyz.demo.mymusic.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Album entity for Room database
 */
@Entity(tableName = "albums")
public class AlbumEntity {
    
    @PrimaryKey
    @NonNull
    private String id;
    
    private String title;
    private String artistName;
    private String artistId;
    private String thumbnailUrl;
    private int year;
    private int songCount;
    private String description;
    private String browseId;
    private long createdAt;
    private long updatedAt;
    
    public AlbumEntity(@NonNull String id) {
        this.id = id;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
    
    // Getters
    @NonNull
    public String getId() {
        return id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getArtistName() {
        return artistName;
    }
    
    public String getArtistId() {
        return artistId;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public int getYear() {
        return year;
    }
    
    public int getSongCount() {
        return songCount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getBrowseId() {
        return browseId;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public long getUpdatedAt() {
        return updatedAt;
    }
    
    // Setters
    public void setId(@NonNull String id) {
        this.id = id;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public void setArtistName(String artistName) {
        this.artistName = artistName;
    }
    
    public void setArtistId(String artistId) {
        this.artistId = artistId;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setBrowseId(String browseId) {
        this.browseId = browseId;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
