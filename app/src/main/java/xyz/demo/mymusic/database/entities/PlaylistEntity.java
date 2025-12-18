package xyz.demo.mymusic.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Playlist entity for Room database
 */
@Entity(tableName = "playlists")
public class PlaylistEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String name;
    private String description;
    private String thumbnailUrl;
    private long createdAt;
    private long modifiedAt;
    private int songCount;
    private boolean isLocal; // true for local playlists, false for YouTube playlists
    private String browseId; // For YouTube playlists
    
    public PlaylistEntity() {
        this.createdAt = System.currentTimeMillis();
        this.modifiedAt = System.currentTimeMillis();
        this.isLocal = true;
    }
    
    // Getters
    public long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public long getModifiedAt() {
        return modifiedAt;
    }
    
    public int getSongCount() {
        return songCount;
    }
    
    public boolean isLocal() {
        return isLocal;
    }
    
    public String getBrowseId() {
        return browseId;
    }
    
    // Setters
    public void setId(long id) {
        this.id = id;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setModifiedAt(long modifiedAt) {
        this.modifiedAt = modifiedAt;
    }
    
    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }
    
    public void setLocal(boolean local) {
        isLocal = local;
    }
    
    public void setBrowseId(String browseId) {
        this.browseId = browseId;
    }
}
