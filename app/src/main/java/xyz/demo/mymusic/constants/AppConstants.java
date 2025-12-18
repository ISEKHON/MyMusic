package xyz.demo.mymusic.constants;

/**
 * Application-wide constants
 */
public class AppConstants {
    
    // API Constants
    public static final String YOUTUBE_MUSIC_BASE_URL = "https://music.youtube.com/youtubei/v1/";
    public static final String INNERTUBE_API_KEY = "AIzaSyC9XL3ZjWddXya6X74dJoCTL-WEYFDNX30";
    public static final String INNERTUBE_CLIENT_VERSION = "1.20240403.00.00";
    
    // Database Constants
    public static final String DATABASE_NAME = "music_database";
    public static final int DATABASE_VERSION = 2;
    
    // SharedPreferences Keys
    public static final String PREF_NAME = "MyMusicPreferences";
    public static final String PREF_THEME_MODE = "theme_mode";
    public static final String PREF_AUDIO_QUALITY = "audio_quality";
    public static final String PREF_DOWNLOAD_WIFI_ONLY = "download_wifi_only";
    public static final String PREF_REPEAT_MODE = "repeat_mode";
    public static final String PREF_SHUFFLE_MODE = "shuffle_mode";
    public static final String PREF_ACCOUNT_COOKIE = "account_cookie";
    
    // Theme Modes
    public static final int THEME_LIGHT = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_SYSTEM = 2;
    public static final int THEME_BLACK = 3;
    
    // Audio Quality
    public static final String QUALITY_LOW = "low";
    public static final String QUALITY_MEDIUM = "medium";
    public static final String QUALITY_HIGH = "high";
    
    // Notification
    public static final String NOTIFICATION_CHANNEL_ID = "music_playback";
    public static final String NOTIFICATION_CHANNEL_NAME = "Music Playback";
    public static final int NOTIFICATION_ID = 1001;
    
    // Intent Actions
    public static final String ACTION_PLAY = "xyz.demo.mymusic.ACTION_PLAY";
    public static final String ACTION_PAUSE = "xyz.demo.mymusic.ACTION_PAUSE";
    public static final String ACTION_NEXT = "xyz.demo.mymusic.ACTION_NEXT";
    public static final String ACTION_PREVIOUS = "xyz.demo.mymusic.ACTION_PREVIOUS";
    public static final String ACTION_STOP = "xyz.demo.mymusic.ACTION_STOP";
    
    // Broadcast Actions
    public static final String BROADCAST_PLAYBACK_STATE = "xyz.demo.mymusic.PLAYBACK_STATE";
    public static final String BROADCAST_METADATA_CHANGED = "xyz.demo.mymusic.METADATA_CHANGED";
    public static final String BROADCAST_QUEUE_CHANGED = "xyz.demo.mymusic.QUEUE_CHANGED";
    
    // Extra Keys
    public static final String EXTRA_SONG_ID = "song_id";
    public static final String EXTRA_PLAYLIST_ID = "playlist_id";
    public static final String EXTRA_ALBUM_ID = "album_id";
    public static final String EXTRA_ARTIST_ID = "artist_id";
    public static final String EXTRA_IS_PLAYING = "is_playing";
    public static final String EXTRA_POSITION = "position";
    public static final String EXTRA_DURATION = "duration";
    
    // Cache
    public static final long CACHE_SIZE = 100 * 1024 * 1024; // 100 MB
    public static final String CACHE_DIR = "music_cache";
    public static final String DOWNLOAD_DIR = "downloads";
    
    // UI Constants
    public static final int GRID_COLUMNS = 2;
    public static final int MIN_CLICK_INTERVAL = 300; // ms
    
    // Search
    public static final int SEARCH_DELAY = 500; // ms
    public static final int SEARCH_HISTORY_LIMIT = 20;
    
    // Player
    public static final long SEEK_INTERVAL = 10000; // 10 seconds
    public static final long UPDATE_INTERVAL = 1000; // 1 second
    
    private AppConstants() {
        // Private constructor to prevent instantiation
    }
}
