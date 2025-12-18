package xyz.demo.mymusic.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Search history entity
 */
@Entity(tableName = "search_history")
public class SearchHistoryEntity {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String query;
    private long timestamp;
    
    public SearchHistoryEntity(String query) {
        this.query = query;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters
    public long getId() {
        return id;
    }
    
    public String getQuery() {
        return query;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    // Setters
    public void setId(long id) {
        this.id = id;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
