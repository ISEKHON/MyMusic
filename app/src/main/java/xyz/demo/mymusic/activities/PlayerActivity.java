package xyz.demo.mymusic.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.SeekBar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.slider.Slider;
import xyz.demo.mymusic.R;
import xyz.demo.mymusic.adapters.QueueSongAdapter;
import xyz.demo.mymusic.base.BaseActivity;
import xyz.demo.mymusic.databinding.ActivityPlayerBinding;
import xyz.demo.mymusic.databinding.BottomSheetQueueBinding;
import xyz.demo.mymusic.databinding.BottomSheetLyricsBinding;
import xyz.demo.mymusic.models.PlaybackState;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.utils.FormatUtils;
import xyz.demo.mymusic.viewmodels.PlayerViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.List;

/**
 * Full Player Activity with controls, queue, and lyrics
 */
public class PlayerActivity extends BaseActivity<ActivityPlayerBinding> {
    
    private PlayerViewModel viewModel;
    private Handler progressHandler = new Handler(Looper.getMainLooper());
    private Runnable progressRunnable;
    private boolean isUserSeeking = false;
    
    @Override
    protected ActivityPlayerBinding getViewBinding() {
        return ActivityPlayerBinding.inflate(getLayoutInflater());
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(PlayerViewModel.class);
        super.onCreate(savedInstanceState);
    }
    
    @Override
    protected void setupUI() {
        setupToolbar();
        setupControlListeners();
        setupSeekBar();
        startProgressUpdates();
    }
    
    @Override
    protected void observeData() {
        observeViewModel();
    }
    
    /**
     * Setup toolbar
     */
    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    /**
     * Setup control button listeners
     */
    private void setupControlListeners() {
        // Play/Pause
        binding.playPauseButton.setOnClickListener(v -> {
            viewModel.togglePlayPause();
        });
        
        // Previous
        binding.previousButton.setOnClickListener(v -> {
            viewModel.previous();
        });
        
        // Next
        binding.nextButton.setOnClickListener(v -> {
            viewModel.next();
        });
        
        // Shuffle
        binding.shuffleButton.setOnClickListener(v -> {
            viewModel.toggleShuffle();
        });
        
        // Repeat
        binding.repeatButton.setOnClickListener(v -> {
            viewModel.cycleRepeatMode();
        });
        
        // Like
        binding.likeButton.setOnClickListener(v -> {
            viewModel.toggleLike();
        });
        
        // Queue
        binding.queueButton.setOnClickListener(v -> {
            showQueueBottomSheet();
        });
        
        // Lyrics
        binding.lyricsButton.setOnClickListener(v -> {
            showLyricsBottomSheet();
        });
        
        // Speed
        binding.speedButton.setOnClickListener(v -> {
            showSpeedDialog();
        });
        
        // Enable marquee for title
        binding.songTitleTextView.setSelected(true);
    }
    
