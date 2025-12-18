package xyz.demo.mymusic.models;

import xyz.demo.mymusic.database.entities.SongEntity;

/**
 * Song model for UI layer
 */
public class Song {
    
    private String id;
    private String title;
    private String artistName;
    private String artistId;
    private String albumName;
    private String albumId;
    private String thumbnailUrl;
    private long duration;
    private boolean liked;
    private boolean downloaded;
    private long playCount;
    private String videoId;
    
    public Song(String id) {
        this.id = id;
    }
    
    /**
     * Create Song from SongEntity
     */
    public static Song fromEntity(SongEntity entity) {
        if (entity == null) return null;
        
        Song song = new Song(entity.getId());
        song.setTitle(entity.getTitle());
        song.setArtistName(entity.getArtistName());
        song.setArtistId(entity.getArtistId());
        song.setAlbumName(entity.getAlbumName());
        song.setAlbumId(entity.getAlbumId());
        song.setThumbnailUrl(entity.getThumbnailUrl());
        song.setDuration(entity.getDuration());
        song.setLiked(entity.isLiked());
        song.setDownloaded(entity.isDownloaded());
        song.setPlayCount(entity.getPlayCount());
        song.setVideoId(entity.getVideoId());
        return song;
    }
    
    /**
     * Convert to SongEntity
     */
    public SongEntity toEntity() {
        SongEntity entity = new SongEntity(id);
        entity.setTitle(title);
        entity.setArtistName(artistName);
        entity.setArtistId(artistId);
        entity.setAlbumName(albumName);
        entity.setAlbumId(albumId);
        entity.setThumbnailUrl(thumbnailUrl);
        entity.setDuration(duration);
        entity.setLiked(liked);
        entity.setDownloaded(downloaded);
        entity.setPlayCount(playCount);
        entity.setVideoId(videoId);
        return entity;
    }
    
    // Getters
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
    
    public String getVideoId() {
        return videoId;
    }
    
    // Setters
    public void setId(String id) {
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
    
    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }
}
