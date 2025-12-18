package xyz.demo.mymusic.models;

/**
 * Represents the current playback state
 */
public class PlaybackState {
    
    private Song currentSong;
    private boolean isPlaying;
    private long currentPosition; // in milliseconds
    private long duration; // in milliseconds
    private RepeatMode repeatMode;
    private boolean shuffleEnabled;
    private float playbackSpeed;
    
    public PlaybackState() {
        this.isPlaying = false;
        this.currentPosition = 0;
        this.duration = 0;
        this.repeatMode = RepeatMode.OFF;
        this.shuffleEnabled = false;
        this.playbackSpeed = 1.0f;
    }
    
    // Getters and Setters
    
    public Song getCurrentSong() {
        return currentSong;
    }
    
    public void setCurrentSong(Song currentSong) {
        this.currentSong = currentSong;
    }
    
    public boolean isPlaying() {
        return isPlaying;
    }
    
    public void setPlaying(boolean playing) {
        isPlaying = playing;
    }
    
    public long getCurrentPosition() {
        return currentPosition;
    }
    
    public void setCurrentPosition(long currentPosition) {
        this.currentPosition = currentPosition;
    }
    
    public long getDuration() {
        return duration;
    }
    
    public void setDuration(long duration) {
        this.duration = duration;
    }
    
    public RepeatMode getRepeatMode() {
        return repeatMode;
    }
    
    public void setRepeatMode(RepeatMode repeatMode) {
        this.repeatMode = repeatMode;
    }
    
    public boolean isShuffleEnabled() {
        return shuffleEnabled;
    }
    
    public void setShuffleEnabled(boolean shuffleEnabled) {
        this.shuffleEnabled = shuffleEnabled;
    }
    
    public float getPlaybackSpeed() {
        return playbackSpeed;
    }
    
    public void setPlaybackSpeed(float playbackSpeed) {
        this.playbackSpeed = playbackSpeed;
    }
    
    /**
     * Repeat mode enum
     */
    public enum RepeatMode {
        OFF,      // No repeat
        ONE,      // Repeat current song
        ALL       // Repeat all songs in queue
    }
    
    /**
     * Get progress percentage
     */
    public int getProgressPercent() {
        if (duration > 0) {
            return (int) ((currentPosition * 100) / duration);
        }
        return 0;
    }
}
