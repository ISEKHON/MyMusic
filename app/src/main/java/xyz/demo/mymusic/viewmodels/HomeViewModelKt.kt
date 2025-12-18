package xyz.demo.mymusic.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.metrolist.innertube.YouTube
import com.metrolist.innertube.models.AlbumItem
import com.metrolist.innertube.models.SongItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.demo.mymusic.models.Album
import xyz.demo.mymusic.models.Song
import xyz.demo.mymusic.repository.MusicRepository

/**
 * Kotlin-based HomeViewModel that directly calls YouTube.home() like Metrolist
 */
class HomeViewModelKt(application: Application) : AndroidViewModel(application) {
    
    companion object {
        private const val TAG = "HomeViewModelKt"
    }
    
    private val musicRepository = MusicRepository(application)
    
    // LiveData - using MutableLiveData directly and exposing as LiveData via methods
    private val _quickPicks = MutableLiveData<List<Song>>()
    private val _newReleases = MutableLiveData<List<Album>>()
    private val _isLoading = MutableLiveData<Boolean>()
    private val _errorMessage = MutableLiveData<String>()
    
    // Recently played from database (Kotlin will auto-generate getter)
    @JvmField
    val recentlyPlayed: LiveData<List<Song>> = musicRepository.getRecentlyPlayed(20)
    
    // Getters for Java interop
    fun getQuickPicks(): LiveData<List<Song>> = _quickPicks
    fun getNewReleases(): LiveData<List<Album>> = _newReleases
    fun getIsLoading(): LiveData<Boolean> = _isLoading
    fun getErrorMessage(): LiveData<String> = _errorMessage
    
    init {
        loadHomeData()
    }
    
