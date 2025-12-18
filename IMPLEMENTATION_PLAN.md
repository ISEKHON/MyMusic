# MyMusic - Complete Implementation Plan
## Metrolist Features Implementation in Java

---

## 📋 OVERVIEW

This document outlines the complete implementation plan for recreating Metrolist (YouTube Music Client) in Java for the MyMusic project. Metrolist is currently built with Kotlin + Jetpack Compose, and we'll convert all features to Java with XML layouts.

---

## 🎯 CORE FEATURES TO IMPLEMENT

### 1. **Music Streaming**
- Play any song/video from YouTube Music
- Background playback with notification controls
- Audio quality selection (Low, Medium, High)
- Cache songs for offline playback
- Audio normalization
- Skip silence functionality
- Tempo/pitch adjustment

### 2. **Home Feed**
- Personalized quick picks
- Forgotten favorites recommendations
- Keep listening section
- Similar recommendations
- Account playlists (if logged in)
- Mood and genres browsing
- New releases
- Charts

### 3. **Search**
- Search songs, albums, artists, videos, playlists
- Search suggestions
- Search history
- Filter by type (Songs, Albums, Artists, Playlists)
- Online and local search

### 4. **Library Management**
- Songs library with sorting options
- Albums library
- Artists library
- Playlists management (create, edit, delete)
- Liked songs
- Downloaded songs
- Recently played
- Most played

### 5. **Player Controls**
- Full-screen player UI
- Mini player (bottom bar)
- Play/Pause, Next, Previous
- Seek bar with current/total time
- Shuffle and Repeat modes
- Queue management
- Volume control
- Like/Unlike songs
- Add to playlist
- Share song
- Sleep timer

### 6. **Lyrics**
- Live synchronized lyrics
- Plain lyrics fallback
- Multiple lyrics sources (LrcLib, YouTube)
- Scroll to current line

### 7. **Additional Features**
- YouTube Music account login
- Sync library with account
- Import/Export playlists
- Local playlist management
- Reorder songs in queue/playlist
- Theme support (Light, Dark, Black, Dynamic)
- Material Design 3
- Download manager
- Statistics (most played, listening time)

---

## 🏗️ ARCHITECTURE

### **Technology Stack**
- **Language**: Java
- **UI**: XML Layouts + ViewBinding
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room
- **Networking**: Retrofit + OkHttp
- **Media Player**: ExoPlayer (Media3)
- **Image Loading**: Glide
- **Dependency Injection**: Manual (or Dagger if needed)
- **Async**: Executors + LiveData
- **Coroutines Alternative**: RxJava or AsyncTask with Executors

---

## 📦 PROJECT STRUCTURE

```
MyMusic/
├── app/
│   └── src/
│       └── main/
│           ├── java/xyz/demo/mymusic/
│           │   ├── activities/
│           │   │   ├── MainActivity.java
│           │   │   ├── PlayerActivity.java
│           │   │   └── SearchActivity.java
│           │   ├── fragments/
│           │   │   ├── HomeFragment.java
│           │   │   ├── SearchFragment.java
│           │   │   ├── LibraryFragment.java
│           │   │   └── player/
│           │   │       ├── PlayerFragment.java
│           │   │       └── MiniPlayerFragment.java
│           │   ├── adapters/
│           │   │   ├── SongAdapter.java
│           │   │   ├── AlbumAdapter.java
│           │   │   ├── ArtistAdapter.java
│           │   │   └── PlaylistAdapter.java
│           │   ├── models/
│           │   │   ├── Song.java
│           │   │   ├── Album.java
│           │   │   ├── Artist.java
│           │   │   └── Playlist.java
│           │   ├── database/
│           │   │   ├── MusicDatabase.java
│           │   │   ├── dao/
│           │   │   │   ├── SongDao.java
│           │   │   │   ├── AlbumDao.java
│           │   │   │   ├── ArtistDao.java
│           │   │   │   └── PlaylistDao.java
│           │   │   └── entities/
│           │   │       ├── SongEntity.java
│           │   │       ├── AlbumEntity.java
│           │   │       └── ArtistEntity.java
│           │   ├── service/
│           │   │   ├── MusicService.java
│           │   │   └── PlayerConnection.java
│           │   ├── repository/
│           │   │   ├── MusicRepository.java
│           │   │   └── YouTubeRepository.java
│           │   ├── viewmodels/
│           │   │   ├── HomeViewModel.java
│           │   │   ├── SearchViewModel.java
│           │   │   ├── LibraryViewModel.java
│           │   │   └── PlayerViewModel.java
│           │   ├── api/
│           │   │   ├── YouTubeService.java
│           │   │   └── models/
│           │   ├── utils/
│           │   │   ├── PlayerUtils.java
│           │   │   ├── CacheManager.java
│           │   │   └── DownloadManager.java
│           │   └── constants/
│           │       └── AppConstants.java
│           └── res/
│               ├── layout/
│               │   ├── activity_main.xml
│               │   ├── fragment_home.xml
│               │   ├── fragment_search.xml
│               │   ├── fragment_library.xml
│               │   ├── fragment_player.xml
│               │   ├── fragment_mini_player.xml
│               │   ├── item_song.xml
│               │   ├── item_album.xml
│               │   └── item_artist.xml
│               ├── drawable/
│               ├── values/
│               └── menu/
└── innertube/
    └── src/
        └── main/
            └── java/xyz/demo/innertube/
                ├── InnerTube.java
                ├── YouTube.java
                └── models/
```

