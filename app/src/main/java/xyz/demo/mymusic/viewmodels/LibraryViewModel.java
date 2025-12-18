package xyz.demo.mymusic.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import xyz.demo.mymusic.models.Playlist;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.repository.MusicRepository;
import java.util.List;

/**
 * ViewModel for Library screen
 */
public class LibraryViewModel extends AndroidViewModel {
    
    private final MusicRepository musicRepository;
    
    private final LiveData<List<Playlist>> playlistsLiveData;
    private final LiveData<List<Song>> likedSongsLiveData;
    
    public LibraryViewModel(@NonNull Application application) {
        super(application);
        this.musicRepository = new MusicRepository(application);
        
        // Load playlists and liked songs
        this.playlistsLiveData = musicRepository.getAllPlaylists();
        this.likedSongsLiveData = musicRepository.getLikedSongs();
    }
    
    /**
     * Get all playlists
     */
    public LiveData<List<Playlist>> getPlaylists() {
        return playlistsLiveData;
    }
    
    /**
     * Get liked songs
     */
    public LiveData<List<Song>> getLikedSongs() {
        return likedSongsLiveData;
    }
    
    /**
     * Create new playlist
     */
    public void createPlaylist(String name, String description) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        musicRepository.createPlaylist(playlist, null);
    }
    
    /**
     * Delete playlist
     */
    public void deletePlaylist(long playlistId) {
        musicRepository.deletePlaylist(playlistId);
    }
}
