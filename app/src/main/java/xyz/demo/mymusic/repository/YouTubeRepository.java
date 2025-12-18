package xyz.demo.mymusic.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import xyz.demo.mymusic.api.RetrofitClient;
import xyz.demo.mymusic.api.YouTubeApiService;
import xyz.demo.mymusic.api.models.HomePageResponse;
import xyz.demo.mymusic.api.models.SearchResponse;
import xyz.demo.mymusic.api.models.StreamInfo;
import xyz.demo.mymusic.api.models.YTAlbumItem;
import xyz.demo.mymusic.api.models.YTArtistItem;
import xyz.demo.mymusic.api.models.YTPlaylistItem;
import xyz.demo.mymusic.api.models.YTSongItem;
import xyz.demo.mymusic.constants.AppConstants;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Artist;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.utils.PreferencesManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository for YouTube Music API operations
 * Integrates both direct Retrofit API
 */
public class YouTubeRepository {
    
    private final YouTubeApiService apiService;
    private final PreferencesManager preferencesManager;
    private final ExecutorService executorService;
    private final Context context;
    
    public YouTubeRepository(Context context) {
        this.context = context;
        this.apiService = RetrofitClient.getApiService();
        this.preferencesManager = new PreferencesManager(context);
        this.executorService = Executors.newCachedThreadPool();
    }
    