---

## 🔧 IMPLEMENTATION PHASES

### **PHASE 1: Core Architecture Setup** (Days 1-2)

#### 1.1 Update Dependencies
```gradle
dependencies {
    // Room Database
    implementation "androidx.room:room-runtime:2.6.1"
    annotationProcessor "androidx.room:room-compiler:2.6.1"
    
    // ExoPlayer (Media3)
    implementation "androidx.media3:media3-exoplayer:1.5.0"
    implementation "androidx.media3:media3-session:1.5.0"
    implementation "androidx.media3:media3-ui:1.5.0"
    
    // Networking
    implementation "com.squareup.retrofit2:retrofit:2.11.0"
    implementation "com.squareup.retrofit2:converter-gson:2.11.0"
    implementation "com.squareup.okhttp3:okhttp:4.12.0"
    
    // Image Loading
    implementation "com.github.bumptech.glide:glide:4.16.0"
    annotationProcessor "com.github.bumptech.glide:compiler:4.16.0"
    
    // Lifecycle
    implementation "androidx.lifecycle:lifecycle-viewmodel:2.8.7"
    implementation "androidx.lifecycle:lifecycle-livedata:2.8.7"
    
    // Material Design
    implementation "com.google.android.material:material:1.12.0"
    
    // ViewPager2 for tabs
    implementation "androidx.viewpager2:viewpager2:1.1.0"
    
    // SwipeRefreshLayout
    implementation "androidx.swiperefreshlayout:swiperefreshlayout:1.1.0"
}
```

#### 1.2 Create Base Classes
- `BaseActivity.java` - Common activity functionality
- `BaseFragment.java` - Common fragment functionality
- `BaseAdapter.java` - Common adapter functionality
- `AppConstants.java` - All constants

#### 1.3 Setup ViewBinding
Enable in build.gradle and create utility classes

---

### **PHASE 2: Database Layer** (Days 3-5)

#### 2.1 Database Entities

**SongEntity.java**
```java
@Entity(tableName = "songs")
public class SongEntity {
    @PrimaryKey
    @NonNull
    private String id;
    
    private String title;
    private String artistName;
    private String albumName;
    private String thumbnailUrl;
    private long duration;
    private boolean liked;
    private boolean downloaded;
    private long playCount;
    private long lastPlayedTime;
    private String videoId;
    
    // Getters and setters
}
```

**AlbumEntity.java**
```java
@Entity(tableName = "albums")
public class AlbumEntity {
    @PrimaryKey
    @NonNull
    private String id;
    
    private String title;
    private String artistName;
    private String thumbnailUrl;
    private int year;
    private int songCount;
    
    // Getters and setters
}
```

**ArtistEntity.java**
```java
@Entity(tableName = "artists")
public class ArtistEntity {
    @PrimaryKey
    @NonNull
    private String id;
    
    private String name;
    private String thumbnailUrl;
    private String description;
    private int albumCount;
    
    // Getters and setters
}
```

