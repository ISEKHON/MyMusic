package xyz.demo.mymusic.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Search Response from YouTube Music API
 */
public class SearchResponse {
    
    @SerializedName("songs")
    private List<YTSongItem> songs;
    
    @SerializedName("albums")
    private List<YTAlbumItem> albums;
    
    @SerializedName("artists")
    private List<YTArtistItem> artists;
    
    @SerializedName("playlists")
    private List<YTPlaylistItem> playlists;
    
    @SerializedName("continuation")
    private String continuation;
    
    public SearchResponse() {
    }
    
    // Getters and Setters
    public List<YTSongItem> getSongs() {
        return songs;
    }
    
    public void setSongs(List<YTSongItem> songs) {
        this.songs = songs;
    }
    
    public List<YTAlbumItem> getAlbums() {
        return albums;
    }
    
    public void setAlbums(List<YTAlbumItem> albums) {
        this.albums = albums;
    }
    
    public List<YTArtistItem> getArtists() {
        return artists;
    }
    
    public void setArtists(List<YTArtistItem> artists) {
        this.artists = artists;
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
