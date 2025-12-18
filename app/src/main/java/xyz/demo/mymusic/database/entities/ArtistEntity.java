package xyz.demo.mymusic.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Artist entity for Room database
 */
@Entity(tableName = "artists")
public class ArtistEntity {
    
    @PrimaryKey
    @NonNull
    private String id;
    
    private String name;
    private String thumbnailUrl;
    private String description;
    private int albumCount;
    private int songCount;
    private int subscriberCount;
    private String browseId;
    private long createdAt;
    private long updatedAt;
    
    public ArtistEntity(@NonNull String id) {
        this.id = id;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
    
    // Getters
    @NonNull
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getAlbumCount() {
        return albumCount;
    }
    
    public int getSongCount() {
        return songCount;
    }
    
    public int getSubscriberCount() {
        return subscriberCount;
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
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setAlbumCount(int albumCount) {
        this.albumCount = albumCount;
    }
    
    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }
    
    public void setSubscriberCount(int subscriberCount) {
        this.subscriberCount = subscriberCount;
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
