package xyz.demo.mymusic.managers;

import android.util.Log;
import xyz.demo.mymusic.api.YouTubeBridge;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.playback.PlaybackManager;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages queue and automatically loads similar/related songs from YouTube
 */
public class QueueManager {
    
    private static final String TAG = "QueueManager";
    private static final int MIN_QUEUE_SIZE = 3; // Load more songs when queue drops below this
    private static final int SONGS_TO_LOAD = 10; // Number of songs to load each time
    
    private final PlaybackManager playbackManager;
    private boolean isLoadingSongs = false;
    private String lastLoadedVideoId = null;
    
    public QueueManager(PlaybackManager playbackManager) {
        this.playbackManager = playbackManager;
    }
    
    /**
     * Check queue size and load similar songs if needed
     */
    public void checkAndLoadMore(Song currentSong) {
        if (currentSong == null || isLoadingSongs) return;
        
        List<Song> queue = playbackManager.getQueue();
        int queueSize = queue.size();
        
        // Find current song position
        int currentIndex = -1;
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).getVideoId() != null && 
                queue.get(i).getVideoId().equals(currentSong.getVideoId())) {
                currentIndex = i;
                break;
            }
        }
        
        // Calculate songs remaining from current position to end
        int songsRemaining = (currentIndex >= 0) ? (queueSize - currentIndex - 1) : queueSize;
        
        Log.d(TAG, "Queue check - Total: " + queueSize + ", Current index: " + currentIndex + ", Songs remaining: " + songsRemaining);
        
        // Load more songs when approaching the end of queue
        // Don't reload for the same song unless queue is really low
        if (songsRemaining < MIN_QUEUE_SIZE && !currentSong.getVideoId().equals(lastLoadedVideoId)) {
            loadSimilarSongs(currentSong);
        }
    }
    
    /**
     * Load similar songs based on current playing song
     */
    private void loadSimilarSongs(Song currentSong) {
        if (isLoadingSongs) return;
        
        isLoadingSongs = true;
        lastLoadedVideoId = currentSong.getVideoId();
        
        Log.d(TAG, "Loading similar songs for: " + currentSong.getTitle());
        
        // Use YouTubeBridge to fetch similar songs
        YouTubeBridge.getInstance().getSimilarSongs(currentSong.getVideoId(), new YouTubeBridge.SimilarSongsCallback() {
            @Override
            public void onSuccess(List<Song> songs) {
                try {
                    // Take up to SONGS_TO_LOAD songs
                    int limit = Math.min(SONGS_TO_LOAD, songs.size());
                    List<Song> songsToAdd = songs.subList(0, limit);
                    
                    Log.d(TAG, "Found " + songsToAdd.size() + " similar songs");
                    
                    // Get existing queue to check for duplicates
                    List<Song> existingQueue = playbackManager.getQueue();
                    Set<String> existingVideoIds = new HashSet<>();
                    for (Song song : existingQueue) {
                        if (song.getVideoId() != null) {
                            existingVideoIds.add(song.getVideoId());
                        }
                    }
                    
                    int addedCount = 0;
                    
                    // Add songs to queue (skip duplicates)
                    for (Song song : songsToAdd) {
                        if (song.getVideoId() != null && !song.getVideoId().isEmpty()) {
                            // Skip if already in queue (including current song)
                            if (existingVideoIds.contains(song.getVideoId())) {
                                Log.d(TAG, "Skipping duplicate: " + song.getTitle());
                                continue;
                            }
                            
                            // Add to end of queue
                            playbackManager.addToQueue(song);
                            addedCount++;
                            
                            Log.d(TAG, "Added to queue: " + song.getTitle() + " by " + song.getArtistName());
                        }
                    }
                    
                    Log.d(TAG, "Added " + addedCount + " new songs to queue (skipped duplicates)");
                } catch (Exception e) {
                    Log.e(TAG, "Error processing similar songs: " + e.getMessage(), e);
                } finally {
                    isLoadingSongs = false;
                }
            }
            
            @Override
            public void onError(String error) {
                Log.w(TAG, "Failed to load similar songs: " + error);
                isLoadingSongs = false;
            }
        });
    }
    
    /**
     * Reset the manager when user manually changes song or playlist
     */
    public void reset() {
        lastLoadedVideoId = null;
        isLoadingSongs = false;
        Log.d(TAG, "QueueManager reset");
    }
}
