package xyz.demo.mymusic.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import xyz.demo.mymusic.constants.AppConstants;
import xyz.demo.mymusic.database.dao.AlbumDao;
import xyz.demo.mymusic.database.dao.ArtistDao;
import xyz.demo.mymusic.database.dao.LyricsDao;
import xyz.demo.mymusic.database.dao.PlaylistDao;
import xyz.demo.mymusic.database.dao.SearchHistoryDao;
import xyz.demo.mymusic.database.dao.SongDao;
import xyz.demo.mymusic.database.entities.AlbumEntity;
import xyz.demo.mymusic.database.entities.ArtistEntity;
import xyz.demo.mymusic.database.entities.LyricsEntity;
import xyz.demo.mymusic.database.entities.PlaylistEntity;
import xyz.demo.mymusic.database.entities.PlaylistSongCrossRef;
import xyz.demo.mymusic.database.entities.SearchHistoryEntity;
import xyz.demo.mymusic.database.entities.SongEntity;

/**
 * Main Room Database class
 */
@Database(
    entities = {
        SongEntity.class,
        AlbumEntity.class,
        ArtistEntity.class,
        PlaylistEntity.class,
        PlaylistSongCrossRef.class,
        SearchHistoryEntity.class,
        LyricsEntity.class
    },
    version = AppConstants.DATABASE_VERSION,
    exportSchema = true
)
public abstract class MusicDatabase extends RoomDatabase {
    
    private static volatile MusicDatabase INSTANCE;
    
    // DAOs
    public abstract SongDao songDao();
    public abstract AlbumDao albumDao();
    public abstract ArtistDao artistDao();
    public abstract PlaylistDao playlistDao();
    public abstract SearchHistoryDao searchHistoryDao();
    public abstract LyricsDao lyricsDao();
    
    /**
     * Get database instance (Singleton pattern)
     */
    public static MusicDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (MusicDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        MusicDatabase.class,
                        AppConstants.DATABASE_NAME
                    )
                    .fallbackToDestructiveMigration() // For development
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * Destroy database instance
     */
    public static void destroyInstance() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
        }
        INSTANCE = null;
    }
}
