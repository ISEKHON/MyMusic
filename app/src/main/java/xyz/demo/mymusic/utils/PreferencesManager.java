package xyz.demo.mymusic.utils;

import android.content.Context;
import android.content.SharedPreferences;
import xyz.demo.mymusic.constants.AppConstants;

/**
 * Utility class for SharedPreferences operations
 */
public class PreferencesManager {
    
    private final SharedPreferences preferences;
    
    public PreferencesManager(Context context) {
        this.preferences = context.getSharedPreferences(
            AppConstants.PREF_NAME, Context.MODE_PRIVATE);
    }
    
    // Theme
    public int getThemeMode() {
        return preferences.getInt(AppConstants.PREF_THEME_MODE, AppConstants.THEME_SYSTEM);
    }
    
    public void setThemeMode(int mode) {
        preferences.edit().putInt(AppConstants.PREF_THEME_MODE, mode).apply();
    }
    
    // Audio Quality
    public String getAudioQuality() {
        return preferences.getString(AppConstants.PREF_AUDIO_QUALITY, AppConstants.QUALITY_MEDIUM);
    }
    
    public void setAudioQuality(String quality) {
        preferences.edit().putString(AppConstants.PREF_AUDIO_QUALITY, quality).apply();
    }
    
    // Download WiFi Only
    public boolean isDownloadWifiOnly() {
        return preferences.getBoolean(AppConstants.PREF_DOWNLOAD_WIFI_ONLY, true);
    }
    
    public void setDownloadWifiOnly(boolean wifiOnly) {
        preferences.edit().putBoolean(AppConstants.PREF_DOWNLOAD_WIFI_ONLY, wifiOnly).apply();
    }
    
    // Repeat Mode
    public int getRepeatMode() {
        return preferences.getInt(AppConstants.PREF_REPEAT_MODE, 0);
    }
    
    public void setRepeatMode(int mode) {
        preferences.edit().putInt(AppConstants.PREF_REPEAT_MODE, mode).apply();
    }
    
    // Shuffle Mode
    public boolean getShuffleMode() {
        return preferences.getBoolean(AppConstants.PREF_SHUFFLE_MODE, false);
    }
    
    public void setShuffleMode(boolean shuffle) {
        preferences.edit().putBoolean(AppConstants.PREF_SHUFFLE_MODE, shuffle).apply();
    }
    
    // Account Cookie
    public String getAccountCookie() {
        return preferences.getString(AppConstants.PREF_ACCOUNT_COOKIE, "");
    }
    
    public void setAccountCookie(String cookie) {
        preferences.edit().putString(AppConstants.PREF_ACCOUNT_COOKIE, cookie).apply();
    }
    
    public boolean isLoggedIn() {
        String cookie = getAccountCookie();
        return cookie != null && !cookie.isEmpty() && cookie.contains("SAPISID");
    }
    
    // Generic methods
    public void putString(String key, String value) {
        preferences.edit().putString(key, value).apply();
    }
    
    public String getString(String key, String defaultValue) {
        return preferences.getString(key, defaultValue);
    }
    
    public void putInt(String key, int value) {
        preferences.edit().putInt(key, value).apply();
    }
    
    public int getInt(String key, int defaultValue) {
        return preferences.getInt(key, defaultValue);
    }
    
    public void putBoolean(String key, boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }
    
    public boolean getBoolean(String key, boolean defaultValue) {
        return preferences.getBoolean(key, defaultValue);
    }
    
    public void putLong(String key, long value) {
        preferences.edit().putLong(key, value).apply();
    }
    
    public long getLong(String key, long defaultValue) {
        return preferences.getLong(key, defaultValue);
    }
    
    public void clear() {
        preferences.edit().clear().apply();
    }
}