**PlaylistEntity.java**
```java
@Entity(tableName = "playlists")
public class PlaylistEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String name;
    private String description;
    private String thumbnailUrl;
    private long createdAt;
    private long modifiedAt;
    private int songCount;
    
    // Getters and setters
}
```

**SearchHistoryEntity.java**
**PlaylistSongCrossRef.java** (Junction table)
**LyricsEntity.java**

#### 2.2 DAOs (Data Access Objects)

**SongDao.java**
```java
@Dao
public interface SongDao {
    @Query("SELECT * FROM songs ORDER BY title ASC")
    LiveData<List<SongEntity>> getAllSongs();
    
    @Query("SELECT * FROM songs WHERE liked = 1")
    LiveData<List<SongEntity>> getLikedSongs();
    
    @Query("SELECT * FROM songs WHERE downloaded = 1")
    LiveData<List<SongEntity>> getDownloadedSongs();
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SongEntity song);
    
    @Update
    void update(SongEntity song);
    
    @Delete
    void delete(SongEntity song);
    
    @Query("SELECT * FROM songs WHERE id = :songId")
    LiveData<SongEntity> getSongById(String songId);
}
```

Similar DAOs for Album, Artist, Playlist, etc.

#### 2.3 Database Class

**MusicDatabase.java**
```java
@Database(entities = {
    SongEntity.class,
    AlbumEntity.class,
    ArtistEntity.class,
    PlaylistEntity.class,
    SearchHistoryEntity.class,
    PlaylistSongCrossRef.class,
    LyricsEntity.class
}, version = 1)
public abstract class MusicDatabase extends RoomDatabase {
    private static volatile MusicDatabase INSTANCE;
    
    public abstract SongDao songDao();
    public abstract AlbumDao albumDao();
    public abstract ArtistDao artistDao();
    public abstract PlaylistDao playlistDao();
    
    public static MusicDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (MusicDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        MusicDatabase.class,
                        "music_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
```

---

### **PHASE 3: InnerTube API Integration** (Days 6-9)

#### 3.1 Convert innertube module to Java
The existing innertube module is in Kotlin. Create Java equivalent:

**InnerTube.java** - Main API client
**YouTube.java** - Helper methods for parsing
**Models:**
- SongItem.java
- AlbumItem.java
- ArtistItem.java
- PlaylistItem.java
- SearchResult.java
- HomePage.java

#### 3.2 API Service Interface

**YouTubeApiService.java**
```java
public interface YouTubeApiService {
    @POST("search")
    Call<SearchResponse> search(@Body SearchRequest request);
    
    @POST("browse")
    Call<BrowseResponse> browse(@Body BrowseRequest request);
    
    @POST("player")
    Call<PlayerResponse> getPlayer(@Body PlayerRequest request);
    
    @POST("next")
    Call<NextResponse> getNext(@Body NextRequest request);
}
```

#### 3.3 YouTube Repository

**YouTubeRepository.java**
```java
public class YouTubeRepository {
    private final YouTubeApiService apiService;
    private final MusicDatabase database;
    
    public YouTubeRepository(Context context) {
        Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://music.youtube.com/youtubei/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build();
            
        this.apiService = retrofit.create(YouTubeApiService.class);
        this.database = MusicDatabase.getDatabase(context);
    }
    
    public LiveData<List<SongItem>> searchSongs(String query) {
        MutableLiveData<List<SongItem>> result = new MutableLiveData<>();
        
        apiService.search(new SearchRequest(query, "songs"))
            .enqueue(new Callback<SearchResponse>() {
                @Override
                public void onResponse(Call<SearchResponse> call, 
                                     Response<SearchResponse> response) {
                    if (response.isSuccessful()) {
                        result.setValue(response.body().getSongs());
                    }
                }
                
                @Override
                public void onFailure(Call<SearchResponse> call, Throwable t) {
                    result.setValue(null);
                }
            });
            
        return result;
    }
    
    // Similar methods for albums, artists, playlists
}
```

---

### **PHASE 4: Music Playback Service** (Days 10-14)

#### 4.1 MusicService (Foreground Service)

