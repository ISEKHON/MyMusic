package xyz.demo.mymusic.models;

import xyz.demo.mymusic.database.entities.AlbumEntity;

/**
 * Album model for UI layer
 */
public class Album {
    
    private String id;
    private String title;
    private String artistName;
    private String artistId;
    private String thumbnailUrl;
    private int year;
    private int songCount;
    private String browseId;
    
    public Album(String id) {
        this.id = id;
    }
    
    /**
     * Create Album from AlbumEntity
     */
    public static Album fromEntity(AlbumEntity entity) {
        if (entity == null) return null;
        
        Album album = new Album(entity.getId());
        album.setTitle(entity.getTitle());
        album.setArtistName(entity.getArtistName());
        album.setArtistId(entity.getArtistId());
        album.setThumbnailUrl(entity.getThumbnailUrl());
        album.setYear(entity.getYear());
        album.setSongCount(entity.getSongCount());
        album.setBrowseId(entity.getBrowseId());
        return album;
    }
    
    /**
     * Convert to AlbumEntity
     */
    public AlbumEntity toEntity() {
        AlbumEntity entity = new AlbumEntity(id);
        entity.setTitle(title);
        entity.setArtistName(artistName);
        entity.setArtistId(artistId);
        entity.setThumbnailUrl(thumbnailUrl);
        entity.setYear(year);
        entity.setSongCount(songCount);
        entity.setBrowseId(browseId);
        return entity;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getArtistName() {
        return artistName;
    }
    
    public void setArtistName(String artistName) {
        this.artistName = artistName;
    }
    
    public String getArtistId() {
        return artistId;
    }
    
    public void setArtistId(String artistId) {
        this.artistId = artistId;
    }
    
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public int getSongCount() {
        return songCount;
    }
    
    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }
    
    public String getBrowseId() {
        return browseId;
    }
    
    public void setBrowseId(String browseId) {
        this.browseId = browseId;
    }
}
