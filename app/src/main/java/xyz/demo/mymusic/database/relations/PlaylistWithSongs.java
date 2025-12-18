package xyz.demo.mymusic.database.relations;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;
import xyz.demo.mymusic.database.entities.PlaylistEntity;
import xyz.demo.mymusic.database.entities.PlaylistSongCrossRef;
import xyz.demo.mymusic.database.entities.SongEntity;
import java.util.List;

/**
 * Relation class for Playlist with its Songs
 */
public class PlaylistWithSongs {
    
    @Embedded
    public PlaylistEntity playlist;
    
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = @Junction(
            value = PlaylistSongCrossRef.class,
            parentColumn = "playlistId",
            entityColumn = "songId"
        )
    )
    public List<SongEntity> songs;
    
    public PlaylistEntity getPlaylist() {
        return playlist;
    }
    
    public void setPlaylist(PlaylistEntity playlist) {
        this.playlist = playlist;
    }
    
    public List<SongEntity> getSongs() {
        return songs;
    }
    
    public void setSongs(List<SongEntity> songs) {
        this.songs = songs;
    }
}
