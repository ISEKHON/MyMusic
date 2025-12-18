package xyz.demo.mymusic.playback;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.ResolvingDataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.okhttp.OkHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import okhttp3.OkHttpClient;
import xyz.demo.mymusic.models.MediaQueue;
import xyz.demo.mymusic.models.PlaybackState;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.managers.QueueManager;
import xyz.demo.mymusic.repository.MusicRepository;
import java.util.ArrayList;
import java.util.List;

public class PlaybackManager {
    
    private static final String TAG = "PlaybackManager";
    private static final long UPDATE_INTERVAL_MS = 1000; // Update every second
    private static PlaybackManager instance;
    private final Context context;
    private ExoPlayer player;
    private MediaQueue mediaQueue;
    private final MutableLiveData<PlaybackState> playbackStateLiveData;
    private final MutableLiveData<List<Song>> queueLiveData;
    private final Handler updateHandler;
    private final Runnable updateRunnable;
    private QueueManager queueManager;
    private MusicRepository musicRepository;
    
    private PlaybackManager(Context context) {
        this.context = context.getApplicationContext();
        this.playbackStateLiveData = new MutableLiveData<>();
        this.queueLiveData = new MutableLiveData<>();
        this.mediaQueue = new MediaQueue();
        this.musicRepository = new MusicRepository(context);
        this.updateHandler = new Handler(Looper.getMainLooper());
        this.updateRunnable = new Runnable() {
            @Override
            public void run() {
                if (player != null && player.isPlaying()) {
                    updatePlaybackState();
                }
                updateHandler.postDelayed(this, UPDATE_INTERVAL_MS);
            }
        };
        initializePlayer();
        updatePlaybackState();
        startPeriodicUpdates();
        
        // Initialize QueueManager after PlaybackManager is ready
        this.queueManager = new QueueManager(this);
    }
    
    public static synchronized PlaybackManager getInstance(Context context) {
        if (instance == null) {
            instance = new PlaybackManager(context);
        }
        return instance;
    }
    