**MusicService.java**
```java
public class MusicService extends Service {
    private static final String CHANNEL_ID = "music_playback";
    private static final int NOTIFICATION_ID = 1;
    
    private ExoPlayer player;
    private MediaSession mediaSession;
    private LocalBroadcastManager broadcastManager;
    
    private List<MediaItem> queue = new ArrayList<>();
    private int currentIndex = 0;
    private boolean isPlaying = false;
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize ExoPlayer
        player = new ExoPlayer.Builder(this).build();
        player.addListener(playerListener);
        
        // Initialize MediaSession
        mediaSession = new MediaSession.Builder(this, player).build();
        
        broadcastManager = LocalBroadcastManager.getInstance(this);
        
        createNotificationChannel();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent.getAction();
        
        if (action != null) {
            switch (action) {
                case "PLAY":
                    play();
                    break;
                case "PAUSE":
                    pause();
                    break;
                case "NEXT":
                    playNext();
                    break;
                case "PREVIOUS":
                    playPrevious();
                    break;
            }
        }
        
        return START_STICKY;
    }
    
    public void playQueue(List<Song> songs, int startIndex) {
        queue.clear();
        for (Song song : songs) {
            queue.add(createMediaItem(song));
        }
        
        player.setMediaItems(queue, startIndex, 0);
        player.prepare();
        player.play();
        
        currentIndex = startIndex;
        isPlaying = true;
        
        updateNotification();
        broadcastPlaybackState();
    }
    
    private void play() {
        player.play();
        isPlaying = true;
        updateNotification();
        broadcastPlaybackState();
    }
    
    private void pause() {
        player.pause();
        isPlaying = false;
        updateNotification();
        broadcastPlaybackState();
    }
    
    private void updateNotification() {
        MediaItem currentItem = player.getCurrentMediaItem();
        if (currentItem == null) return;
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_music_note)
            .setContentTitle(currentItem.mediaMetadata.title)
            .setContentText(currentItem.mediaMetadata.artist)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .addAction(R.drawable.ic_skip_previous, "Previous", 
                       createPendingIntent("PREVIOUS"))
            .addAction(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play, 
                       isPlaying ? "Pause" : "Play",
                       createPendingIntent(isPlaying ? "PAUSE" : "PLAY"))
            .addAction(R.drawable.ic_skip_next, "Next", 
                       createPendingIntent("NEXT"));
        
        startForeground(NOTIFICATION_ID, builder.build());
    }
    
    // Player.Listener implementation
    private final Player.Listener playerListener = new Player.Listener() {
        @Override
        public void onPlaybackStateChanged(int state) {
            if (state == Player.STATE_ENDED) {
                playNext();
            }
        }
        
        @Override
        public void onMediaItemTransition(MediaItem mediaItem, int reason) {
            updateNotification();
            broadcastPlaybackState();
        }
    };
}
```

#### 4.2 PlayerConnection Helper

**PlayerConnection.java**
```java
public class PlayerConnection {
    private final Context context;
    private final MusicService.LocalBinder binder;
    private final MusicDatabase database;
    
    private MutableLiveData<Boolean> isPlaying = new MutableLiveData<>(false);
    private MutableLiveData<Song> currentSong = new MutableLiveData<>();
    private MutableLiveData<Long> currentPosition = new MutableLiveData<>(0L);
    
    public PlayerConnection(Context context, MusicService.LocalBinder binder, 
                          MusicDatabase database) {
        this.context = context;
        this.binder = binder;
        this.database = database;
        
        registerBroadcastReceiver();
    }
    
    public void playSong(Song song) {
        binder.playSong(song);
    }
    
    public void playQueue(List<Song> songs, int startIndex) {
        binder.playQueue(songs, startIndex);
    }
    
    public LiveData<Boolean> getIsPlaying() {
        return isPlaying;
    }
    
    public LiveData<Song> getCurrentSong() {
        return currentSong;
    }
}
```

---

### **PHASE 5: Home Screen** (Days 15-18)

#### 5.1 HomeFragment Layout

