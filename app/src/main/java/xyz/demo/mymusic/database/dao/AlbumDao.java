package xyz.demo.mymusic.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import xyz.demo.mymusic.database.entities.AlbumEntity;
import java.util.List;

/**
 * DAO for Album operations
 */
@Dao
public interface AlbumDao {
    
    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AlbumEntity album);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AlbumEntity> albums);
    
    // Update
    @Update
    void update(AlbumEntity album);
    
    // Delete
    @Delete
    void delete(AlbumEntity album);
    
    @Query("DELETE FROM albums WHERE id = :albumId")
    void deleteById(String albumId);
    
    // Query all albums
    @Query("SELECT * FROM albums ORDER BY title ASC")
    LiveData<List<AlbumEntity>> getAllAlbums();
    
    @Query("SELECT * FROM albums ORDER BY title ASC")
    List<AlbumEntity> getAllAlbumsSync();
    
    // Query by ID
    @Query("SELECT * FROM albums WHERE id = :albumId")
    LiveData<AlbumEntity> getAlbumById(String albumId);
    
    @Query("SELECT * FROM albums WHERE id = :albumId")
    AlbumEntity getAlbumByIdSync(String albumId);
    
    // Search albums
    @Query("SELECT * FROM albums WHERE title LIKE '%' || :query || '%' OR artistName LIKE '%' || :query || '%' ORDER BY title ASC")
    LiveData<List<AlbumEntity>> searchAlbums(String query);
    
    // Get albums by artist
    @Query("SELECT * FROM albums WHERE artistId = :artistId ORDER BY year DESC")
    LiveData<List<AlbumEntity>> getAlbumsByArtist(String artistId);
    
    // Get recent albums
    @Query("SELECT * FROM albums ORDER BY createdAt DESC LIMIT :limit")
    LiveData<List<AlbumEntity>> getRecentAlbums(int limit);
    
    // Count albums
    @Query("SELECT COUNT(*) FROM albums")
    LiveData<Integer> getAlbumCount();
}
