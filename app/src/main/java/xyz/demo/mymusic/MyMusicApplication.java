package xyz.demo.mymusic;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import xyz.demo.mymusic.constants.AppConstants;
import xyz.demo.mymusic.utils.PreferencesManager;

/**
 * Application class for initialization
 */
public class MyMusicApplication extends Application {
    
    private static MyMusicApplication instance;
    private PreferencesManager preferencesManager;
    
    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Initialize PreferencesManager
        preferencesManager = new PreferencesManager(this);
        
        // Create notification channel
        createNotificationChannel();
        
        // Apply theme
        applyTheme();
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                AppConstants.NOTIFICATION_CHANNEL_ID,
                AppConstants.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Music playback controls");
            channel.setShowBadge(false);
            
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    
    private void applyTheme() {
        int themeMode = preferencesManager.getThemeMode();
        // Theme application logic will be added later
    }
    
    public static MyMusicApplication getInstance() {
        return instance;
    }
    
    public PreferencesManager getPreferencesManager() {
        return preferencesManager;
    }
}