    /**
     * Search for songs
     */
    public LiveData<List<Song>> searchSongs(String query) {
        MutableLiveData<List<Song>> result = new MutableLiveData<>();
        
        Map<String, Object> body = createSearchBody(query, "songs");
        
        apiService.search(body).enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Song> songs = convertYTSongsToSongs(response.body().getSongs());
                    result.postValue(songs);
                } else {
                    result.postValue(new ArrayList<>());
                }
            }
            
            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                result.postValue(new ArrayList<>());
            }
        });
        
        return result;
    }
    
    /**
     * Search for albums
     */
    public LiveData<List<Album>> searchAlbums(String query) {
        MutableLiveData<List<Album>> result = new MutableLiveData<>();
        
        Map<String, Object> body = createSearchBody(query, "albums");
        
        apiService.search(body).enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Album> albums = convertYTAlbumsToAlbums(response.body().getAlbums());
                    result.postValue(albums);
                } else {
                    result.postValue(new ArrayList<>());
                }
            }
            
            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                result.postValue(new ArrayList<>());
            }
        });
        
        return result;
    }
    
    /**
     * Search for artists
     */
    public LiveData<List<Artist>> searchArtists(String query) {
        MutableLiveData<List<Artist>> result = new MutableLiveData<>();
        
        Map<String, Object> body = createSearchBody(query, "artists");
        
        apiService.search(body).enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Artist> artists = convertYTArtistsToArtists(response.body().getArtists());
                    result.postValue(artists);
                } else {
                    result.postValue(new ArrayList<>());
                }
            }
            
            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                result.postValue(new ArrayList<>());
            }
        });
        
        return result;
    }
    
    /**
     * Get home page feed
     */
    public LiveData<HomePageResponse> getHomePage() {
        MutableLiveData<HomePageResponse> result = new MutableLiveData<>();
        
        Map<String, Object> body = createBrowseBody("FEmusic_home");
        
        apiService.getHomePage(body).enqueue(new Callback<HomePageResponse>() {
            @Override
            public void onResponse(Call<HomePageResponse> call, Response<HomePageResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.postValue(response.body());
                } else {
                    result.postValue(new HomePageResponse());
                }
            }
            
            @Override
            public void onFailure(Call<HomePageResponse> call, Throwable t) {
                result.postValue(new HomePageResponse());
            }
        });
        
        return result;
    }
    
    /**
     * Get stream URL for a song
     */
    public void getStreamUrl(String videoId, StreamUrlCallback callback) {
        Map<String, Object> body = createPlayerBody(videoId);
        
        apiService.getPlayer(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String streamUrl = parseStreamUrl(response.body());
                    if (callback != null) {
                        callback.onSuccess(streamUrl);
                    }
                } else {
                    if (callback != null) {
                        callback.onError("Failed to get stream URL");
                    }
                }
            }
            
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                if (callback != null) {
                    callback.onError(t.getMessage());
                }
            }
        });
    }
    
    // ========== Helper Methods ==========
    
    private Map<String, Object> createSearchBody(String query, String type) {
        Map<String, Object> body = new HashMap<>();
        body.put("query", query);
        body.put("params", type);
        
        Map<String, String> context = new HashMap<>();
        context.put("client", "WEB_REMIX");
        body.put("context", context);
        
        return body;
    }
    
    private Map<String, Object> createBrowseBody(String browseId) {
        Map<String, Object> body = new HashMap<>();
        body.put("browseId", browseId);
        
        Map<String, String> context = new HashMap<>();
        context.put("client", "WEB_REMIX");
        body.put("context", context);
        
        return body;
    }
    
    private Map<String, Object> createPlayerBody(String videoId) {
        Map<String, Object> body = new HashMap<>();
        body.put("videoId", videoId);
        
        Map<String, String> context = new HashMap<>();
        context.put("client", "ANDROID_MUSIC");
        body.put("context", context);
        
        return body;
    }
    
    private String parseStreamUrl(Map<String, Object> playerResponse) {
        // Simplified parsing - actual implementation would be more complex
        // This would typically parse the streaming formats and select the best quality
        try {
            Map<String, Object> streamingData = (Map<String, Object>) playerResponse.get("streamingData");
            if (streamingData != null) {
                List<Map<String, Object>> formats = (List<Map<String, Object>>) streamingData.get("adaptiveFormats");
                if (formats != null && !formats.isEmpty()) {
                    // Get the best audio format
                    for (Map<String, Object> format : formats) {
                        String mimeType = (String) format.get("mimeType");
                        if (mimeType != null && mimeType.contains("audio")) {
                            return (String) format.get("url");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // ========== Conversion Methods ==========
    
    private List<Song> convertYTSongsToSongs(List<YTSongItem> ytSongs) {
        List<Song> songs = new ArrayList<>();
        if (ytSongs != null) {
            for (YTSongItem ytSong : ytSongs) {
                Song song = new Song(ytSong.getVideoId());
                song.setTitle(ytSong.getTitle());
                song.setArtistName(ytSong.getArtists());
                song.setAlbumName(ytSong.getAlbum());
                song.setThumbnailUrl(ytSong.getThumbnailUrl());
                song.setDuration(ytSong.getDuration());
                song.setVideoId(ytSong.getVideoId());
                songs.add(song);
            }
        }
        return songs;
    }
    
    private List<Album> convertYTAlbumsToAlbums(List<YTAlbumItem> ytAlbums) {
        List<Album> albums = new ArrayList<>();
        if (ytAlbums != null) {
            for (YTAlbumItem ytAlbum : ytAlbums) {
                Album album = new Album(ytAlbum.getBrowseId());
                album.setTitle(ytAlbum.getTitle());
                album.setArtistName(ytAlbum.getArtists());
                album.setThumbnailUrl(ytAlbum.getThumbnailUrl());
                album.setYear(ytAlbum.getYear());
                album.setBrowseId(ytAlbum.getBrowseId());
                albums.add(album);
            }
        }
        return albums;
    }
    
    private List<Artist> convertYTArtistsToArtists(List<YTArtistItem> ytArtists) {
        List<Artist> artists = new ArrayList<>();
        if (ytArtists != null) {
            for (YTArtistItem ytArtist : ytArtists) {
                Artist artist = new Artist(ytArtist.getBrowseId());
                artist.setName(ytArtist.getName());
                artist.setThumbnailUrl(ytArtist.getThumbnailUrl());
                artist.setBrowseId(ytArtist.getBrowseId());
                artists.add(artist);
            }
        }
        return artists;
    }
    
    // ========== Callback Interface ==========
    
    public interface StreamUrlCallback {
        void onSuccess(String streamUrl);
        void onError(String error);
    }
}
