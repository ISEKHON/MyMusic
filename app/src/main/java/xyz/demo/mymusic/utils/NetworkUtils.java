package xyz.demo.mymusic.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

/**
 * Utility class to monitor network connectivity
 */
public class NetworkUtils extends LiveData<Boolean> {
    
    private final ConnectivityManager connectivityManager;
    private final NetworkRequest networkRequest;
    
    private final ConnectivityManager.NetworkCallback networkCallback = 
        new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                postValue(true);
            }
            
            @Override
            public void onLost(@NonNull Network network) {
                postValue(false);
            }
        };
    
    public NetworkUtils(Context context) {
        connectivityManager = (ConnectivityManager) 
            context.getSystemService(Context.CONNECTIVITY_SERVICE);
        networkRequest = new NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build();
    }
    
    @Override
    protected void onActive() {
        super.onActive();
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
        postValue(isNetworkAvailable());
    }
    
    @Override
    protected void onInactive() {
        super.onInactive();
        connectivityManager.unregisterNetworkCallback(networkCallback);
    }
    
    /**
     * Check if network is currently available
     */
    public boolean isNetworkAvailable() {
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) return false;
        
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null && 
            (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
             capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
             capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }
    
    /**
     * Check if connected to WiFi
     */
    public boolean isWifiConnected() {
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) return false;
        
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null && 
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }
    
    /**
     * Static helper method
     */
    public static boolean isConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager) 
            context.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network network = cm.getActiveNetwork();
        if (network == null) return false;
        
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        return capabilities != null && 
            (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
             capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
             capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }
}
