package xyz.demo.mymusic.playback

import android.content.Context
import android.util.Log
import com.metrolist.innertube.YouTube
import com.metrolist.innertube.NewPipeUtils
import com.metrolist.innertube.models.YouTubeClient
import com.metrolist.innertube.models.response.PlayerResponse
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap

object StreamUrlResolver {
    private const val TAG = "StreamUrlResolver"
    
    // Cache stream URLs to avoid re-fetching (expires in 1 hour)
    private val urlCache = ConcurrentHashMap<String, Pair<String, Long>>()
    private const val CACHE_DURATION_MS = 3600000L // 1 hour
    
    // HTTP client for URL validation (same as Metrolist)
    private val httpClient = OkHttpClient.Builder()
        .proxy(YouTube.proxy)
        .build()
    
    // Main client - MOBILE works best for non-logged-in users and validates successfully
    private val MAIN_CLIENT = YouTubeClient.MOBILE
    
    // Fallback clients - prioritize clients that work without login
    private val STREAM_FALLBACK_CLIENTS = listOf(
        YouTubeClient.WEB_REMIX,
        YouTubeClient.WEB,
        YouTubeClient.TVHTML5,
        YouTubeClient.TVHTML5_SIMPLY_EMBEDDED_PLAYER,
        // Login-required clients as last resort
        YouTubeClient.IOS,
        YouTubeClient.ANDROID_VR_1_43_32,
        YouTubeClient.ANDROID_VR_1_61_48,
        YouTubeClient.ANDROID_CREATOR,
        YouTubeClient.IPADOS,
        YouTubeClient.ANDROID_VR_NO_AUTH,
        YouTubeClient.WEB_CREATOR
    )
    
    /**
     * Synchronously resolve a videoId to a playable stream URL
     * This is called from ExoPlayer's background thread via ResolvingDataSource
     * Implementation matches Metrolist's YTPlayerUtils.playerResponseForPlayback
     */
    fun resolveStreamUrl(videoId: String): String? {
        // Check cache first
        urlCache[videoId]?.let { (url, expiryTime) ->
            if (System.currentTimeMillis() < expiryTime) {
                Log.d(TAG, "Using cached stream URL for videoId: $videoId")
                return url
            } else {
                urlCache.remove(videoId)
            }
        }
        
        return runBlocking {
            try {
                Log.d(TAG, "Resolving stream URL for videoId: $videoId")
                
                // Get signature timestamp
                val signatureTimestamp = NewPipeUtils.getSignatureTimestamp(videoId).getOrNull()
                Log.d(TAG, "Signature timestamp: $signatureTimestamp")
                
                var format: PlayerResponse.StreamingData.Format? = null
                var streamUrl: String? = null
                
                // Try main client first, then fallback clients
                val allClients = listOf(MAIN_CLIENT) + STREAM_FALLBACK_CLIENTS
                
                for ((index, client) in allClients.withIndex()) {
                    Log.d(TAG, "Trying client ${index + 1}/${allClients.size}: ${client.clientName}")
                    
                    val result = YouTube.player(videoId, null, client, signatureTimestamp)
                    result.onSuccess { response ->
                        if (response.playabilityStatus?.status != "OK") {
                            Log.d(TAG, "Client ${client.clientName} - playability status: ${response.playabilityStatus?.status}")
                            return@onSuccess
                        }
                        
                        val streamingData = response.streamingData
                        if (streamingData == null || streamingData.adaptiveFormats.isNullOrEmpty()) {
                            Log.d(TAG, "Client ${client.clientName} returned no streaming data")
                            return@onSuccess
                        }
                        
                        Log.d(TAG, "Client ${client.clientName} returned streaming data!")
                        
                        // Get the best audio format (filter by isAudio and isOriginal, prefer opus)
                        format = streamingData.adaptiveFormats
                            ?.filter { it.isAudio && it.isOriginal }
                            ?.maxByOrNull {
                                it.bitrate + (if (it.mimeType.startsWith("audio/webm")) 10240 else 0)
                            }
                        
                        if (format == null) {
                            Log.d(TAG, "No suitable audio format found for client ${client.clientName}")
                            return@onSuccess
                        }
                        
                        Log.d(TAG, "Selected format: ${format!!.mimeType}, bitrate=${format!!.bitrate}")
                        
                        // Use NewPipeUtils to extract stream URL
                        val urlResult = NewPipeUtils.getStreamUrl(format!!, videoId)
                        urlResult.onSuccess { url ->
                            streamUrl = url
                            Log.d(TAG, "Stream URL extracted for client ${client.clientName}")
                        }.onFailure { error ->
                            Log.d(TAG, "Failed to extract stream URL for client ${client.clientName}: ${error.message}")
                            return@onSuccess
                        }
                        
                        // Validate the URL with HEAD request (skip validation for last client)
                        if (streamUrl != null) {
                            if (index == allClients.size - 1) {
                                // Last client - use without validation
                                Log.d(TAG, "Using last fallback client without validation")
                            } else {
                                // Validate URL
                                if (validateStreamUrl(streamUrl!!)) {
                                    Log.d(TAG, "Stream URL validated successfully!")
                                } else {
                                    Log.d(TAG, "Stream URL validation failed, trying next client")
                                    streamUrl = null
                                    format = null
                                    return@onSuccess
                                }
                            }
                        }
                    }.onFailure { error ->
                        Log.d(TAG, "Client ${client.clientName} failed: ${error.message}")
                    }
                    
                    // If we found a validated stream URL, stop trying clients
                    if (streamUrl != null) {
                        Log.d(TAG, "Successfully resolved stream URL with client: ${client.clientName}")
                        break
                    }
                }
                
                if (streamUrl == null) {
                    Log.e(TAG, "All clients failed to return a working stream URL!")
                    return@runBlocking null
                }
                
                // Cache the URL
                urlCache[videoId] = Pair(streamUrl!!, System.currentTimeMillis() + CACHE_DURATION_MS)
                return@runBlocking streamUrl
                
            } catch (e: Exception) {
                Log.e(TAG, "Exception in resolveStreamUrl: ${e.message}", e)
                return@runBlocking null
            }
        }
    }
    
    /**
     * Validate stream URL by making a HEAD request
     * Same as Metrolist's validateStatus function
     */
    private fun validateStreamUrl(url: String): Boolean {
        Log.d(TAG, "Validating stream URL...")
        return try {
            val request = Request.Builder()
                .head()
                .url(url)
                .build()
            
            val response = httpClient.newCall(request).execute()
            val isSuccessful = response.isSuccessful
            Log.d(TAG, "Validation result: ${if (isSuccessful) "Success" else "Failed"} (${response.code})")
            response.close()
            isSuccessful
        } catch (e: Exception) {
            Log.e(TAG, "Validation failed with exception: ${e.message}", e)
            false
        }
    }
}
