package xyz.demo.mymusic.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Home Page Response from YouTube Music API
 */
public class HomePageResponse {
    
    @SerializedName("quickPicks")
    private List<YTSongItem> quickPicks;
    
    @SerializedName("forgottenFavorites")
    private List<YTSongItem> forgottenFavorites;
    
    @SerializedName("recommendations")
    private List<YTSongItem> recommendations;
    
    @SerializedName("newReleases")
    private List<YTAlbumItem> newReleases;
    
    @SerializedName("playlists")
    private List<YTPlaylistItem> playlists;
    
    @SerializedName("continuation")
    private String continuation;
    
    public HomePageResponse() {
    }
    
    // Getters and Setters
    public List<YTSongItem> getQuickPicks() {
        return quickPicks;
    }
    
    public void setQuickPicks(List<YTSongItem> quickPicks) {
        this.quickPicks = quickPicks;
    }
    
    public List<YTSongItem> getForgottenFavorites() {
        return forgottenFavorites;
    }
    
    public void setForgottenFavorites(List<YTSongItem> forgottenFavorites) {
        this.forgottenFavorites = forgottenFavorites;
    }
    
    public List<YTSongItem> getRecommendations() {
        return recommendations;
    }
    
    public void setRecommendations(List<YTSongItem> recommendations) {
        this.recommendations = recommendations;
    }
    
    public List<YTAlbumItem> getNewReleases() {
        return newReleases;
    }
    
    public void setNewReleases(List<YTAlbumItem> newReleases) {
        this.newReleases = newReleases;
    }
    
    public List<YTPlaylistItem> getPlaylists() {
        return playlists;
    }
    
    public void setPlaylists(List<YTPlaylistItem> playlists) {
        this.playlists = playlists;
    }
    
    public String getContinuation() {
        return continuation;
    }
    
    public void setContinuation(String continuation) {
        this.continuation = continuation;
    }
}
