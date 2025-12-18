package xyz.demo.mymusic.viewmodels;

import android.app.Application;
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
    
    private final MusicRepository musicRepository;
    private final YouTubeMusicApiManager apiManager;
    
    private final MutableLiveData<Boolean> isLoading;
    private final MutableLiveData<String> errorMessage;
    private final MutableLiveData<Boolean> isRefreshing;
    
    private LiveData<List<Song>> quickPicksLiveData;
    private LiveData<List<Album>> newReleasesLiveData;
    private LiveData<List<Song>> recentlyPlayedLiveData;
    private LiveData<List<Song>> likedSongsLiveData;
    
    public HomeViewModel(@NonNull Application application) {
        super(application);
        this.musicRepository = new MusicRepository(application);
        this.apiManager = YouTubeMusicApiManager.getInstance(application);
        
        this.isLoading = new MutableLiveData<>(false);
        this.errorMessage = new MutableLiveData<>();
        this.isRefreshing = new MutableLiveData<>(false);
        
        loadHomeData();
    }
    
    /**
     * Load home page data from API
     */
    public void loadHomeData() {
        isLoading.setValue(true);
        
        // Get home page data
        LiveData<YouTubeMusicApiManager.HomePageData> homePageLiveData = apiManager.getHomePage();
        
        // Transform to individual LiveData
        quickPicksLiveData = Transformations.map(homePageLiveData, data -> {
            isLoading.setValue(false);
            if (data != null) {
                return data.quickPicks;
            }
            return null;
        });
        
        newReleasesLiveData = Transformations.map(homePageLiveData, data -> {
            if (data != null) {
                return data.newReleases;
            }
            return null;
        });
        
        // Load local data
        recentlyPlayedLiveData = musicRepository.getRecentlyPlayed(20);
        likedSongsLiveData = musicRepository.getLikedSongs();
    }
    
    /**
     * Refresh home data
     */
    public void refresh() {
        isRefreshing.setValue(true);
        loadHomeData();
        
        // Simulate network delay
        new android.os.Handler().postDelayed(() -> {
            isRefreshing.setValue(false);
        }, 1000);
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
        return quickPicksLiveData;
    }
    
    public LiveData<List<Album>> getNewReleases() {
        return newReleasesLiveData;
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
