package xyz.demo.mymusic;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.bumptech.glide.Glide;
import xyz.demo.mymusic.activities.PlayerActivity;
import xyz.demo.mymusic.base.BaseActivity;
import xyz.demo.mymusic.databinding.ActivityMainBinding;
import xyz.demo.mymusic.fragments.HomeFragment;
import xyz.demo.mymusic.fragments.LibraryFragment;
import xyz.demo.mymusic.fragments.SearchFragment;
import xyz.demo.mymusic.models.PlaybackState;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.playback.PlaybackManager;

public class MainActivity extends BaseActivity<ActivityMainBinding> {
    
    private PlaybackManager playbackManager;
    private Fragment currentFragment;

    @Override
    protected ActivityMainBinding getViewBinding() {
        return ActivityMainBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void setupUI() {
        playbackManager = PlaybackManager.getInstance(this);
        
        setupBottomNavigation();
        setupMiniPlayer();
        
        // Load initial fragment
        if (currentFragment == null) {
            loadFragment(new HomeFragment());
        }
    }
    
    @Override
    protected void observeData() {
        observePlaybackState();
    }
    
    /**
     * Setup bottom navigation
     */
    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.navigation_home) {
                fragment = new HomeFragment();
            } else if (itemId == R.id.navigation_search) {
                fragment = new SearchFragment();
            } else if (itemId == R.id.navigation_library) {
                fragment = new LibraryFragment();
            }
            
            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
        
        // Set default selected item
        binding.bottomNavigation.setSelectedItemId(R.id.navigation_home);
    }
    
    /**
     * Load fragment into container
     */
    private void loadFragment(Fragment fragment) {
        if (fragment != null && !fragment.equals(currentFragment)) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.navHostFragment, fragment);
            transaction.commit();
            currentFragment = fragment;
        }
    }
    
    /**
     * Setup mini player click listeners
     */
    private void setupMiniPlayer() {
        binding.miniPlayer.getRoot().setOnClickListener(v -> {
            Intent intent = new Intent(this, PlayerActivity.class);
            startActivity(intent);
        });
        
        binding.miniPlayer.miniPlayerPlayPause.setOnClickListener(v -> {
            playbackManager.togglePlayPause();
        });
        
        binding.miniPlayer.miniPlayerNext.setOnClickListener(v -> {
            playbackManager.next();
        });
    }
    
    /**
     * Observe playback state changes
     */
    private void observePlaybackState() {
        Log.d("MainActivity", "Setting up playback state observer");
        playbackManager.getPlaybackStateLiveData().observe(this, this::updateMiniPlayer);
    }
    
    /**
     * Update mini player UI
     */
    private void updateMiniPlayer(PlaybackState state) {
        Log.d("MainActivity", "updateMiniPlayer called - state: " + state);
        
        if (state == null || state.getCurrentSong() == null) {
            Log.d("MainActivity", "State or song is null, hiding mini player");
            binding.miniPlayer.getRoot().setVisibility(View.GONE);
            return;
        }
        
        Song song = state.getCurrentSong();
        Log.d("MainActivity", "Updating mini player for song: " + song.getTitle());
        
        // Show mini player
        binding.miniPlayer.getRoot().setVisibility(View.VISIBLE);
        
        // Update song info
        binding.miniPlayer.miniPlayerTitle.setText(song.getTitle());
        binding.miniPlayer.miniPlayerArtist.setText(song.getArtistName());
        
        // Update thumbnail
        Glide.with(this)
            .load(song.getThumbnailUrl())
            .placeholder(R.drawable.ic_music_note)
            .error(R.drawable.ic_music_note)
            .into(binding.miniPlayer.miniPlayerThumbnail);
        
        // Update play/pause button
        if (state.isPlaying()) {
            binding.miniPlayer.miniPlayerPlayPause.setImageResource(R.drawable.ic_pause);
        } else {
            binding.miniPlayer.miniPlayerPlayPause.setImageResource(R.drawable.ic_play);
        }
        
        // Update progress
        int progress = state.getProgressPercent();
        binding.miniPlayer.miniPlayerProgress.setProgress(progress);
        
        // Enable marquee for title
        binding.miniPlayer.miniPlayerTitle.setSelected(true);
        
        Log.d("MainActivity", "Mini player updated successfully");
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // PlaybackManager is already initialized
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Don't unbind service to keep playback alive
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Only unbind, don't stop the service
        // Release PlaybackManager resources
        playbackManager.release();
    }
}


