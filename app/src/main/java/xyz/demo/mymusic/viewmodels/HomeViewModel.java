package xyz.demo.mymusic.viewmodels;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import xyz.demo.mymusic.api.YouTubeMusicApiManager;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.repository.MusicRepository;
import java.util.List;

/**
 * ViewModel for Home screen
 */
public class HomeViewModel extends AndroidViewModel {
    
    private static final String TAG = "HomeViewModel";
    private final MusicRepository musicRepository;
    private final YouTubeMusicApiManager apiManager;
    
    private final MutableLiveData<Boolean> isLoading;
    private final MutableLiveData<String> errorMessage;
    private final MutableLiveData<Boolean> isRefreshing;
    
    private final MutableLiveData<List<Song>> quickPicks;
    private final MutableLiveData<List<Album>> newReleases;
    private LiveData<List<Song>> recentlyPlayedLiveData;
    private LiveData<List<Song>> likedSongsLiveData;
    
    public HomeViewModel(@NonNull Application application) {
        super(application);
        this.musicRepository = new MusicRepository(application);
        this.apiManager = YouTubeMusicApiManager.getInstance(application);
        
        this.isLoading = new MutableLiveData<>(false);
        this.errorMessage = new MutableLiveData<>();
        this.isRefreshing = new MutableLiveData<>(false);
        this.quickPicks = new MutableLiveData<>();
        this.newReleases = new MutableLiveData<>();
        
        // Load local data immediately
        recentlyPlayedLiveData = musicRepository.getRecentlyPlayed(20);
        likedSongsLiveData = musicRepository.getLikedSongs();
        
        // Load API data
        loadHomeData();
    }
    
    /**
     * Load home page data from API
     */
    public void loadHomeData() {
        Log.d(TAG, "Loading home data...");
        isLoading.setValue(true);
        errorMessage.setValue(null);
        
        // Get home page data
        LiveData<YouTubeMusicApiManager.HomePageData> homePageLiveData = apiManager.getHomePage();
        
        // Observe once to get the data
        homePageLiveData.observeForever(new androidx.lifecycle.Observer<YouTubeMusicApiManager.HomePageData>() {
            @Override
            public void onChanged(YouTubeMusicApiManager.HomePageData data) {
                homePageLiveData.removeObserver(this);
                isLoading.setValue(false);
                
                if (data != null) {
                    Log.d(TAG, "Home data loaded successfully - Quick Picks: " + 
                        (data.quickPicks != null ? data.quickPicks.size() : 0) + 
                        ", New Releases: " + (data.newReleases != null ? data.newReleases.size() : 0));
                    quickPicks.setValue(data.quickPicks);
                    newReleases.setValue(data.newReleases);
                } else {
                    Log.e(TAG, "Home data is null");
                    errorMessage.setValue("Failed to load home data. Please try again.");
                }
            }
        });
    }
    
    /**
     * Refresh home data
     */
    public void refresh() {
        Log.d(TAG, "Refreshing home data...");
        isRefreshing.setValue(true);
        errorMessage.setValue(null);
        
        // Get home page data
        LiveData<YouTubeMusicApiManager.HomePageData> homePageLiveData = apiManager.getHomePage();
        
        // Observe once to get the data
        homePageLiveData.observeForever(new androidx.lifecycle.Observer<YouTubeMusicApiManager.HomePageData>() {
            @Override
            public void onChanged(YouTubeMusicApiManager.HomePageData data) {
                homePageLiveData.removeObserver(this);
                isRefreshing.setValue(false);
                
                if (data != null) {
                    Log.d(TAG, "Home data refreshed successfully");
                    quickPicks.setValue(data.quickPicks);
                    newReleases.setValue(data.newReleases);
                } else {
                    Log.e(TAG, "Refresh failed - data is null");
                    errorMessage.setValue("Failed to refresh. Please try again.");
                }
            }
        });
    }
    
    /**
     * Search songs
     */
    public LiveData<List<Song>> searchSongs(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new MutableLiveData<>();
        }
        return apiManager.searchSongs(query.trim());
    }
    
    /**
     * Search albums
     */
    public LiveData<List<Album>> searchAlbums(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new MutableLiveData<>();
        }
        return apiManager.searchAlbums(query.trim());
    }
    
    // ========== Getters for LiveData ==========
    
    public LiveData<List<Song>> getQuickPicks() {
        return quickPicks;
    }
    
    public LiveData<List<Album>> getNewReleases() {
        return newReleases;
    }
    
    public LiveData<List<Song>> getRecentlyPlayed() {
        return recentlyPlayedLiveData;
    }
    
    public LiveData<List<Song>> getLikedSongs() {
        return likedSongsLiveData;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getIsRefreshing() {
        return isRefreshing;
    }
    
    /**
     * Like/Unlike song
     */
    public void toggleLike(Song song) {
        boolean newLikedStatus = !song.isLiked();
        musicRepository.toggleLike(song.getId(), newLikedStatus);
    }
    
    /**
     * Add song to recently played
     */
    public void addToRecentlyPlayed(Song song) {
        musicRepository.insertSong(song);
        musicRepository.incrementPlayCount(song.getId());
    }
}