    /**
     * Setup seek bar
     */
    private void setupSeekBar() {
        binding.seekBar.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(Slider slider) {
                isUserSeeking = true;
            }
            
            @Override
            public void onStopTrackingTouch(Slider slider) {
                isUserSeeking = false;
                long position = (long) (slider.getValue() * viewModel.getDuration() / 100);
                viewModel.seekTo(position);
            }
        });
        
        binding.seekBar.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                long position = (long) (value * viewModel.getDuration() / 100);
                binding.currentTimeTextView.setText(FormatUtils.formatDuration(position));
            }
        });
    }
    
    /**
     * Observe ViewModel
     */
    private void observeViewModel() {
        // Playback state
        viewModel.getPlaybackState().observe(this, this::updatePlayerUI);
        
        // Like status
        viewModel.getIsLiked().observe(this, isLiked -> {
            if (isLiked) {
                binding.likeButton.setImageResource(R.drawable.ic_favorite);
                binding.likeButton.setColorFilter(getColor(R.color.colorAccent));
            } else {
                binding.likeButton.setImageResource(R.drawable.ic_favorite_border);
                binding.likeButton.setColorFilter(getColor(android.R.color.darker_gray));
            }
        });
    }
    
    /**
     * Update player UI based on playback state
     */
    private void updatePlayerUI(PlaybackState state) {
        if (state == null || state.getCurrentSong() == null) {
            finish();
            return;
        }
        
        Song song = state.getCurrentSong();
        
        // Update song info
        binding.songTitleTextView.setText(song.getTitle());
        binding.artistNameTextView.setText(song.getArtistName());
        
        // Update album art
        Glide.with(this)
            .load(song.getThumbnailUrl())
            .transform(new RoundedCorners(48))
            .placeholder(R.drawable.ic_music_note)
            .error(R.drawable.ic_music_note)
            .into(binding.albumArtImageView);
        
        // Update play/pause button
        if (state.isPlaying()) {
            binding.playPauseButton.setImageResource(R.drawable.ic_pause);
        } else {
            binding.playPauseButton.setImageResource(R.drawable.ic_play);
        }
        
        // Update shuffle button
        if (state.isShuffleEnabled()) {
            binding.shuffleButton.setColorFilter(getColor(R.color.colorPrimary));
        } else {
            binding.shuffleButton.setColorFilter(getColor(android.R.color.darker_gray));
        }
        
        // Update repeat button
        switch (state.getRepeatMode()) {
            case OFF:
                binding.repeatButton.setImageResource(R.drawable.ic_repeat);
                binding.repeatButton.setColorFilter(getColor(android.R.color.darker_gray));
                break;
            case ONE:
                binding.repeatButton.setImageResource(R.drawable.ic_repeat_one);
                binding.repeatButton.setColorFilter(getColor(R.color.colorPrimary));
                break;
            case ALL:
                binding.repeatButton.setImageResource(R.drawable.ic_repeat);
                binding.repeatButton.setColorFilter(getColor(R.color.colorPrimary));
                break;
        }
        
        // Update duration
        binding.totalTimeTextView.setText(FormatUtils.formatDuration(state.getDuration()));
        
        // Update speed text
        float speed = state.getPlaybackSpeed();
        binding.speedTextView.setText(String.format("%.1fx", speed));
    }
    
    /**
     * Start progress updates
     */
    private void startProgressUpdates() {
        progressRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isUserSeeking) {
                    updateProgress();
                }
                progressHandler.postDelayed(this, 1000);
            }
        };
        progressHandler.post(progressRunnable);
    }
    
    /**
     * Update progress
     */
    private void updateProgress() {
        long currentPosition = viewModel.getCurrentPosition();
        long duration = viewModel.getDuration();
        
        if (duration > 0) {
            int progress = (int) ((currentPosition * 100) / duration);
            binding.seekBar.setValue(progress);
        }
        
        binding.currentTimeTextView.setText(FormatUtils.formatDuration(currentPosition));
    }
    
    /**
     * Show queue bottom sheet
     */
    private void showQueueBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        BottomSheetQueueBinding queueBinding = BottomSheetQueueBinding.inflate(getLayoutInflater());
        dialog.setContentView(queueBinding.getRoot());
        
        // Setup RecyclerView for "Up Next" songs
        QueueSongAdapter adapter = new QueueSongAdapter();
        queueBinding.queueRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        queueBinding.queueRecyclerView.setAdapter(adapter);
        
        // Observe queue
        viewModel.getQueue().observe(this, queue -> {
            if (queue == null || queue.isEmpty()) {
                queueBinding.queueRecyclerView.setVisibility(View.GONE);
                queueBinding.emptyQueueView.setVisibility(View.VISIBLE);
                queueBinding.currentSongThumbnail.setVisibility(View.GONE);
                queueBinding.currentSongTitle.setVisibility(View.GONE);
                queueBinding.currentSongArtist.setVisibility(View.GONE);
            } else {
                queueBinding.emptyQueueView.setVisibility(View.GONE);
                
                // Get current song
                Song currentSong = viewModel.getCurrentSong();
                
                if (currentSong != null) {
                    // Show current song in "Now Playing" section
                    queueBinding.currentSongTitle.setText(currentSong.getTitle());
                    queueBinding.currentSongArtist.setText(currentSong.getArtistName());
                    
                    Glide.with(this)
                        .load(currentSong.getThumbnailUrl())
                        .placeholder(R.drawable.ic_music_note)
                        .error(R.drawable.ic_music_note)
                        .into(queueBinding.currentSongThumbnail);
                    
                    queueBinding.currentSongThumbnail.setVisibility(View.VISIBLE);
                    queueBinding.currentSongTitle.setVisibility(View.VISIBLE);
                    queueBinding.currentSongArtist.setVisibility(View.VISIBLE);
                    
                    // Find current song index and show only songs after it in "Up Next"
                    int currentIndex = -1;
                    for (int i = 0; i < queue.size(); i++) {
                        if (queue.get(i).getVideoId() != null && 
                            queue.get(i).getVideoId().equals(currentSong.getVideoId())) {
                            currentIndex = i;
                            break;
                        }
                    }
                    
                    // Show only songs after current in "Up Next"
                    if (currentIndex >= 0 && currentIndex < queue.size() - 1) {
                        List<Song> upNextSongs = queue.subList(currentIndex + 1, queue.size());
                        adapter.submitList(new ArrayList<>(upNextSongs));
                        queueBinding.queueRecyclerView.setVisibility(View.VISIBLE);
                    } else {
                        // No songs after current
                        queueBinding.queueRecyclerView.setVisibility(View.GONE);
                    }
                } else {
                    // No current song, show all in queue
                    adapter.submitList(queue);
                    queueBinding.queueRecyclerView.setVisibility(View.VISIBLE);
                }
            }
        });
        
        // Item click - skip to song (adjust index since we're showing only "up next" songs)
        adapter.setOnItemClickListener((song, position) -> {
            // Find actual position in full queue
            List<Song> fullQueue = viewModel.getQueue().getValue();
            if (fullQueue != null) {
                Song currentSong = viewModel.getCurrentSong();
                int currentIndex = -1;
                
                if (currentSong != null) {
                    for (int i = 0; i < fullQueue.size(); i++) {
                        if (fullQueue.get(i).getVideoId() != null && 
                            fullQueue.get(i).getVideoId().equals(currentSong.getVideoId())) {
                            currentIndex = i;
                            break;
                        }
                    }
                }
                
                // Adjust position to account for current song
                int actualPosition = currentIndex >= 0 ? currentIndex + 1 + position : position;
                viewModel.skipToQueueItem(actualPosition);
            }
            dialog.dismiss();
        });
        
        // Remove button
        adapter.setOnRemoveClickListener((song, position) -> {
            // Find actual position in full queue
            List<Song> fullQueue = viewModel.getQueue().getValue();
            if (fullQueue != null) {
                Song currentSong = viewModel.getCurrentSong();
                int currentIndex = -1;
                
                if (currentSong != null) {
                    for (int i = 0; i < fullQueue.size(); i++) {
                        if (fullQueue.get(i).getVideoId() != null && 
                            fullQueue.get(i).getVideoId().equals(currentSong.getVideoId())) {
                            currentIndex = i;
                            break;
                        }
                    }
                }
                
                // Adjust position to account for current song
                int actualPosition = currentIndex >= 0 ? currentIndex + 1 + position : position;
                viewModel.removeFromQueue(actualPosition);
            }
        });
        
        // Clear queue button
        queueBinding.clearQueueButton.setOnClickListener(v -> {
            viewModel.clearQueue();
            dialog.dismiss();
        });
        
        dialog.show();
    }
    
    /**
     * Show lyrics bottom sheet
     */
    private void showLyricsBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        BottomSheetLyricsBinding lyricsBinding = BottomSheetLyricsBinding.inflate(getLayoutInflater());
        dialog.setContentView(lyricsBinding.getRoot());
        
        // Close button
        lyricsBinding.closeButton.setOnClickListener(v -> dialog.dismiss());
        
        // Show loading
        lyricsBinding.loadingLayout.setVisibility(View.VISIBLE);
        lyricsBinding.lyricsTextView.setVisibility(View.GONE);
        lyricsBinding.noLyricsLayout.setVisibility(View.GONE);
        
        // Observe lyrics
        viewModel.getLyrics().observe(this, lyrics -> {
            lyricsBinding.loadingLayout.setVisibility(View.GONE);
            
            if (lyrics != null && lyrics.getLyrics() != null && !lyrics.getLyrics().isEmpty()) {
                lyricsBinding.lyricsTextView.setVisibility(View.VISIBLE);
                lyricsBinding.noLyricsLayout.setVisibility(View.GONE);
                lyricsBinding.lyricsTextView.setText(lyrics.getLyrics());
            } else {
                lyricsBinding.lyricsTextView.setVisibility(View.GONE);
                lyricsBinding.noLyricsLayout.setVisibility(View.VISIBLE);
            }
        });
        
        dialog.show();
    }
    
    /**
     * Show speed dialog
     */
    private void showSpeedDialog() {
        String[] speeds = {"0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "2.0x"};
        float[] speedValues = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.playback_speed)
            .setItems(speeds, (dialog, which) -> {
                viewModel.setPlaybackSpeed(speedValues[which]);
            })
            .show();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressHandler != null && progressRunnable != null) {
            progressHandler.removeCallbacks(progressRunnable);
        }
    }
}