    /**
     * Load home data - calls YouTube.home() and YouTube.explore() like Metrolist
     */
    fun loadHomeData() {
        Log.d(TAG, "Loading home data...")
        _isLoading.value = true
        _errorMessage.value = null
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Load YouTube.home() for quick picks (songs/playlists)
                Log.d(TAG, "Calling YouTube.home()...")
                val homeResult = YouTube.home()
                
                homeResult.onSuccess { homePage ->
                    Log.d(TAG, "YouTube.home() success! Sections: ${homePage.sections.size}")
                    
                    val quickPicksList = mutableListOf<Song>()
                    
                    // Parse sections for songs
                    homePage.sections.forEachIndexed { index, section ->
                        Log.d(TAG, "Section $index: ${section.title}, items: ${section.items.size}")
                        
                        // Log first few items to see what types we have
                        section.items.take(3).forEach { item ->
                            Log.d(TAG, "  Item type: ${item::class.simpleName}, title: ${item.title}")
                        }
                        
                        // Extract songs directly if available
                        section.items.filterIsInstance<SongItem>().forEach { songItem ->
                            try {
                                // Skip songs with null/empty ID
                                if (songItem.id.isNullOrEmpty()) {
                                    Log.w(TAG, "  Skipping song with null/empty ID: ${songItem.title}")
                                    return@forEach
                                }
                                
                                val song = Song(songItem.id)
                                song.videoId = songItem.id  // Set videoId same as id
                                song.title = songItem.title ?: "Unknown Title"
                                song.artistName = songItem.artists?.firstOrNull()?.name ?: "Unknown Artist"
                                song.artistId = songItem.artists?.firstOrNull()?.id
                                song.albumName = songItem.album?.name
                                song.albumId = songItem.album?.id
                                song.duration = songItem.duration?.toLong() ?: 0L
                                song.thumbnailUrl = songItem.thumbnail?.toString()
                                quickPicksList.add(song)
                            } catch (e: Exception) {
                                Log.e(TAG, "Error converting SongItem: ${e.message}")
                            }
                        }
                        
                        // If no direct songs, fetch from playlists (take first 2 playlists)
                        if (quickPicksList.isEmpty()) {
                            val playlists = section.items.filterIsInstance<com.metrolist.innertube.models.PlaylistItem>().take(2)
                            playlists.forEach { playlistItem ->
                                try {
                                    Log.d(TAG, "Fetching songs from playlist: ${playlistItem.title}")
                                    val playlistResult = YouTube.playlist(playlistItem.id)
                                    playlistResult.onSuccess { playlist ->
                                        Log.d(TAG, "  Got ${playlist.songs.size} songs from playlist")
                                        playlist.songs.take(10).forEach { songItem ->
                                            try {
                                                // Skip songs with null/empty ID
                                                if (songItem.id.isNullOrEmpty()) {
                                                    Log.w(TAG, "  Skipping song with null/empty ID: ${songItem.title}")
                                                    return@forEach
                                                }
                                                
                                                val song = Song(songItem.id)
                                                song.videoId = songItem.id  // Set videoId same as id
                                                song.title = songItem.title ?: "Unknown Title"
                                                song.artistName = songItem.artists?.firstOrNull()?.name ?: "Unknown Artist"
                                                song.artistId = songItem.artists?.firstOrNull()?.id
                                                song.albumName = songItem.album?.name
                                                song.albumId = songItem.album?.id
                                                song.duration = songItem.duration?.toLong() ?: 0L
                                                song.thumbnailUrl = songItem.thumbnail
                                                quickPicksList.add(song)
                                            } catch (e: Exception) {
                                                Log.e(TAG, "  Error converting playlist song: ${e.message}")
                                            }
                                        }
                                    }.onFailure {
                                        Log.e(TAG, "  Failed to fetch playlist: ${it.message}")
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error fetching playlist: ${e.message}")
                                }
                            }
                        }
                    }
                    
                    Log.d(TAG, "Parsed ${quickPicksList.size} songs from home")
                    
                    // Shuffle and limit like Metrolist
                    val finalQuickPicks = if (quickPicksList.isNotEmpty()) {
                        quickPicksList.shuffled().take(20)
                    } else {
                        emptyList()
                    }
                    
                    withContext(Dispatchers.Main) {
                        _quickPicks.value = finalQuickPicks
                    }
                }.onFailure { exception ->
                    Log.e(TAG, "YouTube.home() failed: ${exception.message}", exception)
                }
                
                // Load YouTube.explore() for new releases (albums) like Metrolist
                Log.d(TAG, "Calling YouTube.explore()...")
                val exploreResult = YouTube.explore()
                
                exploreResult.onSuccess { explorePage ->
                    Log.d(TAG, "YouTube.explore() success! New release albums: ${explorePage.newReleaseAlbums.size}")
                    
                    val newReleasesList = mutableListOf<Album>()
                    
                    // Extract albums from newReleaseAlbums
                    explorePage.newReleaseAlbums.forEach { albumItem ->
                        try {
                            val album = Album(albumItem.id)
                            album.title = albumItem.title
                            album.artistName = albumItem.artists?.firstOrNull()?.name ?: "Unknown Artist"
                            album.artistId = albumItem.artists?.firstOrNull()?.id
                            album.year = albumItem.year ?: 0
                            album.thumbnailUrl = albumItem.thumbnail?.toString()
                            newReleasesList.add(album)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error converting AlbumItem: ${e.message}")
                        }
                    }
                    
                    Log.d(TAG, "Parsed ${newReleasesList.size} albums from explore")
                    
                    // Shuffle and limit
                    val finalNewReleases = if (newReleasesList.isNotEmpty()) {
                        newReleasesList.shuffled().take(20)
                    } else {
                        emptyList()
                    }
                    
                    withContext(Dispatchers.Main) {
                        _newReleases.value = finalNewReleases
                    }
                }.onFailure { exception ->
                    Log.e(TAG, "YouTube.explore() failed: ${exception.message}", exception)
                }
                
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                    Log.d(TAG, "Home data loaded - Quick Picks: ${_quickPicks.value?.size ?: 0}, New Releases: ${_newReleases.value?.size ?: 0}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in loadHomeData: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Error: ${e.message}"
                    _isLoading.value = false
                }
            }
        }
    }
    
    /**
     * Refresh home data
     */
    fun refresh() {
        Log.d(TAG, "Refreshing home data...")
        loadHomeData()
    }
}
