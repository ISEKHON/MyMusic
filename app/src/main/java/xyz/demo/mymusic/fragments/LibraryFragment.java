package xyz.demo.mymusic.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import xyz.demo.mymusic.R;
import xyz.demo.mymusic.adapters.PlaylistAdapter;
import xyz.demo.mymusic.base.BaseFragment;
import xyz.demo.mymusic.databinding.FragmentLibraryBinding;
import xyz.demo.mymusic.models.Playlist;
import xyz.demo.mymusic.playback.PlaybackManager;
import xyz.demo.mymusic.viewmodels.LibraryViewModel;

/**
 * Library Fragment - Shows liked songs, downloads, and playlists
 */
public class LibraryFragment extends BaseFragment<FragmentLibraryBinding> {
    
    private LibraryViewModel viewModel;
    private PlaybackManager playbackManager;
    private PlaylistAdapter playlistAdapter;
    
    @Override
    protected FragmentLibraryBinding getViewBinding(LayoutInflater inflater, ViewGroup container) {
        return FragmentLibraryBinding.inflate(inflater, container, false);
    }
    
    @Override
    protected void setupUI() {
        viewModel = new ViewModelProvider(this).get(LibraryViewModel.class);
        playbackManager = PlaybackManager.getInstance(requireContext());
        
        setupRecyclerView();
        setupClickListeners();
    }
    
    @Override
    protected void observeData() {
        observeViewModel();
    }
    
    /**
     * Setup playlists RecyclerView
     */
    private void setupRecyclerView() {
        playlistAdapter = new PlaylistAdapter();
        binding.playlistsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.playlistsRecyclerView.setAdapter(playlistAdapter);
        playlistAdapter.setOnPlaylistClickListener((playlist, position) -> openPlaylist(playlist));
    }
    
    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        binding.likedSongsCard.setOnClickListener(v -> {
            // TODO: Navigate to liked songs
        });
        
        binding.downloadedSongsCard.setOnClickListener(v -> {
            // TODO: Navigate to downloaded songs
        });
        
        binding.createPlaylistButton.setOnClickListener(v -> {
            // TODO: Show create playlist dialog
        });
    }
    
    /**
     * Observe ViewModel
     */
    private void observeViewModel() {
        viewModel.getPlaylists().observe(getViewLifecycleOwner(), playlists -> {
            if (playlists != null && !playlists.isEmpty()) {
                playlistAdapter.setPlaylists(playlists);
                binding.playlistsRecyclerView.setVisibility(View.VISIBLE);
                binding.emptyPlaylistsView.setVisibility(View.GONE);
            } else {
                binding.playlistsRecyclerView.setVisibility(View.GONE);
                binding.emptyPlaylistsView.setVisibility(View.VISIBLE);
            }
        });
    }
    
    /**
     * Open playlist details
     */
    private void openPlaylist(Playlist playlist) {
        // TODO: Navigate to playlist details
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // PlaybackManager is already initialized
    }
}
