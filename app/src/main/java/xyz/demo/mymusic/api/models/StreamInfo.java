package xyz.demo.mymusic.api.models;

import com.google.gson.annotations.SerializedName;

/**
 * Stream Info for a song
 */
public class StreamInfo {
    
    @SerializedName("url")
    private String url;
    
    @SerializedName("itag")
    private int itag;
    
    @SerializedName("mimeType")
    private String mimeType;
    
    @SerializedName("bitrate")
    private int bitrate;
    
    @SerializedName("contentLength")
    private long contentLength;
    
    @SerializedName("quality")
    private String quality;
    
    @SerializedName("audioQuality")
    private String audioQuality;
    
    public StreamInfo() {
    }
    
    // Getters and Setters
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public int getItag() {
        return itag;
    }
    
    public void setItag(int itag) {
        this.itag = itag;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public int getBitrate() {
        return bitrate;
    }
    
    public void setBitrate(int bitrate) {
        this.bitrate = bitrate;
    }
    
    public long getContentLength() {
        return contentLength;
    }
    
    public void setContentLength(long contentLength) {
        this.contentLength = contentLength;
    }
    
    public String getQuality() {
        return quality;
    }
    
    public void setQuality(String quality) {
        this.quality = quality;
    }
    
    public String getAudioQuality() {
        return audioQuality;
    }
    
    public void setAudioQuality(String audioQuality) {
        this.audioQuality = audioQuality;
    }
}
