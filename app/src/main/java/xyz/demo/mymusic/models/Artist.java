package xyz.demo.mymusic.models;

import xyz.demo.mymusic.database.entities.ArtistEntity;

/**
 * Artist model for UI layer
 */
public class Artist {
    
    private String id;
    private String name;
    private String thumbnailUrl;
    private String description;
    private int albumCount;
    private int songCount;
    private String browseId;
    
    public Artist(String id) {
        this.id = id;
    }
    
    /**
     * Create Artist from ArtistEntity
     */
    public static Artist fromEntity(ArtistEntity entity) {
        if (entity == null) return null;
        
        Artist artist = new Artist(entity.getId());
        artist.setName(entity.getName());
        artist.setThumbnailUrl(entity.getThumbnailUrl());
        artist.setDescription(entity.getDescription());
        artist.setAlbumCount(entity.getAlbumCount());
        artist.setSongCount(entity.getSongCount());
        artist.setBrowseId(entity.getBrowseId());
        return artist;
    }
    
    /**
     * Convert to ArtistEntity
     */
    public ArtistEntity toEntity() {
        ArtistEntity entity = new ArtistEntity(id);
        entity.setName(name);
        entity.setThumbnailUrl(thumbnailUrl);
        entity.setDescription(description);
        entity.setAlbumCount(albumCount);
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getAlbumCount() {
        return albumCount;
    }
    
    public void setAlbumCount(int albumCount) {
        this.albumCount = albumCount;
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