**fragment_home.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">
    
    <com.google.android.material.appbar.AppBarLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content">
        
        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            app:title="@string/home" />
    </com.google.android.material.appbar.AppBarLayout>
    
    <androidx.swiperefreshlayout.widget.SwipeRefreshLayout
        android:id="@+id/swipeRefresh"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:layout_behavior="@string/appbar_scrolling_view_behavior">
        
        <androidx.core.widget.NestedScrollView
            android:layout_width="match_parent"
            android:layout_height="match_parent">
            
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">
                
                <!-- Quick Picks Section -->
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/quick_picks"
                    android:textSize="20sp"
                    android:textStyle="bold" />
                
                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/recyclerQuickPicks"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:orientation="horizontal"
                    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />
                
                <!-- Keep Listening Section -->
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="24dp"
                    android:text="@string/keep_listening"
                    android:textSize="20sp"
                    android:textStyle="bold" />
                
                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/recyclerKeepListening"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp" />
                
                <!-- Similar Recommendations Section -->
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="24dp"
                    android:text="@string/similar_to"
                    android:textSize="20sp"
                    android:textStyle="bold" />
                
                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/recyclerSimilar"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp" />
                
            </LinearLayout>
        </androidx.core.widget.NestedScrollView>
    </androidx.swiperefreshlayout.widget.SwipeRefreshLayout>
</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

#### 5.2 HomeFragment

**HomeFragment.java**
```java
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    
    private SongAdapter quickPicksAdapter;
    private AlbumAdapter keepListeningAdapter;
    private SongAdapter similarAdapter;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, 
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        
        setupRecyclerViews();
        observeData();
        
        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.refresh();
        });
        
        viewModel.loadHomeData();
    }
    
    private void setupRecyclerViews() {
        // Quick Picks
        quickPicksAdapter = new SongAdapter(song -> {
            playSong(song);
        });
        binding.recyclerQuickPicks.setLayoutManager(
            new LinearLayoutManager(getContext(), 
                                   LinearLayoutManager.HORIZONTAL, false));
        binding.recyclerQuickPicks.setAdapter(quickPicksAdapter);
        
        // Keep Listening
        keepListeningAdapter = new AlbumAdapter(album -> {
            navigateToAlbum(album);
        });
        binding.recyclerKeepListening.setAdapter(keepListeningAdapter);
        
        // Similar Recommendations
        similarAdapter = new SongAdapter(song -> {
            playSong(song);
        });
        binding.recyclerSimilar.setAdapter(similarAdapter);
    }
    
    private void observeData() {
        viewModel.getQuickPicks().observe(getViewLifecycleOwner(), songs -> {
            quickPicksAdapter.submitList(songs);
        });
        
        viewModel.getKeepListening().observe(getViewLifecycleOwner(), albums -> {
            keepListeningAdapter.submitList(albums);
        });
        
        viewModel.getSimilarRecommendations().observe(getViewLifecycleOwner(), songs -> {
            similarAdapter.submitList(songs);
        });
        
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.swipeRefresh.setRefreshing(isLoading);
        });
    }
}
```

#### 5.3 HomeViewModel

**HomeViewModel.java**
```java
public class HomeViewModel extends ViewModel {
    private final MutableLiveData<List<Song>> quickPicks = new MutableLiveData<>();
    private final MutableLiveData<List<Album>> keepListening = new MutableLiveData<>();
    private final MutableLiveData<List<Song>> similarRecommendations = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    private final YouTubeRepository youtubeRepository;
    private final MusicRepository musicRepository;
    private final ExecutorService executor;
    
    public HomeViewModel(Application application) {
        youtubeRepository = new YouTubeRepository(application);
        musicRepository = new MusicRepository(application);
        executor = Executors.newSingleThreadExecutor();
    }
    
    public void loadHomeData() {
        isLoading.setValue(true);
        
        executor.execute(() -> {
            try {
                // Load quick picks from YouTube
                List<Song> picks = youtubeRepository.getQuickPicks();
                quickPicks.postValue(picks);
                
                // Load keep listening from local database
                List<Album> recent = musicRepository.getRecentlyPlayed();
                keepListening.postValue(recent);
                
                // Load similar recommendations
                Song lastPlayed = musicRepository.getLastPlayedSong();
                if (lastPlayed != null) {
                    List<Song> similar = youtubeRepository.getSimilarSongs(lastPlayed.getId());
                    similarRecommendations.postValue(similar);
                }
                
            } finally {
                isLoading.postValue(false);
            }
        });
    }
    
    public LiveData<List<Song>> getQuickPicks() {
        return quickPicks;
    }
    
    // Other getters...
}
```

