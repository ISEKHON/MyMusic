package xyz.demo.mymusic.models;

import xyz.demo.mymusic.database.entities.PlaylistEntity;
import java.util.ArrayList;
import java.util.List;

/**
 * Playlist model for UI layer
 */
public class Playlist {
    
    private long id;
    private String name;
    private String description;
    private String thumbnailUrl;
    private int songCount;
    private boolean isLocal;
    private String browseId;
    private List<Song> songs;
    
    public Playlist() {
        this.songs = new ArrayList<>();
        this.isLocal = true;
    }
    
    /**
     * Create Playlist from PlaylistEntity
     */
    public static Playlist fromEntity(PlaylistEntity entity) {
        if (entity == null) return null;
        
        Playlist playlist = new Playlist();
        playlist.setId(entity.getId());
        playlist.setName(entity.getName());
        playlist.setDescription(entity.getDescription());
        playlist.setThumbnailUrl(entity.getThumbnailUrl());
        playlist.setSongCount(entity.getSongCount());
        playlist.setLocal(entity.isLocal());
        playlist.setBrowseId(entity.getBrowseId());
        return playlist;
    }
    
    /**
     * Convert to PlaylistEntity
     */
    public PlaylistEntity toEntity() {
        PlaylistEntity entity = new PlaylistEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setDescription(description);
        entity.setThumbnailUrl(thumbnailUrl);
        entity.setSongCount(songCount);
        entity.setLocal(isLocal);
        entity.setBrowseId(browseId);
        return entity;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public int getSongCount() {
        return songCount;
    }
    
    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }
    
    public boolean isLocal() {
        return isLocal;
    }
    
    public void setLocal(boolean local) {
        isLocal = local;
    }
    
    public String getBrowseId() {
        return browseId;
    }
    
    public void setBrowseId(String browseId) {
        this.browseId = browseId;
    }
    
    public List<Song> getSongs() {
        return songs;
    }
    
    public void setSongs(List<Song> songs) {
        this.songs = songs;
    }
}
