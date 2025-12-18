package xyz.demo.mymusic.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import xyz.demo.mymusic.database.entities.LyricsEntity;

/**
 * DAO for Lyrics operations
 */
@Dao
public interface LyricsDao {
    
    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(LyricsEntity lyrics);
    
    // Update
    @Update
    void update(LyricsEntity lyrics);
    
    // Delete
    @Delete
    void delete(LyricsEntity lyrics);
    
    @Query("DELETE FROM lyrics WHERE songId = :songId")
    void deleteBySongId(String songId);
    
    // Query by song ID
    @Query("SELECT * FROM lyrics WHERE songId = :songId")
    LiveData<LyricsEntity> getLyricsBySongId(String songId);
    
    @Query("SELECT * FROM lyrics WHERE songId = :songId")
    LyricsEntity getLyricsBySongIdSync(String songId);
    
    // Check if lyrics exist
    @Query("SELECT COUNT(*) FROM lyrics WHERE songId = :songId")
    int hasLyrics(String songId);
    
    // Delete old lyrics
    @Query("DELETE FROM lyrics WHERE fetchedAt < :timestamp")
    void deleteOldLyrics(long timestamp);
}