---

### **PHASE 6: Search Feature** (Days 19-22)

#### 6.1 SearchFragment Layout

**fragment_search.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">
    
    <!-- Search Bar -->
    <com.google.android.material.search.SearchBar
        android:id="@+id/searchBar"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="@string/search_hint" />
    
    <!-- Filter Chips -->
    <com.google.android.material.chip.ChipGroup
        android:id="@+id/chipGroup"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="8dp"
        app:singleSelection="true">
        
        <com.google.android.material.chip.Chip
            android:id="@+id/chipAll"
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/all"
            android:checked="true" />
        
        <com.google.android.material.chip.Chip
            android:id="@+id/chipSongs"
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/songs" />
        
        <com.google.android.material.chip.Chip
            android:id="@+id/chipAlbums"
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/albums" />
        
        <com.google.android.material.chip.Chip
            android:id="@+id/chipArtists"
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/artists" />
        
        <com.google.android.material.chip.Chip
            android:id="@+id/chipPlaylists"
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/playlists" />
    </com.google.android.material.chip.ChipGroup>
    
    <!-- Results RecyclerView -->
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerResults"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />
    
    <!-- Empty State -->
    <TextView
        android:id="@+id/textEmpty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:text="@string/search_empty"
        android:visibility="gone" />
    
</LinearLayout>
```

#### 6.2 SearchFragment

**SearchFragment.java**
```java
public class SearchFragment extends Fragment {
    private FragmentSearchBinding binding;
    private SearchViewModel viewModel;
    
