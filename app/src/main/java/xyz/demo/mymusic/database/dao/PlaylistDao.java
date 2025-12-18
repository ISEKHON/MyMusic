package xyz.demo.mymusic.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import xyz.demo.mymusic.database.entities.PlaylistEntity;
import xyz.demo.mymusic.database.entities.PlaylistSongCrossRef;
import xyz.demo.mymusic.database.relations.PlaylistWithSongs;
import java.util.List;

/**
 * DAO for Playlist operations
 */
@Dao
public interface PlaylistDao {
    
    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PlaylistEntity playlist);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PlaylistEntity> playlists);
    
    // Update
    @Update
    void update(PlaylistEntity playlist);
    
    // Delete
    @Delete
    void delete(PlaylistEntity playlist);
    
    @Query("DELETE FROM playlists WHERE id = :playlistId")
    void deleteById(long playlistId);
    
    // Query all playlists
    @Query("SELECT * FROM playlists ORDER BY modifiedAt DESC")
    LiveData<List<PlaylistEntity>> getAllPlaylists();
    
    @Query("SELECT * FROM playlists ORDER BY modifiedAt DESC")
    List<PlaylistEntity> getAllPlaylistsSync();
    
    // Query by ID
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    LiveData<PlaylistEntity> getPlaylistById(long playlistId);
    
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    PlaylistEntity getPlaylistByIdSync(long playlistId);
    
    // Query local playlists
    @Query("SELECT * FROM playlists WHERE isLocal = 1 ORDER BY modifiedAt DESC")
    LiveData<List<PlaylistEntity>> getLocalPlaylists();
    
    // Search playlists
    @Query("SELECT * FROM playlists WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<PlaylistEntity>> searchPlaylists(String query);
    
    // Update song count
    @Query("UPDATE playlists SET songCount = :count, modifiedAt = :timestamp WHERE id = :playlistId")
    void updateSongCount(long playlistId, int count, long timestamp);
    
    // Count playlists
    @Query("SELECT COUNT(*) FROM playlists")
    LiveData<Integer> getPlaylistCount();
    
    // ========== Playlist-Song relationship ==========
    
    // Add song to playlist
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void addSongToPlaylist(PlaylistSongCrossRef crossRef);
    
    // Remove song from playlist
    @Delete
    void removeSongFromPlaylist(PlaylistSongCrossRef crossRef);
    
    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    void removeSongFromPlaylist(long playlistId, String songId);
    
    // Get playlist with songs
    @Transaction
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    LiveData<PlaylistWithSongs> getPlaylistWithSongs(long playlistId);
    
    // Get songs in playlist
    @Query("SELECT songId FROM playlist_songs WHERE playlistId = :playlistId ORDER BY position ASC")
    LiveData<List<String>> getSongIdsInPlaylist(long playlistId);
    
    @Query("SELECT songId FROM playlist_songs WHERE playlistId = :playlistId ORDER BY position ASC")
    List<String> getSongIdsInPlaylistSync(long playlistId);
    
    // Reorder songs in playlist
    @Query("UPDATE playlist_songs SET position = :newPosition WHERE playlistId = :playlistId AND songId = :songId")
    void updateSongPosition(long playlistId, String songId, int newPosition);
    
    // Clear playlist
    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
    void clearPlaylist(long playlistId);
    
    // Check if song is in playlist
    @Query("SELECT COUNT(*) FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    int isSongInPlaylist(long playlistId, String songId);
}
