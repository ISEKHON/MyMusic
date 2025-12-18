package xyz.demo.mymusic.playback;

import android.content.Context;
import xyz.demo.mymusic.api.YouTubeMusicApiManager;
import xyz.demo.mymusic.models.Song;
import java.util.HashMap;
import java.util.Map;

/**
 * Helper class to fetch and cache stream URLs
 */
public class StreamUrlHelper {
    
    private static StreamUrlHelper instance;
    private final YouTubeMusicApiManager apiManager;
    private final Map<String, String> streamUrlCache;
    
    private StreamUrlHelper(Context context) {
        this.apiManager = YouTubeMusicApiManager.getInstance(context);
        this.streamUrlCache = new HashMap<>();
    }
    
    public static synchronized StreamUrlHelper getInstance(Context context) {
        if (instance == null) {
            instance = new StreamUrlHelper(context);
        }
        return instance;
    }
    
    /**
     * Get stream URL for a song
     * Checks cache first, then fetches from API if needed
     */
    public void getStreamUrl(Song song, StreamUrlCallback callback) {
        if (song == null || song.getVideoId() == null) {
            if (callback != null) {
                callback.onError("Invalid song or video ID");
            }
            return;
        }
        
        String videoId = song.getVideoId();
        
        // Check cache first
        if (streamUrlCache.containsKey(videoId)) {
            String cachedUrl = streamUrlCache.get(videoId);
            if (callback != null) {
                callback.onStreamUrlRetrieved(cachedUrl);
            }
            return;
        }
        
        // Fetch from API
        apiManager.getStreamUrl(videoId, new YouTubeMusicApiManager.StreamUrlCallback() {
            @Override
            public void onSuccess(String streamUrl) {
                // Cache the URL
                streamUrlCache.put(videoId, streamUrl);
                
                if (callback != null) {
                    callback.onStreamUrlRetrieved(streamUrl);
                }
            }
            
            @Override
            public void onError(String error) {
                if (callback != null) {
                    callback.onError(error);
                }
            }
        });
    }
    
    /**
     * Pre-fetch stream URLs for multiple songs
     * Useful for queue preloading
     */
    public void prefetchStreamUrls(Song[] songs) {
        if (songs == null || songs.length == 0) {
            return;
        }
        
        for (Song song : songs) {
            if (song != null && song.getVideoId() != null) {
                String videoId = song.getVideoId();
                
                // Skip if already cached
                if (!streamUrlCache.containsKey(videoId)) {
                    getStreamUrl(song, null);
                }
            }
        }
    }
    
    /**
     * Clear the cache
     */
    public void clearCache() {
        streamUrlCache.clear();
    }
    
    /**
     * Remove specific URL from cache
     */
    public void removeFromCache(String videoId) {
        streamUrlCache.remove(videoId);
    }
    
    /**
     * Callback interface for stream URL retrieval
     */
    public interface StreamUrlCallback {
        void onStreamUrlRetrieved(String streamUrl);
        void onError(String error);
    }
}
