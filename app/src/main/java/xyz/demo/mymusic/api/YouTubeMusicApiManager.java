package xyz.demo.mymusic.api;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Artist;
import xyz.demo.mymusic.models.Song;
import java.util.ArrayList;
import java.util.List;

/**
 * Unified API Manager for YouTube Music
 * Uses YouTubeBridge (Kotlin) to access InnerTube API
 */
public class YouTubeMusicApiManager {
    
    private static final String TAG = "YouTubeMusicApiManager";
    private static YouTubeMusicApiManager instance;
    private final YouTubeBridge bridge;
    private final Context context;
    
    private YouTubeMusicApiManager(Context context) {
        this.context = context.getApplicationContext();
        this.bridge = YouTubeBridge.getInstance();
    }
    
    public static synchronized YouTubeMusicApiManager getInstance(Context context) {
        if (instance == null) {
            instance = new YouTubeMusicApiManager(context);
        }
        return instance;
    }
    
    // ========== Search Operations ==========
    
    /**
     * Search all content types
     */
    public LiveData<SearchResults> searchAll(String query) {
        MutableLiveData<SearchResults> liveData = new MutableLiveData<>();
        
        // Search songs
        bridge.searchSongs(query, new YouTubeBridge.SearchCallback() {
            @Override
            public void onSuccess(List<Song> songs) {
                SearchResults results = new SearchResults();
                results.songs = songs;
                results.albums = new ArrayList<>();
                results.artists = new ArrayList<>();
                liveData.postValue(results);
            }
            
            @Override
            public void onError(String error) {
                liveData.postValue(new SearchResults());
            }
        });
        
        return liveData;
    }
    
    /**
     * Search only songs
     */
    public LiveData<List<Song>> searchSongs(String query) {
        MutableLiveData<List<Song>> liveData = new MutableLiveData<>();
        
        bridge.searchSongs(query, new YouTubeBridge.SearchCallback() {
            @Override
            public void onSuccess(List<Song> songs) {
                liveData.postValue(songs);
            }
            
            @Override
            public void onError(String error) {
                liveData.postValue(new ArrayList<>());
            }
        });
        
        return liveData;
    }
    
    /**
     * Search only albums
     */
    public LiveData<List<Album>> searchAlbums(String query) {
        MutableLiveData<List<Album>> liveData = new MutableLiveData<>();
        
        bridge.searchAlbums(query, new YouTubeBridge.AlbumSearchCallback() {
            @Override
            public void onSuccess(List<Album> albums) {
                liveData.postValue(albums);
            }
            
            @Override
            public void onError(String error) {
                liveData.postValue(new ArrayList<>());
            }
        });
        
        return liveData;
    }
    
    // ========== Home Page Operations ==========
    
    /**
     * Get home page content
     */
    public LiveData<HomePageData> getHomePage() {
        Log.d(TAG, "getHomePage() called");
        MutableLiveData<HomePageData> liveData = new MutableLiveData<>();
        
        bridge.getHomePage(new YouTubeBridge.HomePageCallback() {
            @Override
            public void onSuccess(List<Song> quickPicks, List<Album> newReleases) {
                Log.d(TAG, "Home page data received - Quick Picks: " + 
                    (quickPicks != null ? quickPicks.size() : 0) + 
                    ", New Releases: " + (newReleases != null ? newReleases.size() : 0));
                HomePageData data = new HomePageData();
                data.quickPicks = quickPicks != null ? quickPicks : new ArrayList<>();
                data.newReleases = newReleases != null ? newReleases : new ArrayList<>();
                liveData.postValue(data);
            }
            
            @Override
            public void onError(String error) {
                Log.e(TAG, "Home page error: " + error);
                HomePageData data = new HomePageData();
                liveData.postValue(data);
            }
        });
        
        return liveData;
    }
    
    // ========== Album Operations ==========
    
    /**
     * Get album details with songs
     */
    public LiveData<AlbumWithSongs> getAlbumDetails(String browseId) {
        MutableLiveData<AlbumWithSongs> liveData = new MutableLiveData<>();
        
        bridge.getAlbum(browseId, new YouTubeBridge.AlbumDetailsCallback() {
            @Override
            public void onSuccess(Album album, List<Song> songs) {
                AlbumWithSongs data = new AlbumWithSongs();
                data.album = album;
                data.songs = songs;
                liveData.postValue(data);
            }
            
            @Override
            public void onError(String error) {
                liveData.postValue(null);
            }
        });
        
        return liveData;
    }
    
    /**
     * Get stream URL for playback
     */
    public void getStreamUrl(String videoId, StreamUrlCallback callback) {
        bridge.getStreamUrl(videoId, new YouTubeBridge.StreamUrlCallback() {
            @Override
            public void onSuccess(String streamUrl) {
                callback.onSuccess(streamUrl);
            }
            
            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }
    
    // ========== Data Classes ==========
    
    public static class SearchResults {
        public List<Song> songs = new ArrayList<>();
        public List<Album> albums = new ArrayList<>();
        public List<Artist> artists = new ArrayList<>();
    }
    
    public static class HomePageData {
        public List<Song> quickPicks = new ArrayList<>();
        public List<Album> newReleases = new ArrayList<>();
    }
    
    public static class AlbumWithSongs {
        public Album album;
        public List<Song> songs = new ArrayList<>();
    }
    
    // ========== Callbacks ==========
    
    public interface StreamUrlCallback {
        void onSuccess(String streamUrl);
        void onError(String error);
    }
}
