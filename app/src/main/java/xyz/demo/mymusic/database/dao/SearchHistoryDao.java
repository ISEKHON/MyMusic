package xyz.demo.mymusic.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import xyz.demo.mymusic.database.entities.SearchHistoryEntity;
import java.util.List;

/**
 * DAO for Search History operations
 */
@Dao
public interface SearchHistoryDao {
    
    // Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SearchHistoryEntity searchHistory);
    
    // Delete
    @Delete
    void delete(SearchHistoryEntity searchHistory);
    
    @Query("DELETE FROM search_history WHERE id = :id")
    void deleteById(long id);
    
    @Query("DELETE FROM search_history")
    void clearAll();
    
    // Query all search history
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<SearchHistoryEntity>> getSearchHistory(int limit);
    
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    List<SearchHistoryEntity> getSearchHistorySync(int limit);
    
    // Search in history
    @Query("SELECT * FROM search_history WHERE query LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<SearchHistoryEntity>> searchInHistory(String query, int limit);
    
    // Delete old entries
    @Query("DELETE FROM search_history WHERE timestamp < :timestamp")
    void deleteOldEntries(long timestamp);
}
