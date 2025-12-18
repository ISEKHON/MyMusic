package xyz.demo.mymusic.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * YouTube Album Item from API
 */
public class YTAlbumItem {
    
    @SerializedName("browseId")
    private String browseId;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("artists")
    private String artists;
    
    @SerializedName("year")
    private int year;
    
    @SerializedName("thumbnailUrl")
    private String thumbnailUrl;
    
    @SerializedName("explicit")
    private boolean explicit;
    
    public YTAlbumItem() {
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
    
    public String getArtists() {
        return artists;
    }
    
    public void setArtists(String artists) {
        this.artists = artists;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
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
