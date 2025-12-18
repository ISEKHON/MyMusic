package xyz.demo.mymusic.managers

import android.util.Log
import com.metrolist.innertube.YouTube
import com.metrolist.innertube.models.WatchEndpoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import xyz.demo.mymusic.models.Song
import xyz.demo.mymusic.playback.PlaybackManager

/**
 * Manages queue and automatically loads similar/related songs from YouTube
 */
class QueueManager(private val playbackManager: PlaybackManager) {
    
    companion object {
        private const val TAG = "QueueManager"
        private const val MIN_QUEUE_SIZE = 3 // Load more songs when queue drops below this
        private const val SONGS_TO_LOAD = 10 // Number of songs to load each time
    }
    
    private var isLoadingSongs = false
    private var lastLoadedVideoId: String? = null
    
    /**
     * Check queue size and load similar songs if needed
     */
    fun checkAndLoadMore(currentSong: Song?) {
        if (currentSong == null || isLoadingSongs) return
        
        val queue = playbackManager.queue
        val queueSize = queue.size
        
        // Count how many songs are ahead of current
        val currentIndex = queue.indexOfFirst { it.videoId == currentSong.videoId }
        val songsAhead = if (currentIndex >= 0) {
            queueSize - currentIndex - 1
        } else {
            queueSize
        }
        
        Log.d(TAG, "Queue check - Total: $queueSize, Songs ahead: $songsAhead")
        
        // If queue is low and we haven't loaded for this song yet
        if (songsAhead < MIN_QUEUE_SIZE && currentSong.videoId != lastLoadedVideoId) {
            loadSimilarSongs(currentSong)
        }
    }
    
    /**
     * Load similar songs based on current playing song
     */
    private fun loadSimilarSongs(currentSong: Song) {
        if (isLoadingSongs) return
        
        isLoadingSongs = true
        lastLoadedVideoId = currentSong.videoId
        
        Log.d(TAG, "Loading similar songs for: ${currentSong.title}")
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Create WatchEndpoint for the current song
                val watchEndpoint = WatchEndpoint(
                    videoId = currentSong.videoId,
                    playlistId = null,
                    playlistSetVideoId = null,
                    index = null,
                    params = null
                )
                
                // Fetch next/similar songs from YouTube
                val result = YouTube.next(watchEndpoint).getOrNull()
                
                if (result != null && result.items.isNotEmpty()) {
                    // Take up to SONGS_TO_LOAD songs
                    val songsToAdd = result.items.take(SONGS_TO_LOAD)
                    
                    Log.d(TAG, "Found ${songsToAdd.size} similar songs")
                    
                    // Get existing queue to check for duplicates
                    val existingQueue = playbackManager.queue
                    val existingVideoIds = existingQueue.mapNotNull { it.videoId }.toSet()
                    
                    var addedCount = 0
                    
                    // Convert SongItem to Song and add to queue (skip duplicates)
                    songsToAdd.forEach { songItem ->
                        if (!songItem.id.isNullOrEmpty()) {
                            // Skip if already in queue (including current song)
                            if (songItem.id in existingVideoIds) {
                                Log.d(TAG, "Skipping duplicate: ${songItem.title}")
                                return@forEach
                            }
                            
                            val song = Song(songItem.id)
                            song.videoId = songItem.id
                            song.title = songItem.title ?: "Unknown Title"
                            
                            val artistNames = songItem.artists?.joinToString(", ") { it.name } ?: "Unknown Artist"
                            song.artistName = artistNames
                            
                            song.thumbnailUrl = songItem.thumbnail
                            song.duration = (songItem.duration ?: 0).toLong()
                            
                            // Add to end of queue
                            playbackManager.addToQueue(song)
                            addedCount++
                            
                            Log.d(TAG, "Added to queue: ${song.title} by ${song.artistName}")
                        }
                    }
                    
                    Log.d(TAG, "Added $addedCount new songs to queue (skipped duplicates)")
                } else {
                    Log.w(TAG, "No similar songs found")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading similar songs: ${e.message}", e)
            } finally {
                isLoadingSongs = false
            }
        }
    }
    
    /**
     * Reset the manager when user manually changes song or playlist
     */
    fun reset() {
        lastLoadedVideoId = null
        isLoadingSongs = false
        Log.d(TAG, "QueueManager reset")
    }
}
