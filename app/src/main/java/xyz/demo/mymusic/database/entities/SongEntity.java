package xyz.demo.mymusic.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Song entity for Room database
 */
@Entity(tableName = "songs")
public class SongEntity {
    
    @PrimaryKey
    @NonNull
    private String id;
    
    private String title;
    private String artistName;
    private String artistId;
    private String albumName;
    private String albumId;
    private String thumbnailUrl;
    private long duration; // in milliseconds
    private boolean liked;
    private boolean downloaded;
    private long playCount;
    private long lastPlayedTime;
    private String videoId;
    private String streamUrl;
    private int bitrate;
    private String mimeType;
    private long createdAt;
    private long updatedAt;
    
    public SongEntity(@NonNull String id) {
        this.id = id;
        this.liked = false;
        this.downloaded = false;
        this.playCount = 0;
        this.lastPlayedTime = 0;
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
    
    public String getAlbumName() {
        return albumName;
    }
    
    public String getAlbumId() {
        return albumId;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public long getDuration() {
        return duration;
    }
    
    public boolean isLiked() {
        return liked;
    }
    
    public boolean isDownloaded() {
        return downloaded;
    }
    
    public long getPlayCount() {
        return playCount;
    }
    
    public long getLastPlayedTime() {
        return lastPlayedTime;
    }
    
    public String getVideoId() {
        return videoId;
    }
    
    public String getStreamUrl() {
        return streamUrl;
    }
    
    public int getBitrate() {
        return bitrate;
    }
    
    public String getMimeType() {
        return mimeType;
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
    
    public void setAlbumName(String albumName) {
        this.albumName = albumName;
    }
    
    public void setAlbumId(String albumId) {
        this.albumId = albumId;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public void setDuration(long duration) {
        this.duration = duration;
    }
    
    public void setLiked(boolean liked) {
        this.liked = liked;
    }
    
    public void setDownloaded(boolean downloaded) {
        this.downloaded = downloaded;
    }
    
    public void setPlayCount(long playCount) {
        this.playCount = playCount;
    }
    
    public void setLastPlayedTime(long lastPlayedTime) {
        this.lastPlayedTime = lastPlayedTime;
    }
    
    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }
    
    public void setStreamUrl(String streamUrl) {
        this.streamUrl = streamUrl;
    }
    
    public void setBitrate(int bitrate) {
        this.bitrate = bitrate;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
