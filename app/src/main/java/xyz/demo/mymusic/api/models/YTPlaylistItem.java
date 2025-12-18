package xyz.demo.mymusic.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * YouTube Playlist Item from API
 */
public class YTPlaylistItem {
    
    @SerializedName("browseId")
    private String browseId;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("author")
    private String author;
    
    @SerializedName("songCount")
    private int songCount;
    
    @SerializedName("thumbnailUrl")
    private String thumbnailUrl;
    
    public YTPlaylistItem() {
    }
    
    // Getters and Setters
    public String getBrowseId() {
        return browseId;
    }
    
    public void setBrowseId(String browseId) {
        this.browseId = browseId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public int getSongCount() {
        return songCount;
    }
    
    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
}
