package xyz.demo.mymusic.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;

/**
 * Base Fragment class with common functionality
 */
public abstract class BaseFragment<VB extends ViewBinding> extends Fragment {
    
    protected VB binding;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = getViewBinding(inflater, container);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupUI();
        observeData();
    }
    
    /**
     * Provide the ViewBinding instance
     */
    protected abstract VB getViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);
    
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
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    
    /**
     * Show toast message
     */
    protected void showToast(String message) {
        if (getContext() != null) {
            android.widget.Toast.makeText(getContext(), message, 
                android.widget.Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Show long toast message
     */
    protected void showLongToast(String message) {
        if (getContext() != null) {
            android.widget.Toast.makeText(getContext(), message, 
                android.widget.Toast.LENGTH_LONG).show();
        }
    }
}