    private void initializePlayer() {
        // Create OkHttp client (no special headers needed with proper client)
        OkHttpClient okHttpClient = new OkHttpClient.Builder().build();
        
        // Create OkHttp DataSource Factory
        OkHttpDataSource.Factory okHttpDataSourceFactory = new OkHttpDataSource.Factory(okHttpClient);
        
        // Create DefaultDataSource Factory
        DefaultDataSource.Factory baseDataSourceFactory = new DefaultDataSource.Factory(
            context,
            okHttpDataSourceFactory
        );
        
        // Create ResolvingDataSource.Factory that resolves videoId to stream URL
        ResolvingDataSource.Factory resolvingDataSourceFactory = new ResolvingDataSource.Factory(
            baseDataSourceFactory,
            dataSpec -> {
                // Extract videoId from URI since dataSpec.key might be null
                String videoId = null;
                if (dataSpec.key != null && !dataSpec.key.isEmpty()) {
                    videoId = dataSpec.key;
                    Log.d(TAG, "ResolvingDataSource using key: " + videoId);
                } else if (dataSpec.uri != null) {
                    // Extract videoId from URI: https://music.youtube.com/watch?v=VIDEO_ID
                    String uriString = dataSpec.uri.toString();
                    if (uriString.contains("?v=")) {
                        videoId = uriString.substring(uriString.indexOf("?v=") + 3);
                        // Remove any additional parameters
                        if (videoId.contains("&")) {
                            videoId = videoId.substring(0, videoId.indexOf("&"));
                        }
                        Log.d(TAG, "ResolvingDataSource extracted videoId from URI: " + videoId);
                    }
                }
                
                if (videoId == null || videoId.isEmpty()) {
                    Log.d(TAG, "No videoId found, returning original dataSpec");
                    return dataSpec;
                }
                
                // Use Kotlin bridge to synchronously resolve stream URL
                String streamUrl = StreamUrlResolver.INSTANCE.resolveStreamUrl(videoId);
                
                if (streamUrl != null) {
                    Log.d(TAG, "Returning resolved stream URL");
                    return dataSpec.withUri(android.net.Uri.parse(streamUrl));
                }
                
                Log.e(TAG, "Failed to resolve stream URL, returning original dataSpec");
                return dataSpec;
            }
        );
        
        // Create MediaSource Factory
        DefaultMediaSourceFactory mediaSourceFactory = new DefaultMediaSourceFactory(resolvingDataSourceFactory);
        
        // Build player with custom DataSource
        player = new ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build();
            
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY && queueManager != null) {
                    // Song started playing, check if we need to load more
                    queueManager.checkAndLoadMore(mediaQueue.getCurrentSong());
                } else if (playbackState == Player.STATE_ENDED) {
                    // Song ended, play next if available
                    if (mediaQueue.hasNext()) {
                        next();
                    }
                }
                updatePlaybackState();
            }
            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                updatePlaybackState();
            }
        });
    }
    
    public void playSongs(List<Song> songs, int startIndex) {
        if (songs == null || songs.isEmpty()) return;
        
        // Reset queue manager for new queue
        if (queueManager != null) {
            queueManager.reset();
        }
        
        mediaQueue.setQueue(songs);
        if (startIndex > 0 && startIndex < songs.size()) {
            for (int i = 0; i < startIndex; i++) {
                mediaQueue.next();
            }
        }
        queueLiveData.postValue(new ArrayList<>(songs));
        playSong(songs.get(startIndex));
    }
    
    public void playSong(Song song) {
        if (song == null) return;
        
        Log.d(TAG, "playSong called for videoId: " + song.getVideoId());
        
        // Add song to queue if not already there
        if (mediaQueue.getCurrentSong() == null || 
            !song.getVideoId().equals(mediaQueue.getCurrentSong().getVideoId())) {
            List<Song> singleSongQueue = new ArrayList<>();
            singleSongQueue.add(song);
            mediaQueue.setQueue(singleSongQueue);
            queueLiveData.postValue(singleSongQueue);
        }
        
        // Add to recently played
        addToRecentlyPlayed(song);
        
        // Validate videoId before creating MediaItem
        String videoId = song.getVideoId();
        if (videoId == null || videoId.isEmpty()) {
            Log.e(TAG, "Cannot play song: videoId is null or empty for song: " + song.getTitle());
            return;
        }
        
        // Use custom URI scheme with videoId in path so ResolvingDataSource can extract it
        MediaItem mediaItem = new MediaItem.Builder()
            .setMediaId(videoId)
            .setUri("https://music.youtube.com/watch?v=" + videoId)
            .build();
        
        Log.d(TAG, "MediaItem created - ID: " + mediaItem.mediaId + ", URI: " + mediaItem.localConfiguration.uri);
        
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
        updatePlaybackState();
        
        // Check if we need to load similar songs
        if (queueManager != null) {
            queueManager.checkAndLoadMore(song);
        }
    }
    
    /**
     * Add song to recently played
     */
    private void addToRecentlyPlayed(Song song) {
        if (song == null) return;
        
        // Run in background thread
        new Thread(() -> {
            try {
                musicRepository.insertSong(song);
                musicRepository.incrementPlayCount(song.getId());
                Log.d(TAG, "Added to recently played: " + song.getTitle());
            } catch (Exception e) {
                Log.e(TAG, "Error adding to recently played", e);
            }
        }).start();
    }
    
    public void play() {
        player.play();
        updatePlaybackState();
    }
    
    public void pause() {
        player.pause();
        updatePlaybackState();
    }
    
    public void togglePlayPause() {
        if (player.isPlaying()) {
            pause();
        } else {
            play();
        }
    }
    
    public void next() {
        if (mediaQueue.hasNext()) {
            Song nextSong = mediaQueue.next();
            if (nextSong != null) {
                playSong(nextSong);
            }
        }
    }
    
    public void previous() {
        if (mediaQueue.hasPrevious()) {
            Song prevSong = mediaQueue.previous();
            if (prevSong != null) {
                playSong(prevSong);
            }
        }
    }
    
    public void seekTo(long positionMs) {
        player.seekTo(positionMs);
        updatePlaybackState();
    }
    
    public void skipToQueueItem(int position) {
        if (position >= 0 && position < mediaQueue.size()) {
            Song song = mediaQueue.skipTo(position);
            if (song != null) {
                playSong(song);
            }
        }
    }
    
    private PlaybackState.RepeatMode repeatMode = PlaybackState.RepeatMode.OFF;
    
    public void setRepeatMode(PlaybackState.RepeatMode mode) {
        this.repeatMode = mode;
        switch (mode) {
            case OFF:
                player.setRepeatMode(Player.REPEAT_MODE_OFF);
                break;
            case ONE:
                player.setRepeatMode(Player.REPEAT_MODE_ONE);
                break;
            case ALL:
                player.setRepeatMode(Player.REPEAT_MODE_ALL);
                break;
        }
        updatePlaybackState();
    }
    
    public void cycleRepeatMode() {
        PlaybackState.RepeatMode next;
        switch (repeatMode) {
            case OFF:
                next = PlaybackState.RepeatMode.ALL;
                break;
            case ALL:
                next = PlaybackState.RepeatMode.ONE;
                break;
            default:
                next = PlaybackState.RepeatMode.OFF;
                break;
        }
        setRepeatMode(next);
    }
    
    public void setShuffleEnabled(boolean enabled) {
        mediaQueue.setShuffleEnabled(enabled);
        player.setShuffleModeEnabled(enabled);
        updatePlaybackState();
        queueLiveData.postValue(mediaQueue.getQueue());
    }
    
    public void toggleShuffle() {
        setShuffleEnabled(!mediaQueue.isShuffleEnabled());
    }
    
    public void setPlaybackSpeed(float speed) {
        player.setPlaybackSpeed(speed);
        updatePlaybackState();
    }
    
    public void addToQueue(Song song) {
        mediaQueue.addToQueue(song);
        queueLiveData.postValue(mediaQueue.getQueue());
    }
    
    public void addNext(Song song) {
        mediaQueue.addNext(song);
        queueLiveData.postValue(mediaQueue.getQueue());
    }
    
    public List<Song> getQueue() {
        return mediaQueue.getQueue();
    }
    
    public LiveData<PlaybackState> getPlaybackStateLiveData() {
        return playbackStateLiveData;
    }
    
    public LiveData<List<Song>> getQueueLiveData() {
        return queueLiveData;
    }
    
    private void updatePlaybackState() {
        PlaybackState state = new PlaybackState();
        state.setPlaying(player.isPlaying());
        state.setCurrentPosition(player.getCurrentPosition());
        state.setDuration(player.getDuration());
        state.setCurrentSong(mediaQueue.getCurrentSong());
        state.setRepeatMode(repeatMode);
        state.setShuffleEnabled(mediaQueue.isShuffleEnabled());
        state.setPlaybackSpeed(player.getPlaybackParameters().speed);
        playbackStateLiveData.postValue(state);
        
        // Log for debugging
        if (mediaQueue.getCurrentSong() != null) {
            Log.d(TAG, "PlaybackState updated - Song: " + mediaQueue.getCurrentSong().getTitle() + 
                  ", Playing: " + player.isPlaying() + 
                  ", Position: " + player.getCurrentPosition() + 
                  ", Duration: " + player.getDuration());
        }
    }
    
    private void startPeriodicUpdates() {
        updateHandler.post(updateRunnable);
    }
    
    private void stopPeriodicUpdates() {
        updateHandler.removeCallbacks(updateRunnable);
    }
    
    public void release() {
        stopPeriodicUpdates();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