    private SearchResultAdapter adapter;
    private String currentFilter = "all";
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        
        setupSearchBar();
        setupFilters();
        setupRecyclerView();
        observeResults();
    }
    
    private void setupSearchBar() {
        binding.searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.search(s.toString(), currentFilter);
            }
            // Other methods...
        });
    }
    
    private void setupFilters() {
        binding.chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipSongs) {
                currentFilter = "songs";
            } else if (checkedId == R.id.chipAlbums) {
                currentFilter = "albums";
            } else if (checkedId == R.id.chipArtists) {
                currentFilter = "artists";
            } else if (checkedId == R.id.chipPlaylists) {
                currentFilter = "playlists";
            } else {
                currentFilter = "all";
            }
            
            String query = binding.searchBar.getText().toString();
            if (!query.isEmpty()) {
                viewModel.search(query, currentFilter);
            }
        });
    }
    
    private void setupRecyclerView() {
        adapter = new SearchResultAdapter(item -> {
            handleItemClick(item);
        });
        
        binding.recyclerResults.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerResults.setAdapter(adapter);
    }
    
    private void observeResults() {
        viewModel.getSearchResults().observe(getViewLifecycleOwner(), results -> {
            adapter.submitList(results);
            binding.textEmpty.setVisibility(
                results.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
```

---

### **PHASE 7: Player UI** (Days 23-27)

#### 7.1 Full Player Layout

**activity_player.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background">
    
    <!-- Album Art -->
    <ImageView
        android:id="@+id/imageAlbumArt"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_margin="32dp"
        android:scaleType="centerCrop"
        app:layout_constraintDimensionRatio="1:1"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintWidth_percent="0.8" />
    
    <!-- Song Title -->
    <TextView
        android:id="@+id/textTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="24dp"
        android:textSize="24sp"
        android:textStyle="bold"
        android:gravity="center"
        android:maxLines="2"
        android:ellipsize="end"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/imageAlbumArt" />
    
    <!-- Artist Name -->
    <TextView
        android:id="@+id/textArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:textSize="16sp"
        android:gravity="center"
        android:maxLines="1"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/textTitle" />
    
    <!-- Seek Bar -->
    <SeekBar
        android:id="@+id/seekBar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginTop="32dp"
        android:layout_marginHorizontal="24dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/textArtist" />
    
    <!-- Time Labels -->
    <TextView
        android:id="@+id/textCurrentTime"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="0:00"
        android:textSize="12sp"
        app:layout_constraintStart_toStartOf="@id/seekBar"
        app:layout_constraintTop_toBottomOf="@id/seekBar" />
    
    <TextView
        android:id="@+id/textTotalTime"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="0:00"
        android:textSize="12sp"
        app:layout_constraintEnd_toEndOf="@id/seekBar"
        app:layout_constraintTop_toBottomOf="@id/seekBar" />
    
    <!-- Control Buttons -->
    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/textCurrentTime">
        
        <ImageButton
            android:id="@+id/btnShuffle"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:src="@drawable/ic_shuffle"
            android:background="?attr/selectableItemBackgroundBorderless" />
        
        <ImageButton
            android:id="@+id/btnPrevious"
            android:layout_width="64dp"
            android:layout_height="64dp"
            android:layout_marginHorizontal="16dp"
            android:src="@drawable/ic_skip_previous"
            android:background="?attr/selectableItemBackgroundBorderless" />
        
        <com.google.android.material.floatingactionbutton.FloatingActionButton
            android:id="@+id/btnPlayPause"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:src="@drawable/ic_play"
            app:fabSize="normal" />
        
        <ImageButton
            android:id="@+id/btnNext"
            android:layout_width="64dp"
            android:layout_height="64dp"
            android:layout_marginHorizontal="16dp"
            android:src="@drawable/ic_skip_next"
            android:background="?attr/selectableItemBackgroundBorderless" />
        
        <ImageButton
            android:id="@+id/btnRepeat"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:src="@drawable/ic_repeat"
            android:background="?attr/selectableItemBackgroundBorderless" />
    </LinearLayout>
    
</androidx.constraintlayout.widget.ConstraintLayout>
```

#### 7.2 Mini Player Layout

**layout_mini_player.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="72dp"
    android:background="@color/surface"
    android:elevation="8dp">
    
    <ImageView
        android:id="@+id/imageThumbnail"
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:layout_margin="8dp"
        android:scaleType="centerCrop"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
    
    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:orientation="vertical"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@id/btnMiniPlayPause"
        app:layout_constraintStart_toEndOf="@id/imageThumbnail"
        app:layout_constraintTop_toTopOf="parent">
        
        <TextView
            android:id="@+id/textMiniTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="14sp"
            android:textStyle="bold"
            android:maxLines="1"
            android:ellipsize="end" />
        
        <TextView
            android:id="@+id/textMiniArtist"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textSize="12sp"
            android:maxLines="1"
            android:ellipsize="end" />
    </LinearLayout>
    
    <ImageButton
        android:id="@+id/btnMiniPlayPause"
        android:layout_width="48dp"
        android:layout_height="48dp"
        android:layout_marginEnd="8dp"
        android:src="@drawable/ic_play"
        android:background="?attr/selectableItemBackgroundBorderless"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@id/btnMiniNext"
        app:layout_constraintTop_toTopOf="parent" />
    
    <ImageButton
        android:id="@+id/btnMiniNext"
        android:layout_width="48dp"
        android:layout_height="48dp"
        android:layout_marginEnd="8dp"
        android:src="@drawable/ic_skip_next"
        android:background="?attr/selectableItemBackgroundBorderless"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
    
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

### **PHASE 8: Additional Features** (Days 28-35)

#### 8.1 Library Screen
- Songs list with sorting
- Albums grid/list
- Artists grid/list
- Playlists management

#### 8.2 Download Manager
- Download songs for offline
- Track download progress
- Manage downloaded files

#### 8.3 Queue Management
- View and edit queue
- Reorder songs
- Clear queue

#### 8.4 Lyrics Support
- Fetch lyrics from LrcLib
- Display synchronized lyrics
- Scroll to current line

#### 8.5 Settings
- Theme selection
- Audio quality
- Cache management
- Account settings

---

## 📊 KEY ADAPTERS

### SongAdapter.java
```java
public class SongAdapter extends RecyclerView.Adapter<SongAdapter.ViewHolder> {
    private List<Song> songs = new ArrayList<>();
    private OnSongClickListener listener;
    
    public interface OnSongClickListener {
        void onSongClick(Song song);
        void onSongLongClick(Song song);
    }
    
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_song, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Song song = songs.get(position);
        
        holder.textTitle.setText(song.getTitle());
        holder.textArtist.setText(song.getArtistName());
        
        Glide.with(holder.imageThumbnail)
            .load(song.getThumbnailUrl())
            .placeholder(R.drawable.placeholder_song)
            .into(holder.imageThumbnail);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSongClick(song);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onSongLongClick(song);
                return true;
            }
            return false;
        });
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageThumbnail;
        TextView textTitle;
        TextView textArtist;
        ImageButton btnMore;
        
        ViewHolder(View view) {
            super(view);
            imageThumbnail = view.findViewById(R.id.imageThumbnail);
            textTitle = view.findViewById(R.id.textTitle);
            textArtist = view.findViewById(R.id.textArtist);
            btnMore = view.findViewById(R.id.btnMore);
        }
    }
}
```

---

## 🎨 LAYOUTS

### item_song.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:padding="8dp">
    
    <ImageView
        android:id="@+id/imageThumbnail"
        android:layout_width="56dp"
        android:layout_height="56dp"
        android:scaleType="centerCrop"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />
    
    <TextView
        android:id="@+id/textTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:textSize="16sp"
        android:textStyle="bold"
        android:maxLines="1"
        android:ellipsize="end"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toEndOf="@id/imageThumbnail"
        app:layout_constraintTop_toTopOf="@id/imageThumbnail" />
    
    <TextView
        android:id="@+id/textArtist"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:textSize="14sp"
        android:maxLines="1"
        android:ellipsize="end"
        app:layout_constraintEnd_toStartOf="@id/btnMore"
        app:layout_constraintStart_toStartOf="@id/textTitle"
        app:layout_constraintTop_toBottomOf="@id/textTitle" />
    
    <ImageButton
        android:id="@+id/btnMore"
        android:layout_width="48dp"
        android:layout_height="48dp"
        android:src="@drawable/ic_more_vert"
        android:background="?attr/selectableItemBackgroundBorderless"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />
    
</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## ⚙️ CONFIGURATION

### AndroidManifest.xml
```xml
<manifest>
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    
    <application
        android:name=".MyMusicApplication"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:theme="@style/Theme.MyMusic">
        
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        
        <service
            android:name=".service.MusicService"
            android:exported="false"
            android:foregroundServiceType="mediaPlayback" />
    </application>
</manifest>
```

---

## 📝 TESTING CHECKLIST

- [ ] Play song from YouTube Music
- [ ] Background playback works
- [ ] Notification controls work
- [ ] Search functionality
- [ ] Home feed loads recommendations
- [ ] Library management (add/remove songs)
- [ ] Queue management
- [ ] Download songs
- [ ] Lyrics display
- [ ] Theme switching
- [ ] Playlist creation/editing

---

## 🚀 DEPLOYMENT TIMELINE

- **Week 1-2**: Core Architecture, Database, API Integration
- **Week 3-4**: Music Service, Playback Controls
- **Week 5-6**: UI Implementation (Home, Search, Library, Player)
- **Week 7**: Additional Features, Polish, Testing

**Total Estimated Time**: 7-8 weeks for complete implementation

---

## 📚 RESOURCES

- ExoPlayer Documentation: https://developer.android.com/media/media3/exoplayer
- Room Database: https://developer.android.com/training/data-storage/room
- Material Design 3: https://m3.material.io/
- Retrofit: https://square.github.io/retrofit/
- Glide: https://bumptech.github.io/glide/

---

## 🔄 CONVERSION NOTES

### Kotlin to Java Conversions:
1. **Coroutines** → Executors + Callbacks
2. **Flow/StateFlow** → LiveData
3. **Data Classes** → Regular classes with getters/setters
4. **Extension Functions** → Utility classes with static methods
5. **Sealed Classes** → Enums or inheritance
6. **Compose** → XML Layouts
7. **Kotlin Collections** → Java Collections
8. **?.let** → null checks with if statements
9. **Lambda syntax** → Anonymous inner classes

---

This plan provides a complete roadmap for implementing all Metrolist features in Java. We'll work in batches, starting with the core architecture and progressively building up to the full application.
