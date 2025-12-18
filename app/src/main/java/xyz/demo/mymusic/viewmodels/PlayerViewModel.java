package xyz.demo.mymusic.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import xyz.demo.mymusic.models.PlaybackState;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.database.entities.LyricsEntity;
import xyz.demo.mymusic.playback.PlaybackManager;
import xyz.demo.mymusic.repository.MusicRepository;
import java.util.List;

/**
 * ViewModel for Player Activity
 */
public class PlayerViewModel extends AndroidViewModel {
    
    private final PlaybackManager playbackManager;
    private final MusicRepository musicRepository;
    
    private final LiveData<PlaybackState> playbackStateLiveData;
    private final LiveData<List<Song>> queueLiveData;
    private final MutableLiveData<LyricsEntity> lyricsLiveData;
    private final MutableLiveData<Boolean> isLikedLiveData;
    
    public PlayerViewModel(@NonNull Application application) {
        super(application);
        this.playbackManager = PlaybackManager.getInstance(application);
        this.musicRepository = new MusicRepository(application);
        
        // Observe playback state from PlaybackManager
        this.playbackStateLiveData = playbackManager.getPlaybackStateLiveData();
        this.queueLiveData = playbackManager.getQueueLiveData();
        
        this.lyricsLiveData = new MutableLiveData<>();
        this.isLikedLiveData = new MutableLiveData<>(false);
        
        // Check if current song is liked
        observeLikeStatus();
    }
    
    /**
     * Observe like status of current song
     */
    private void observeLikeStatus() {
        playbackStateLiveData.observeForever(state -> {
            if (state != null && state.getCurrentSong() != null) {
                Song song = state.getCurrentSong();
                isLikedLiveData.postValue(song.isLiked());
                
                // Load lyrics if available
                loadLyrics(song.getVideoId());
            }
        });
    }
    
    /**
     * Load lyrics for current song
     */
    private void loadLyrics(String videoId) {
        // TODO: Implement lyrics loading from API
        lyricsLiveData.postValue(null);
    }
    
    // ========== Playback Control Methods ==========
    
    /**
     * Toggle play/pause
     */
    public void togglePlayPause() {
        playbackManager.togglePlayPause();
    }
    
    /**
     * Play next song
     */
    public void next() {
        playbackManager.next();
    }
    
    /**
     * Play previous song
     */
    public void previous() {
        playbackManager.previous();
    }
    
    /**
     * Seek to position
     */
    public void seekTo(long positionMs) {
        playbackManager.seekTo(positionMs);
    }
    
    /**
     * Toggle shuffle
     */
    public void toggleShuffle() {
        playbackManager.toggleShuffle();
    }
    
    /**
     * Cycle repeat mode
     */
    public void cycleRepeatMode() {
        playbackManager.cycleRepeatMode();
    }
    
    /**
     * Set playback speed
     */
    public void setPlaybackSpeed(float speed) {
        playbackManager.setPlaybackSpeed(speed);
    }
    
    // ========== Queue Management ==========
    
    /**
     * Skip to queue item
     */
    public void skipToQueueItem(int position) {
        playbackManager.skipToQueueItem(position);
    }
    
    /**
     * Remove song from queue
     */
    public void removeFromQueue(int position) {
        // TODO: Implement remove from queue in PlaybackManager
    }
    
    /**
     * Clear queue
     */
    public void clearQueue() {
        // TODO: Implement clear queue in PlaybackManager
    }
    
    // ========== Song Actions ==========
    
    /**
     * Toggle like/unlike current song
     */
    public void toggleLike() {
        PlaybackState state = playbackStateLiveData.getValue();
        if (state != null && state.getCurrentSong() != null) {
            Song song = state.getCurrentSong();
            boolean newLikeState = !song.isLiked();
            song.setLiked(newLikeState);
            
            // Update in database
            musicRepository.toggleLike(song.getId(), newLikeState);
            
            // Update LiveData
            isLikedLiveData.postValue(newLikeState);
        }
    }
    
    /**
     * Add song to recently played
     */
    public void addToRecentlyPlayed(Song song) {
        musicRepository.insertSong(song);
        musicRepository.incrementPlayCount(song.getId());
    }
    
    // ========== Getters ==========
    
    public LiveData<PlaybackState> getPlaybackState() {
        return playbackStateLiveData;
    }
    
    public LiveData<List<Song>> getQueue() {
        return queueLiveData;
    }
    
    public LiveData<LyricsEntity> getLyrics() {
        return lyricsLiveData;
    }
    
    public LiveData<Boolean> getIsLiked() {
        return isLikedLiveData;
    }
    
    /**
     * Get current song
     */
    public Song getCurrentSong() {
        PlaybackState state = playbackStateLiveData.getValue();
        return state != null ? state.getCurrentSong() : null;
    }
    
    /**
     * Check if playing
     */
    public boolean isPlaying() {
        PlaybackState state = playbackStateLiveData.getValue();
        return state != null && state.isPlaying();
    }
    
    /**
     * Get current position
     */
    public long getCurrentPosition() {
        PlaybackState state = playbackStateLiveData.getValue();
        return state != null ? state.getCurrentPosition() : 0;
    }
    
    /**
     * Get duration
     */
    public long getDuration() {
        PlaybackState state = playbackStateLiveData.getValue();
        return state != null ? state.getDuration() : 0;
    }
}
