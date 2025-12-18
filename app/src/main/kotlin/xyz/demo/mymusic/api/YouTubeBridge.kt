package xyz.demo.mymusic.api

import android.util.Log
import com.metrolist.innertube.YouTube
import com.metrolist.innertube.NewPipeUtils
import com.metrolist.innertube.models.SongItem
import com.metrolist.innertube.models.AlbumItem
import com.metrolist.innertube.models.PlaylistItem
import com.metrolist.innertube.models.YouTubeClient
import com.metrolist.innertube.models.response.PlayerResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.demo.mymusic.models.Song
import xyz.demo.mymusic.models.Album

/**
 * Kotlin bridge to wrap YouTube InnerTube API for Java consumption
 */
class YouTubeBridge private constructor() {
    
    companion object {
        private const val TAG = "YouTubeBridge"
        
        @Volatile
        private var instance: YouTubeBridge? = null
        
        @JvmStatic
        fun getInstance(): YouTubeBridge {
            return instance ?: synchronized(this) {
                instance ?: YouTubeBridge().also { instance = it }
            }
        }
    }
    
    /**
     * Get home page data
     */
    fun getHomePage(callback: HomePageCallback) {
        Log.d(TAG, "getHomePage() called")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Calling YouTube.home()...")
                val result = YouTube.home()
                result.onSuccess { homePage ->
                    Log.d(TAG, "YouTube.home() success! Sections: ${homePage.sections.size}")
                    val quickPicks = mutableListOf<Song>()
                    val newReleases = mutableListOf<Album>()
                    
                    // Extract songs and albums from all sections
                    homePage.sections.forEachIndexed { index, section ->
                        Log.d(TAG, "Section $index: title='${section.title}', items=${section.items.size}")
                        section.items.forEach { item ->
                            Log.d(TAG, "  Item type: ${item.javaClass.simpleName}, title=${when(item) {
                                is SongItem -> item.title
                                is AlbumItem -> item.title
                                else -> "unknown"
                            }}")
                        }
                        
                        section.items.filterIsInstance<SongItem>().forEach { songItem ->
                            val durationSeconds = songItem.duration ?: 0
                            Log.d(TAG, "Song: ${songItem.title}, duration: $durationSeconds seconds")
                            quickPicks.add(Song(songItem.id).apply {
                                videoId = songItem.id
                                title = songItem.title
                                artistName = songItem.artists.firstOrNull()?.name ?: ""
                                artistId = songItem.artists.firstOrNull()?.id
                                albumName = songItem.album?.name
                                albumId = songItem.album?.id
                                thumbnailUrl = songItem.thumbnail
                                duration = durationSeconds * 1000L
                            })
                        }
                        
                        section.items.filterIsInstance<AlbumItem>().forEach { albumItem ->
                            Log.d(TAG, "Processing AlbumItem: title=${albumItem.title}, id=${albumItem.id}, browseId=${albumItem.browseId}, playlistId=${albumItem.playlistId}")
                            val album = Album(albumItem.id)
                            album.title = albumItem.title
                            album.artistName = albumItem.artists?.firstOrNull()?.name ?: ""
                            album.artistId = albumItem.artists?.firstOrNull()?.id
                            album.thumbnailUrl = albumItem.thumbnail
                            album.year = albumItem.year ?: 0
                            album.setBrowseId(albumItem.browseId) // Use explicit setter
                            Log.d(TAG, "Created Album: id=${album.id}, browseId=${album.browseId}")
                            newReleases.add(album)
                        }
                        
                        // Also process PlaylistItem (playlists can be treated as albums)
                        section.items.filterIsInstance<PlaylistItem>().forEach { playlistItem ->
                            Log.d(TAG, "Processing PlaylistItem: title=${playlistItem.title}, id=${playlistItem.id}")
                            val album = Album(playlistItem.id)
                            album.title = playlistItem.title
                            album.artistName = playlistItem.author?.name ?: "Various Artists"
                            album.artistId = playlistItem.author?.id
                            album.thumbnailUrl = playlistItem.thumbnail
                            album.year = 0 // Playlists don't have year
                            album.setBrowseId(playlistItem.id) // Use playlist ID as browseId
                            Log.d(TAG, "Created Album from Playlist: id=${album.id}, browseId=${album.browseId}")
                            newReleases.add(album)
                        }
                    }
                    
                    Log.d(TAG, "Parsed ${quickPicks.size} songs, ${newReleases.size} albums")
                    withContext(Dispatchers.Main) {
                        callback.onSuccess(quickPicks, newReleases)
                    }
                }.onFailure { error ->
                    Log.e(TAG, "YouTube.home() failed: ${error.message}", error)
                    withContext(Dispatchers.Main) {
                        callback.onError(error.message ?: "Unknown error")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "getHomePage() exception: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    callback.onError(e.message ?: "Unknown error")
                }
            }
        }
    }
    
    /**
     * Search songs
     */
    fun searchSongs(query: String, callback: SearchCallback) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = YouTube.search(query, YouTube.SearchFilter.FILTER_SONG)
                result.onSuccess { searchResult ->
                    val songs = searchResult.items.filterIsInstance<SongItem>().map { songItem ->
                        Song(songItem.id).apply {
                            videoId = songItem.id
                            title = songItem.title
                            artistName = songItem.artists.firstOrNull()?.name ?: ""
                            artistId = songItem.artists.firstOrNull()?.id
                            albumName = songItem.album?.name
                            albumId = songItem.album?.id
                            thumbnailUrl = songItem.thumbnail
                            duration = (songItem.duration ?: 0) * 1000L
                        }
                    }
                    
                    withContext(Dispatchers.Main) {
                        callback.onSuccess(songs)
                    }
                }.onFailure { error ->
                    withContext(Dispatchers.Main) {
                        callback.onError(error.message ?: "Unknown error")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback.onError(e.message ?: "Unknown error")
                }
            }
        }
    }
    
    /**
     * Search albums
     */
    fun searchAlbums(query: String, callback: AlbumSearchCallback) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = YouTube.search(query, YouTube.SearchFilter.FILTER_ALBUM)
                result.onSuccess { searchResult ->
                    val albums = searchResult.items.filterIsInstance<AlbumItem>().map { albumItem ->
                        Album(albumItem.browseId).apply {
                            title = albumItem.title
                            artistName = albumItem.artists?.firstOrNull()?.name ?: ""
                            artistId = albumItem.artists?.firstOrNull()?.id
                            thumbnailUrl = albumItem.thumbnail
                            year = albumItem.year ?: 0
                            setBrowseId(albumItem.browseId)
                        }
                    }
                    
                    withContext(Dispatchers.Main) {
                        callback.onSuccess(albums)
                    }
                }.onFailure { error ->
                    withContext(Dispatchers.Main) {
                        callback.onError(error.message ?: "Unknown error")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback.onError(e.message ?: "Unknown error")
                }
            }
        }
    }
    
    /**
     * Get stream URL for a video
     */
    fun getStreamUrl(videoId: String, callback: StreamUrlCallback) {
        Log.d(TAG, "getStreamUrl() called for videoId: $videoId")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get signature timestamp (required for some clients)
                Log.d(TAG, "Getting signature timestamp...")
                val signatureTimestampResult = NewPipeUtils.getSignatureTimestamp(videoId)
                val signatureTimestamp = signatureTimestampResult.getOrNull()
                Log.d(TAG, "Signature timestamp: $signatureTimestamp")
                
                // Try multiple clients as fallbacks (same as Metrolist)
                val clients = listOf(
                    YouTubeClient.ANDROID_VR_1_43_32,
                    YouTubeClient.ANDROID_VR_1_61_48,
                    YouTubeClient.WEB_REMIX,
                    YouTubeClient.IOS,
                    YouTubeClient.MOBILE
                )
                
                var playerResponse: PlayerResponse? = null
                var workingClient: YouTubeClient? = null
                
                for ((index, client) in clients.withIndex()) {
                    Log.d(TAG, "Trying client ${index + 1}/${clients.size}: ${client.clientName}")
                    val result = YouTube.player(videoId, null, client, signatureTimestamp)
                    result.onSuccess { response ->
                        val streamingData = response.streamingData
                        if (streamingData != null && 
                            !streamingData.adaptiveFormats.isNullOrEmpty()) {
                            Log.d(TAG, "Client ${client.clientName} returned streaming data!")
                            playerResponse = response
                            workingClient = client
                            return@onSuccess
                        } else {
                            Log.d(TAG, "Client ${client.clientName} returned no streaming data, trying next...")
                        }
                    }.onFailure { error ->
                        Log.d(TAG, "Client ${client.clientName} failed: ${error.message}")
                    }
                    
                    if (playerResponse != null) break
                }
                
                if (playerResponse == null) {
                    Log.e(TAG, "All clients failed to return streaming data!")
                    withContext(Dispatchers.Main) {
                        callback.onError("Failed to get streaming data from YouTube")
                    }
                    return@launch
                }
                
                Log.d(TAG, "Using client: ${workingClient?.clientName}")
                val response = playerResponse!!
                Log.d(TAG, "YouTube.player() success!")
                Log.d(TAG, "Streaming data available: ${response.streamingData != null}")
                
                val adaptiveFormats = response.streamingData?.adaptiveFormats
                Log.d(TAG, "Adaptive formats count: ${adaptiveFormats?.size ?: 0}")
                    
                    // Log all formats for debugging
                    adaptiveFormats?.forEachIndexed { index, format ->
                        Log.d(TAG, "Format[$index]: mimeType=${format.mimeType}, " +
                                "bitrate=${format.bitrate}, " +
                                "isAudio=${format.isAudio}, " +
                                "isOriginal=${format.isOriginal}, " +
                                "hasUrl=${format.url != null}, " +
                                "hasCipher=${format.signatureCipher != null}")
                    }
                    
                    // Get the best audio format (filter by isAudio and isOriginal, prefer opus)
                    val format = adaptiveFormats
                        ?.filter { it.isAudio && it.isOriginal }
                        ?.maxByOrNull {
                            it.bitrate + (if (it.mimeType.startsWith("audio/webm")) 10240 else 0)
                        }
                    
                    if (format == null) {
                        Log.e(TAG, "No suitable audio format found!")
                        withContext(Dispatchers.Main) {
                            callback.onError("No audio format found")
                        }
                        return@launch
                    }
                    
                    Log.d(TAG, "Selected format: ${format.mimeType}, bitrate=${format.bitrate}")
                    Log.d(TAG, "Format has direct URL: ${format.url != null}, has cipher: ${format.signatureCipher != null}")
                    
                    // Use NewPipeUtils to extract stream URL (handles both direct URLs and signature cipher)
                    val streamUrlResult = NewPipeUtils.getStreamUrl(format, videoId)
                    streamUrlResult.onSuccess { streamUrl ->
                        Log.d(TAG, "Stream URL extracted successfully: ${streamUrl.take(100)}...")
                        withContext(Dispatchers.Main) {
                            callback.onSuccess(streamUrl)
                        }
                    }.onFailure { error ->
                        Log.e(TAG, "Failed to extract stream URL: ${error.message}", error)
                        withContext(Dispatchers.Main) {
                            callback.onError(error.message ?: "Failed to extract stream URL")
                        }
                    }
            } catch (e: Exception) {
                Log.e(TAG, "getStreamUrl() exception: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    callback.onError(e.message ?: "Unknown error")
                }
            }
        }
    }
    
    /**
     * Get album details with songs
     */
    fun getAlbum(browseId: String, callback: AlbumDetailsCallback) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Determine if this is a playlist or an album based on ID format
                // Playlist IDs typically start with "RDAMPL", "PL", "OL", "VL", "MPRE", etc.
                // Album browseIds typically start with "MPREb_"
                val isPlaylist = browseId.startsWith("RDAMPL") || 
                                browseId.startsWith("PL") || 
                                browseId.startsWith("OL") || 
                                browseId.startsWith("VL") ||
                                browseId.startsWith("MPRE")
                
                Log.d(TAG, "getAlbum: browseId=$browseId, isPlaylist=$isPlaylist")
                
                if (isPlaylist) {
                    // Handle as playlist
                    val result = YouTube.playlist(browseId)
                    result.onSuccess { playlistPage ->
                        val album = Album(browseId).apply {
                            title = playlistPage.playlist.title
                            artistName = playlistPage.playlist.author?.name ?: "Various Artists"
                            artistId = playlistPage.playlist.author?.id
                            thumbnailUrl = playlistPage.playlist.thumbnail
                            year = 0  // Playlists don't have year
                            setBrowseId(browseId)
                        }
                        
                        val songs = playlistPage.songs.map { songItem ->
                            Song(songItem.id).apply {
                                videoId = songItem.id
                                title = songItem.title
                                artistName = songItem.artists?.firstOrNull()?.name ?: ""
                                artistId = songItem.artists?.firstOrNull()?.id
                                albumName = playlistPage.playlist.title
                                albumId = browseId
                                thumbnailUrl = songItem.thumbnail
                                duration = (songItem.duration ?: 0) * 1000L
                            }
                        }
                        
                        withContext(Dispatchers.Main) {
                            callback.onSuccess(album, songs)
                        }
                    }.onFailure { error ->
                        Log.e(TAG, "Failed to load playlist: ${error.message}", error)
                        withContext(Dispatchers.Main) {
                            callback.onError(error.message ?: "Unknown error")
                        }
                    }
                } else {
                    // Handle as album
                    val result = YouTube.album(browseId)
                    result.onSuccess { albumPage ->
                        val album = Album(albumPage.album.browseId).apply {
                            title = albumPage.album.title
                            artistName = albumPage.album.artists?.firstOrNull()?.name ?: ""
                            artistId = albumPage.album.artists?.firstOrNull()?.id
                            thumbnailUrl = albumPage.album.thumbnail
                            year = albumPage.album.year ?: 0
                            setBrowseId(albumPage.album.browseId)
                        }
                        
                        val songs = albumPage.songs.map { songItem ->
                            Song(songItem.id).apply {
                                videoId = songItem.id
                                title = songItem.title
                                artistName = songItem.artists.firstOrNull()?.name ?: ""
                                artistId = songItem.artists.firstOrNull()?.id
                                albumName = albumPage.album.title
                                albumId = albumPage.album.browseId
                                thumbnailUrl = songItem.thumbnail
                                duration = (songItem.duration ?: 0) * 1000L
                            }
                        }
                        
                        withContext(Dispatchers.Main) {
                            callback.onSuccess(album, songs)
                        }
                    }.onFailure { error ->
                        Log.e(TAG, "Failed to load album: ${error.message}", error)
                        withContext(Dispatchers.Main) {
                            callback.onError(error.message ?: "Unknown error")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in getAlbum: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    callback.onError(e.message ?: "Unknown error")
                }
            }
        }
    }
    
    /**
     * Get similar/next songs for auto-queue
     */
    fun getSimilarSongs(videoId: String, callback: SimilarSongsCallback) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val watchEndpoint = com.metrolist.innertube.models.WatchEndpoint(
                    videoId = videoId,
                    playlistId = null,
                    playlistSetVideoId = null,
                    index = null,
                    params = null,
                    watchEndpointMusicSupportedConfigs = null
                )
                
                val result = YouTube.next(watchEndpoint)
                result.onSuccess { nextResult ->
                    val songs = nextResult.items.mapNotNull { songItem ->
                        if (songItem.id.isNullOrEmpty()) return@mapNotNull null
                        
                        Song(songItem.id).apply {
                            this.videoId = songItem.id
                            title = songItem.title ?: "Unknown Title"
                            artistName = songItem.artists?.joinToString(", ") { it.name } ?: "Unknown Artist"
                            artistId = songItem.artists?.firstOrNull()?.id
                            albumName = songItem.album?.name
                            albumId = songItem.album?.id
                            thumbnailUrl = songItem.thumbnail
                            duration = (songItem.duration ?: 0) * 1000L
                        }
                    }
                    
                    withContext(Dispatchers.Main) {
                        callback.onSuccess(songs)
                    }
                }.onFailure { error ->
                    withContext(Dispatchers.Main) {
                        callback.onError(error.message ?: "Unknown error")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback.onError(e.message ?: "Unknown error")
                }
            }
        }
    }
    
    // Callback interfaces
    interface HomePageCallback {
        fun onSuccess(quickPicks: @JvmSuppressWildcards List<Song>, newReleases: @JvmSuppressWildcards List<Album>)
        fun onError(error: String)
    }
    
    interface SearchCallback {
        fun onSuccess(songs: @JvmSuppressWildcards List<Song>)
        fun onError(error: String)
    }
    
    interface AlbumSearchCallback {
        fun onSuccess(albums: @JvmSuppressWildcards List<Album>)
        fun onError(error: String)
    }
    
    interface StreamUrlCallback {
        fun onSuccess(streamUrl: String)
        fun onError(error: String)
    }
    
    interface AlbumDetailsCallback {
        fun onSuccess(album: Album, songs: @JvmSuppressWildcards List<Song>)
        fun onError(error: String)
    }
    
    interface SimilarSongsCallback {
        fun onSuccess(songs: @JvmSuppressWildcards List<Song>)
        fun onError(error: String)
    }
}
