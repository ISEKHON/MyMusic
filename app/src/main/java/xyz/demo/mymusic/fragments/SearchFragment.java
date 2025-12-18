package xyz.demo.mymusic.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import xyz.demo.mymusic.R;
import xyz.demo.mymusic.activities.AlbumDetailActivity;
import xyz.demo.mymusic.adapters.AlbumAdapter;
import xyz.demo.mymusic.adapters.ArtistAdapter;
import xyz.demo.mymusic.adapters.SongAdapter;
import xyz.demo.mymusic.base.BaseFragment;
import xyz.demo.mymusic.databinding.FragmentSearchBinding;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Artist;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.playback.PlaybackManager;
import xyz.demo.mymusic.viewmodels.HomeViewModel;

/**
 * Search Fragment - Search for songs, albums, artists
 */
public class SearchFragment extends BaseFragment<FragmentSearchBinding> {
    
    private HomeViewModel viewModel;
    private PlaybackManager playbackManager;
    
    private SongAdapter songsAdapter;
    private AlbumAdapter albumsAdapter;
    private ArtistAdapter artistsAdapter;
    
    private SearchFilter currentFilter = SearchFilter.ALL;
    
    @Override
    protected FragmentSearchBinding getViewBinding(LayoutInflater inflater, ViewGroup container) {
        return FragmentSearchBinding.inflate(inflater, container, false);
    }
    
    @Override
    protected void setupUI() {
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        playbackManager = PlaybackManager.getInstance(requireContext());
        
        setupRecyclerViews();
        setupSearchBar();
        setupFilterChips();
    }
    
    /**
     * Setup RecyclerViews for results
     */
    private void setupRecyclerViews() {
        // Songs
        songsAdapter = new SongAdapter();
        binding.songsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.songsRecyclerView.setAdapter(songsAdapter);
        songsAdapter.setOnSongClickListener((song, position) -> playSong(song));
        
        // Albums
        albumsAdapter = new AlbumAdapter();
        binding.albumsRecyclerView.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.albumsRecyclerView.setAdapter(albumsAdapter);
        albumsAdapter.setOnAlbumClickListener((album, position) -> openAlbum(album));
        
        // Artists
        artistsAdapter = new ArtistAdapter();
        binding.artistsRecyclerView.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.artistsRecyclerView.setAdapter(artistsAdapter);
        artistsAdapter.setOnArtistClickListener((artist, position) -> openArtist(artist));
    }
    
    /**
     * Setup search bar
     */
    private void setupSearchBar() {
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                
                if (query.isEmpty()) {
                    binding.clearSearchButton.setVisibility(View.GONE);
                    clearResults();
                } else {
                    binding.clearSearchButton.setVisibility(View.VISIBLE);
                    performSearch(query);
                }
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        binding.clearSearchButton.setOnClickListener(v -> {
            binding.searchEditText.setText("");
            clearResults();
        });
    }
    
    /**
     * Setup filter chips
     */
    private void setupFilterChips() {
        binding.chipAll.setOnClickListener(v -> {
            currentFilter = SearchFilter.ALL;
            updateResultsVisibility();
        });
        
        binding.chipSongs.setOnClickListener(v -> {
            currentFilter = SearchFilter.SONGS;
            updateResultsVisibility();
        });
        
        binding.chipAlbums.setOnClickListener(v -> {
            currentFilter = SearchFilter.ALBUMS;
            updateResultsVisibility();
        });
        
        binding.chipArtists.setOnClickListener(v -> {
            currentFilter = SearchFilter.ARTISTS;
            updateResultsVisibility();
        });
    }
    
    /**
     * Perform search
     */
    private void performSearch(String query) {
        binding.loadingIndicator.setVisibility(View.VISIBLE);
        binding.emptyView.setVisibility(View.GONE);
        
        // Search songs
        viewModel.searchSongs(query).observe(getViewLifecycleOwner(), songs -> {
            binding.loadingIndicator.setVisibility(View.GONE);
            if (songs != null && !songs.isEmpty()) {
                songsAdapter.setSongs(songs);
                binding.songsResultsSection.setVisibility(View.VISIBLE);
            } else {
                binding.songsResultsSection.setVisibility(View.GONE);
            }
            updateResultsVisibility();
        });
        
        // Search albums
        viewModel.searchAlbums(query).observe(getViewLifecycleOwner(), albums -> {
            if (albums != null && !albums.isEmpty()) {
                albumsAdapter.setAlbums(albums);
                binding.albumsResultsSection.setVisibility(View.VISIBLE);
            } else {
                binding.albumsResultsSection.setVisibility(View.GONE);
            }
            updateResultsVisibility();
        });
    }
    
    /**
     * Clear search results
     */
    private void clearResults() {
        songsAdapter.setSongs(null);
        albumsAdapter.setAlbums(null);
        artistsAdapter.setArtists(null);
        
        binding.songsResultsSection.setVisibility(View.GONE);
        binding.albumsResultsSection.setVisibility(View.GONE);
        binding.artistsResultsSection.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.VISIBLE);
    }
    
    /**
     * Update results visibility based on filter
     */
    private void updateResultsVisibility() {
        boolean hasResults = false;
        
        switch (currentFilter) {
            case ALL:
                // Show all sections that have results
                hasResults = binding.songsResultsSection.getVisibility() == View.VISIBLE ||
                           binding.albumsResultsSection.getVisibility() == View.VISIBLE ||
                           binding.artistsResultsSection.getVisibility() == View.VISIBLE;
                break;
                
            case SONGS:
                binding.albumsResultsSection.setVisibility(View.GONE);
                binding.artistsResultsSection.setVisibility(View.GONE);
                hasResults = binding.songsResultsSection.getVisibility() == View.VISIBLE;
                break;
                
            case ALBUMS:
                binding.songsResultsSection.setVisibility(View.GONE);
                binding.artistsResultsSection.setVisibility(View.GONE);
                hasResults = binding.albumsResultsSection.getVisibility() == View.VISIBLE;
                break;
                
            case ARTISTS:
                binding.songsResultsSection.setVisibility(View.GONE);
                binding.albumsResultsSection.setVisibility(View.GONE);
                hasResults = binding.artistsResultsSection.getVisibility() == View.VISIBLE;
                break;
        }
        
        if (!hasResults && binding.searchEditText.getText().length() > 0) {
            binding.emptyView.setVisibility(View.VISIBLE);
        } else {
            binding.emptyView.setVisibility(View.GONE);
        }
    }
    
    /**
     * Play a song
     */
    private void playSong(Song song) {
        playbackManager.playSong(song);
    }
    
    /**
     * Open album details
     */
    private void openAlbum(Album album) {
        if (album == null || album.getBrowseId() == null) {
            Toast.makeText(requireContext(), "Invalid album", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent intent = new Intent(requireContext(), AlbumDetailActivity.class);
        intent.putExtra(AlbumDetailActivity.EXTRA_BROWSE_ID, album.getBrowseId());
        intent.putExtra(AlbumDetailActivity.EXTRA_ALBUM_TITLE, album.getTitle());
        startActivity(intent);
    }
    
    /**
     * Open artist details
     */
    private void openArtist(Artist artist) {
        // TODO: Navigate to artist details
    }
    
    /**
     * Search filter enum
     */
    private enum SearchFilter {
        ALL, SONGS, ALBUMS, ARTISTS
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // PlaybackManager is already initialized
    }
}
