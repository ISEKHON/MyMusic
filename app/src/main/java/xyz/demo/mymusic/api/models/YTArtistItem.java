package xyz.demo.mymusic.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * YouTube Artist Item from API
 */
public class YTArtistItem {
    
    @SerializedName("browseId")
    private String browseId;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("thumbnailUrl")
    private String thumbnailUrl;
    
    @SerializedName("subscribers")
    private String subscribers;
    
    public YTArtistItem() {
    }
    
    // Getters and Setters
    public String getBrowseId() {
        return browseId;
    }
    
    public void setBrowseId(String browseId) {
        this.browseId = browseId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public String getSubscribers() {
        return subscribers;
    }
    
    public void setSubscribers(String subscribers) {
        this.subscribers = subscribers;
    }
}
