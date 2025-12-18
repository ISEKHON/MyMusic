package xyz.demo.mymusic.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import xyz.demo.mymusic.R;
import xyz.demo.mymusic.activities.AlbumDetailActivity;
import xyz.demo.mymusic.adapters.AlbumAdapter;
import xyz.demo.mymusic.adapters.SongAdapter;
import xyz.demo.mymusic.base.BaseFragment;
import xyz.demo.mymusic.databinding.FragmentHomeBinding;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.playback.PlaybackManager;
import xyz.demo.mymusic.viewmodels.HomeViewModel;
import java.util.List;

/**
 * Home Fragment - Displays quick picks, new releases, and recently played
 */
public class HomeFragment extends BaseFragment<FragmentHomeBinding> {
    
    private xyz.demo.mymusic.viewmodels.HomeViewModelKt viewModel;
    private PlaybackManager playbackManager;
    
    private SongAdapter quickPicksAdapter;
    private AlbumAdapter newReleasesAdapter;
    private SongAdapter recentlyPlayedAdapter;
    
    @Override
    protected FragmentHomeBinding getViewBinding(LayoutInflater inflater, ViewGroup container) {
        return FragmentHomeBinding.inflate(inflater, container, false);
    }
    
    @Override
    protected void setupUI() {
        // Use Kotlin ViewModel that calls YouTube.home() directly like Metrolist
        viewModel = new ViewModelProvider(this).get(xyz.demo.mymusic.viewmodels.HomeViewModelKt.class);
        playbackManager = PlaybackManager.getInstance(requireContext());
        
        setupRecyclerViews();
        setupSwipeRefresh();
        setupClickListeners();
    }
    
    @Override
    protected void observeData() {
        observeViewModel();
    }
    
    /**
     * Setup all RecyclerViews
     */
    private void setupRecyclerViews() {
        // Quick Picks (Horizontal grid showing 5 songs at once)
        quickPicksAdapter = new SongAdapter();
        androidx.recyclerview.widget.GridLayoutManager quickPicksGridLayout = 
            new androidx.recyclerview.widget.GridLayoutManager(requireContext(), 5, 
                androidx.recyclerview.widget.GridLayoutManager.HORIZONTAL, false);
        binding.quickPicksRecyclerView.setLayoutManager(quickPicksGridLayout);
        binding.quickPicksRecyclerView.setAdapter(quickPicksAdapter);
        quickPicksAdapter.setOnSongClickListener((song, position) -> playSong(song, position));
        
        // New Releases (Horizontal)
        newReleasesAdapter = new AlbumAdapter();
        binding.newReleasesRecyclerView.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.newReleasesRecyclerView.setAdapter(newReleasesAdapter);
        newReleasesAdapter.setOnAlbumClickListener((album, position) -> openAlbum(album));
        
        // Recently Played (Vertical)
        recentlyPlayedAdapter = new SongAdapter();
        binding.recentlyPlayedRecyclerView.setLayoutManager(
            new LinearLayoutManager(requireContext())
        );
        binding.recentlyPlayedRecyclerView.setAdapter(recentlyPlayedAdapter);
        recentlyPlayedAdapter.setOnSongClickListener((song, position) -> playSong(song, position));
        recentlyPlayedAdapter.setOnSongLongClickListener((song, position) -> showSongMenu(song));
    }
    
    /**
     * Setup swipe to refresh
     */
    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.refresh();
            // Hide refresh indicator after a short delay since our ViewModel doesn't track refreshing state
            binding.swipeRefreshLayout.postDelayed(() -> {
                binding.swipeRefreshLayout.setRefreshing(false);
            }, 1000);
        });
        
        binding.swipeRefreshLayout.setColorSchemeResources(
            R.color.colorPrimary,
            R.color.colorAccent
        );
    }
    
    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        binding.quickPicksSeeAll.setOnClickListener(v -> {
            // TODO: Navigate to see all quick picks
        });
        
        binding.newReleasesSeeAll.setOnClickListener(v -> {
            // TODO: Navigate to see all new releases
        });
        
        binding.retryButton.setOnClickListener(v -> {
            viewModel.loadHomeData();
        });
    }
    
    /**
     * Observe ViewModel data
     */
    private void observeViewModel() {
        // Quick Picks
        viewModel.getQuickPicks().observe(getViewLifecycleOwner(), songs -> {
            if (songs != null && !songs.isEmpty()) {
                quickPicksAdapter.setSongs(songs);
                binding.quickPicksSection.setVisibility(View.VISIBLE);
            } else {
                binding.quickPicksSection.setVisibility(View.GONE);
            }
            updateEmptyState();
        });
        
        // New Releases
        viewModel.getNewReleases().observe(getViewLifecycleOwner(), albums -> {
            if (albums != null && !albums.isEmpty()) {
                newReleasesAdapter.setAlbums(albums);
                binding.newReleasesSection.setVisibility(View.VISIBLE);
            } else {
                binding.newReleasesSection.setVisibility(View.GONE);
            }
            updateEmptyState();
        });
        
        // Recently Played
        viewModel.recentlyPlayed.observe(getViewLifecycleOwner(), songs -> {
            if (songs != null && !songs.isEmpty()) {
                recentlyPlayedAdapter.setSongs(songs);
                binding.recentlyPlayedSection.setVisibility(View.VISIBLE);
            } else {
                binding.recentlyPlayedSection.setVisibility(View.GONE);
            }
            updateEmptyState();
        });
        
        // Loading state
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.loadingIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
        
        // Error message
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                binding.errorMessage.setText(error);
                binding.errorView.setVisibility(View.VISIBLE);
            } else {
                binding.errorView.setVisibility(View.GONE);
            }
        });
    }
    
    /**
     * Update empty state visibility
     */
    private void updateEmptyState() {
        boolean hasContent = 
            binding.quickPicksSection.getVisibility() == View.VISIBLE ||
            binding.newReleasesSection.getVisibility() == View.VISIBLE ||
            binding.recentlyPlayedSection.getVisibility() == View.VISIBLE;
        
        boolean isLoading = binding.loadingIndicator.getVisibility() == View.VISIBLE;
        boolean hasError = binding.errorView.getVisibility() == View.VISIBLE;
        
        if (!hasContent && !isLoading && !hasError) {
            binding.emptyView.setVisibility(View.VISIBLE);
        } else {
            binding.emptyView.setVisibility(View.GONE);
        }
    }
    
    /**
     * Play a song
     */
    private void playSong(Song song, int position) {
        playbackManager.playSong(song);
    }
    
    /**
     * Open album details
     */
    private void openAlbum(Album album) {
        if (album == null) {
            Toast.makeText(requireContext(), "Invalid album - album is null", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Log.d("HomeFragment", "Album clicked: title=" + album.getTitle() + 
            ", id=" + album.getId() + ", browseId=" + album.getBrowseId());
        
        if (album.getBrowseId() == null || album.getBrowseId().isEmpty()) {
            Toast.makeText(requireContext(), "Invalid album - browseId is missing", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent intent = new Intent(requireContext(), AlbumDetailActivity.class);
        intent.putExtra(AlbumDetailActivity.EXTRA_BROWSE_ID, album.getBrowseId());
        intent.putExtra(AlbumDetailActivity.EXTRA_ALBUM_TITLE, album.getTitle());
        startActivity(intent);
    }
    
    /**
     * Show song options menu
     */
    private void showSongMenu(Song song) {
        // TODO: Show bottom sheet with song options
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Bind playback service
        // PlaybackManager is already initialized
    }
}
