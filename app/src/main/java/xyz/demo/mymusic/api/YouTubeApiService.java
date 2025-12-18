package xyz.demo.mymusic.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;
import xyz.demo.mymusic.api.models.HomePageResponse;
import xyz.demo.mymusic.api.models.SearchResponse;
import xyz.demo.mymusic.api.models.StreamInfo;
import java.util.List;
import java.util.Map;

/**
 * Retrofit API Service for YouTube Music
 * Note: This is a simplified version. The actual innertube module will handle the complex parsing.
 */
public interface YouTubeApiService {
    
    /**
     * Search for songs, albums, artists, playlists
     */
    @POST("search")
    Call<SearchResponse> search(@Body Map<String, Object> body);
    
    /**
     * Get home page feed
     */
    @POST("browse")
    Call<HomePageResponse> getHomePage(@Body Map<String, Object> body);
    
    /**
     * Get stream URL for a video
     */
    @POST("player")
    Call<Map<String, Object>> getPlayer(@Body Map<String, Object> body);
    
    /**
     * Get next (related songs, queue)
     */
    @POST("next")
    Call<Map<String, Object>> getNext(@Body Map<String, Object> body);
    
    /**
     * Get album details
     */
    @POST("browse")
    Call<Map<String, Object>> getAlbum(@Body Map<String, Object> body);
    
    /**
     * Get artist details
     */
    @POST("browse")
    Call<Map<String, Object>> getArtist(@Body Map<String, Object> body);
    
    /**
     * Get playlist details
     */
    @POST("browse")
    Call<Map<String, Object>> getPlaylist(@Body Map<String, Object> body);
}
