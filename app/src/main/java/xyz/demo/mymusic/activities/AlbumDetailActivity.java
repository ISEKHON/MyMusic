package xyz.demo.mymusic.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import xyz.demo.mymusic.R;
import xyz.demo.mymusic.adapters.SongAdapter;
import xyz.demo.mymusic.databinding.ActivityAlbumDetailBinding;
import xyz.demo.mymusic.playback.PlaybackManager;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.viewmodels.AlbumDetailViewModel;
import java.util.Collections;
import java.util.List;

/**
 * Activity to display album details and songs
 */
public class AlbumDetailActivity extends AppCompatActivity {
    
    private static final String TAG = "AlbumDetailActivity";
    public static final String EXTRA_BROWSE_ID = "browse_id";
    public static final String EXTRA_ALBUM_TITLE = "album_title";
    
    private ActivityAlbumDetailBinding binding;
    private AlbumDetailViewModel viewModel;
    private SongAdapter songAdapter;
    private PlaybackManager playbackManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAlbumDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        // Get album ID from intent
        String browseId = getIntent().getStringExtra(EXTRA_BROWSE_ID);
        String albumTitle = getIntent().getStringExtra(EXTRA_ALBUM_TITLE);
        
        if (browseId == null) {
            Toast.makeText(this, "Invalid album", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Set initial title if provided
        if (albumTitle != null) {
            binding.collapsingToolbar.setTitle(albumTitle);
        }
        
        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(AlbumDetailViewModel.class);
        playbackManager = PlaybackManager.getInstance(this);
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup observers
        observeViewModel();
        
        // Setup click listeners
        setupClickListeners();
        
        // Load album data
        viewModel.loadAlbum(browseId);
    }
    
    private void setupRecyclerView() {
        songAdapter = new SongAdapter();
        binding.songsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.songsRecyclerView.setAdapter(songAdapter);
        
        songAdapter.setOnSongClickListener((song, position) -> {
            Log.d(TAG, "Song clicked: " + song.getTitle() + " at position " + position);
            List<Song> songs = viewModel.getSongs().getValue();
            if (songs != null && !songs.isEmpty()) {
                playbackManager.playSongs(songs, position);
            }
        });
    }
    
    private void observeViewModel() {
        // Observe album
        viewModel.getAlbum().observe(this, album -> {
            if (album != null) {
                updateAlbumUI(album);
            }
        });
        
        // Observe songs
        viewModel.getSongs().observe(this, songs -> {
            if (songs != null && !songs.isEmpty()) {
                songAdapter.setSongs(songs);
                binding.songsRecyclerView.setVisibility(View.VISIBLE);
                binding.emptyState.setVisibility(View.GONE);
                binding.albumSongCount.setText(getString(R.string.song_count, songs.size()));
            } else {
                binding.songsRecyclerView.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.albumSongCount.setText(getString(R.string.song_count, 0));
            }
        });
        
        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null) {
                binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
        
        // Observe error messages
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateAlbumUI(Album album) {
        binding.collapsingToolbar.setTitle(album.getTitle());
        binding.albumTitle.setText(album.getTitle());
        binding.albumArtist.setText(album.getArtistName());
        
        if (album.getYear() > 0) {
            binding.albumYear.setText(String.valueOf(album.getYear()));
            binding.albumYear.setVisibility(View.VISIBLE);
        } else {
            binding.albumYear.setVisibility(View.GONE);
        }
        
        // Load album cover
        Glide.with(this)
            .load(album.getThumbnailUrl())
            .transform(new RoundedCorners(16))
            .placeholder(R.drawable.ic_album)
            .error(R.drawable.ic_album)
            .into(binding.albumCoverLarge);
    }
    
    private void setupClickListeners() {
        // Play button - play all songs
        binding.playButton.setOnClickListener(v -> {
            List<Song> songs = viewModel.getSongs().getValue();
            if (songs != null && !songs.isEmpty()) {
                playbackManager.playSongs(songs, 0);
                Toast.makeText(this, "Playing album", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No songs available", Toast.LENGTH_SHORT).show();
            }
        });
        
        // Shuffle button - shuffle and play
        binding.shuffleButton.setOnClickListener(v -> {
            List<Song> songs = viewModel.getSongs().getValue();
            if (songs != null && !songs.isEmpty()) {
                List<Song> shuffled = List.copyOf(songs);
                Collections.shuffle(shuffled);
                playbackManager.playSongs(shuffled, 0);
                Toast.makeText(this, "Shuffling album", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No songs available", Toast.LENGTH_SHORT).show();
            }
        });
        
        // Toolbar back button
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
