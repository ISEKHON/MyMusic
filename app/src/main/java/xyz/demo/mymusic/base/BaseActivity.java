package xyz.demo.mymusic.base;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewbinding.ViewBinding;

/**
 * Base Activity class with common functionality
 */
public abstract class BaseActivity<VB extends ViewBinding> extends AppCompatActivity {
    
    protected VB binding;
    
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = getViewBinding();
        setContentView(binding.getRoot());
        
        setupUI();
        observeData();
    }
    
    /**
     * Provide the ViewBinding instance
     */
    protected abstract VB getViewBinding();
    
    /**
     * Setup UI components (initialize views, set listeners, etc.)
     */
    protected abstract void setupUI();
    
    /**
     * Observe LiveData and other data sources
     */
    protected void observeData() {
        // Override in subclasses if needed
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
    
    /**
     * Show toast message
     */
    protected void showToast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Show long toast message
     */
    protected void showLongToast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show();
    }
}
