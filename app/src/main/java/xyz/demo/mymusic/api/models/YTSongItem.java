package xyz.demo.mymusic.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * YouTube Song Item from API
 */
public class YTSongItem {
    
    @SerializedName("videoId")
    private String videoId;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("artists")
    private String artists;
    
    @SerializedName("album")
    private String album;
    
    @SerializedName("duration")
    private long duration;
    
    @SerializedName("thumbnailUrl")
    private String thumbnailUrl;
    
    @SerializedName("explicit")
    private boolean explicit;
    
    public YTSongItem() {
    }
    
    // Getters and Setters
    public String getVideoId() {
        return videoId;
    }
    
    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getArtists() {
        return artists;
    }
    
    public void setArtists(String artists) {
        this.artists = artists;
    }
    
    public String getAlbum() {
        return album;
    }
    
    public void setAlbum(String album) {
        this.album = album;
    }
    
    public long getDuration() {
        return duration;
    }
    
    public void setDuration(long duration) {
        this.duration = duration;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public boolean isExplicit() {
        return explicit;
    }
    
    public void setExplicit(boolean explicit) {
        this.explicit = explicit;
    }
}
