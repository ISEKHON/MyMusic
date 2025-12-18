package xyz.demo.mymusic.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Junction table for Playlist-Song many-to-many relationship
 */
@Entity(
    tableName = "playlist_songs",
    primaryKeys = {"playlistId", "songId"},
    foreignKeys = {
        @ForeignKey(
            entity = PlaylistEntity.class,
            parentColumns = "id",
            childColumns = "playlistId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = SongEntity.class,
            parentColumns = "id",
            childColumns = "songId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("playlistId"),
        @Index("songId")
    }
)
public class PlaylistSongCrossRef {
    
    @NonNull
    private long playlistId;
    
    @NonNull
    private String songId;
    
    private int position; // Order in playlist
    private long addedAt;
    
    public PlaylistSongCrossRef(long playlistId, @NonNull String songId) {
        this.playlistId = playlistId;
        this.songId = songId;
        this.addedAt = System.currentTimeMillis();
    }
    
    // Getters
    public long getPlaylistId() {
        return playlistId;
    }
    
    @NonNull
    public String getSongId() {
        return songId;
    }
    
    public int getPosition() {
        return position;
    }
    
    public long getAddedAt() {
        return addedAt;
    }
    
    // Setters
    public void setPlaylistId(long playlistId) {
        this.playlistId = playlistId;
    }
    
    public void setSongId(@NonNull String songId) {
        this.songId = songId;
    }
    
    public void setPosition(int position) {
        this.position = position;
    }
    
    public void setAddedAt(long addedAt) {
        this.addedAt = addedAt;
    }
}
