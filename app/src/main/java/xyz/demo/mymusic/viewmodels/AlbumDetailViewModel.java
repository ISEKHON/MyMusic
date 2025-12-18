package xyz.demo.mymusic.viewmodels;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import xyz.demo.mymusic.api.YouTubeMusicApiManager;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Song;
import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Album Detail screen
 */
public class AlbumDetailViewModel extends AndroidViewModel {
    
    private static final String TAG = "AlbumDetailViewModel";
    
    private final YouTubeMusicApiManager apiManager;
    private final MutableLiveData<Album> album;
    private final MutableLiveData<List<Song>> songs;
    private final MutableLiveData<Boolean> isLoading;
    private final MutableLiveData<String> errorMessage;
    
    public AlbumDetailViewModel(@NonNull Application application) {
        super(application);
        this.apiManager = YouTubeMusicApiManager.getInstance(application);
        this.album = new MutableLiveData<>();
        this.songs = new MutableLiveData<>(new ArrayList<>());
        this.isLoading = new MutableLiveData<>(false);
        this.errorMessage = new MutableLiveData<>();
    }
    
    /**
     * Load album details and songs
     */
    public void loadAlbum(String browseId) {
        if (browseId == null || browseId.isEmpty()) {
            errorMessage.setValue("Invalid album ID");
            return;
        }
        
        Log.d(TAG, "Loading album: " + browseId);
        isLoading.setValue(true);
        errorMessage.setValue(null);
        
        LiveData<YouTubeMusicApiManager.AlbumWithSongs> albumDetailsLiveData = 
            apiManager.getAlbumDetails(browseId);
        
        albumDetailsLiveData.observeForever(new androidx.lifecycle.Observer<YouTubeMusicApiManager.AlbumWithSongs>() {
            @Override
            public void onChanged(YouTubeMusicApiManager.AlbumWithSongs albumWithSongs) {
                albumDetailsLiveData.removeObserver(this);
                isLoading.setValue(false);
                
                if (albumWithSongs != null) {
                    Log.d(TAG, "Album loaded successfully: " + albumWithSongs.album.getTitle() + 
                        " with " + (albumWithSongs.songs != null ? albumWithSongs.songs.size() : 0) + " songs");
                    album.setValue(albumWithSongs.album);
                    songs.setValue(albumWithSongs.songs != null ? albumWithSongs.songs : new ArrayList<>());
                } else {
                    Log.e(TAG, "Failed to load album details");
                    errorMessage.setValue("Failed to load album. Please try again.");
                }
            }
        });
    }
    
    // Getters
    
    public LiveData<Album> getAlbum() {
        return album;
    }
    
    public LiveData<List<Song>> getSongs() {
        return songs;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
}
