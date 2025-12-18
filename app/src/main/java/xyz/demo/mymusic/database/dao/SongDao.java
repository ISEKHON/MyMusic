package xyz.demo.mymusic.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import xyz.demo.mymusic.database.entities.SongEntity;
import java.util.List;

/**
 * DAO for Song operations
 */
@Dao
public interface SongDao {
    
    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SongEntity song);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<SongEntity> songs);
    
    // Update
    @Update
    void update(SongEntity song);
    
    // Delete
    @Delete
    void delete(SongEntity song);
    
    @Query("DELETE FROM songs WHERE id = :songId")
    void deleteById(String songId);
    
    // Query all songs
    @Query("SELECT * FROM songs ORDER BY title ASC")
    LiveData<List<SongEntity>> getAllSongs();
    
    @Query("SELECT * FROM songs ORDER BY title ASC")
    List<SongEntity> getAllSongsSync();
    
    // Query by ID
    @Query("SELECT * FROM songs WHERE id = :songId")
    LiveData<SongEntity> getSongById(String songId);
    
    @Query("SELECT * FROM songs WHERE id = :songId")
    SongEntity getSongByIdSync(String songId);
    
    // Query liked songs
    @Query("SELECT * FROM songs WHERE liked = 1 ORDER BY lastPlayedTime DESC")
    LiveData<List<SongEntity>> getLikedSongs();
    
    // Query downloaded songs
    @Query("SELECT * FROM songs WHERE downloaded = 1 ORDER BY title ASC")
    LiveData<List<SongEntity>> getDownloadedSongs();
    
    // Query recently played
    @Query("SELECT * FROM songs WHERE lastPlayedTime > 0 ORDER BY lastPlayedTime DESC LIMIT :limit")
    LiveData<List<SongEntity>> getRecentlyPlayed(int limit);
    
    // Query most played
    @Query("SELECT * FROM songs WHERE playCount > 0 ORDER BY playCount DESC LIMIT :limit")
    LiveData<List<SongEntity>> getMostPlayed(int limit);
    
    // Search songs
    @Query("SELECT * FROM songs WHERE title LIKE '%' || :query || '%' OR artistName LIKE '%' || :query || '%' ORDER BY title ASC")
    LiveData<List<SongEntity>> searchSongs(String query);
    
    // Update liked status
    @Query("UPDATE songs SET liked = :liked WHERE id = :songId")
    void updateLikedStatus(String songId, boolean liked);
    
    // Update play count
    @Query("UPDATE songs SET playCount = playCount + 1, lastPlayedTime = :timestamp WHERE id = :songId")
    void incrementPlayCount(String songId, long timestamp);
    
    // Update download status
    @Query("UPDATE songs SET downloaded = :downloaded WHERE id = :songId")
    void updateDownloadStatus(String songId, boolean downloaded);
    
    // Get songs by album
    @Query("SELECT * FROM songs WHERE albumId = :albumId ORDER BY title ASC")
    LiveData<List<SongEntity>> getSongsByAlbum(String albumId);
    
    // Get songs by artist
    @Query("SELECT * FROM songs WHERE artistId = :artistId ORDER BY title ASC")
    LiveData<List<SongEntity>> getSongsByArtist(String artistId);
    
    // Count songs
    @Query("SELECT COUNT(*) FROM songs")
    LiveData<Integer> getSongCount();
    
    // Count liked songs
    @Query("SELECT COUNT(*) FROM songs WHERE liked = 1")
    LiveData<Integer> getLikedSongCount();
    
    // Count downloaded songs
    @Query("SELECT COUNT(*) FROM songs WHERE downloaded = 1")
    LiveData<Integer> getDownloadedSongCount();
}
