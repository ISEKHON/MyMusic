package xyz.demo.mymusic.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import xyz.demo.mymusic.database.entities.ArtistEntity;
import java.util.List;

/**
 * DAO for Artist operations
 */
@Dao
public interface ArtistDao {
    
    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ArtistEntity artist);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ArtistEntity> artists);
    
    // Update
    @Update
    void update(ArtistEntity artist);
    
    // Delete
    @Delete
    void delete(ArtistEntity artist);
    
    @Query("DELETE FROM artists WHERE id = :artistId")
    void deleteById(String artistId);
    
    // Query all artists
    @Query("SELECT * FROM artists ORDER BY name ASC")
    LiveData<List<ArtistEntity>> getAllArtists();
    
    @Query("SELECT * FROM artists ORDER BY name ASC")
    List<ArtistEntity> getAllArtistsSync();
    
    // Query by ID
    @Query("SELECT * FROM artists WHERE id = :artistId")
    LiveData<ArtistEntity> getArtistById(String artistId);
    
    @Query("SELECT * FROM artists WHERE id = :artistId")
    ArtistEntity getArtistByIdSync(String artistId);
    
    // Search artists
    @Query("SELECT * FROM artists WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<ArtistEntity>> searchArtists(String query);
    
    // Get recent artists
    @Query("SELECT * FROM artists ORDER BY createdAt DESC LIMIT :limit")
    LiveData<List<ArtistEntity>> getRecentArtists(int limit);
    
    // Count artists
    @Query("SELECT COUNT(*) FROM artists")
    LiveData<Integer> getArtistCount();
}
