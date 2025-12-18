package xyz.demo.mymusic.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the playback queue
 */
public class MediaQueue {
    
    private List<Song> originalQueue;
    private List<Song> currentQueue;
    private int currentIndex;
    private boolean shuffleEnabled;
    
    public MediaQueue() {
        this.originalQueue = new ArrayList<>();
        this.currentQueue = new ArrayList<>();
        this.currentIndex = -1;
        this.shuffleEnabled = false;
    }
    
    /**
     * Set new queue and start from beginning
     */
    public void setQueue(List<Song> songs) {
        this.originalQueue = new ArrayList<>(songs);
        this.currentQueue = new ArrayList<>(songs);
        this.currentIndex = songs.isEmpty() ? -1 : 0;
        
        if (shuffleEnabled && !songs.isEmpty()) {
            shuffleQueue();
        }
    }
    
    /**
     * Add song to end of queue
     */
    public void addToQueue(Song song) {
        originalQueue.add(song);
        currentQueue.add(song);
    }
    
    /**
     * Add song to play next
     */
    public void addNext(Song song) {
        int insertIndex = currentIndex + 1;
        if (insertIndex <= originalQueue.size()) {
            originalQueue.add(insertIndex, song);
            currentQueue.add(insertIndex, song);
        } else {
            addToQueue(song);
        }
    }
    
    /**
     * Remove song from queue
     */
    public void removeSong(int position) {
        if (position >= 0 && position < currentQueue.size()) {
            Song removedSong = currentQueue.remove(position);
            originalQueue.remove(removedSong);
            
            if (position < currentIndex) {
                currentIndex--;
            } else if (position == currentIndex && currentIndex >= currentQueue.size()) {
                currentIndex = currentQueue.size() - 1;
            }
        }
    }
    
    /**
     * Get current song
     */
    public Song getCurrentSong() {
        if (currentIndex >= 0 && currentIndex < currentQueue.size()) {
            return currentQueue.get(currentIndex);
        }
        return null;
    }
    
    /**
     * Move to next song
     */
    public Song next() {
        if (hasNext()) {
            currentIndex++;
            return getCurrentSong();
        }
        return null;
    }
    
    /**
     * Move to previous song
     */
    public Song previous() {
        if (hasPrevious()) {
            currentIndex--;
            return getCurrentSong();
        }
        return null;
    }
    
    /**
     * Jump to specific position
     */
    public Song skipTo(int position) {
        if (position >= 0 && position < currentQueue.size()) {
            currentIndex = position;
            return getCurrentSong();
        }
        return null;
    }
    
    /**
     * Check if there's a next song
     */
    public boolean hasNext() {
        return currentIndex < currentQueue.size() - 1;
    }
    
    /**
     * Check if there's a previous song
     */
    public boolean hasPrevious() {
        return currentIndex > 0;
    }
    
    /**
     * Enable or disable shuffle
     */
    public void setShuffleEnabled(boolean enabled) {
        this.shuffleEnabled = enabled;
        
        if (enabled) {
            shuffleQueue();
        } else {
            // Restore original order
            Song currentSong = getCurrentSong();
            currentQueue = new ArrayList<>(originalQueue);
            
            // Find current song in restored queue
            if (currentSong != null) {
                currentIndex = currentQueue.indexOf(currentSong);
                if (currentIndex == -1) {
                    currentIndex = 0;
                }
            }
        }
    }
    
    /**
     * Shuffle the queue while keeping current song at current position
     */
    private void shuffleQueue() {
        if (currentQueue.isEmpty()) {
            return;
        }
        
        Song currentSong = getCurrentSong();
        
        // Shuffle the queue
        Collections.shuffle(currentQueue);
        
        // Move current song to current index
        if (currentSong != null) {
            int newIndex = currentQueue.indexOf(currentSong);
            if (newIndex != currentIndex && newIndex != -1) {
                Collections.swap(currentQueue, currentIndex, newIndex);
            }
        }
    }
    
    /**
     * Clear the queue
     */
    public void clear() {
        originalQueue.clear();
        currentQueue.clear();
        currentIndex = -1;
    }
    
    /**
     * Get all songs in current queue
     */
    public List<Song> getQueue() {
        return new ArrayList<>(currentQueue);
    }
    
    /**
     * Get current index
     */
    public int getCurrentIndex() {
        return currentIndex;
    }
    
    /**
     * Get queue size
     */
    public int size() {
        return currentQueue.size();
    }
    
    /**
     * Check if queue is empty
     */
    public boolean isEmpty() {
        return currentQueue.isEmpty();
    }
    
    /**
     * Check if shuffle is enabled
     */
    public boolean isShuffleEnabled() {
        return shuffleEnabled;
    }
}
