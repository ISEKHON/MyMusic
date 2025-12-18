package xyz.demo.mymusic.base;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import java.util.ArrayList;
import java.util.List;

/**
 * Base Adapter class for RecyclerView
 */
public abstract class BaseAdapter<T, VB extends ViewBinding> extends RecyclerView.Adapter<BaseAdapter.BaseViewHolder<VB>> {
    
    protected List<T> items = new ArrayList<>();
    protected OnItemClickListener<T> onItemClickListener;
    protected OnItemLongClickListener<T> onItemLongClickListener;
    
    public interface OnItemClickListener<T> {
        void onItemClick(T item, int position);
    }
    
    public interface OnItemLongClickListener<T> {
        boolean onItemLongClick(T item, int position);
    }
    
    @NonNull
    @Override
    public BaseViewHolder<VB> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        VB binding = getViewBinding(LayoutInflater.from(parent.getContext()), parent);
        return new BaseViewHolder<>(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder<VB> holder, int position) {
        T item = items.get(position);
        bind(holder.binding, item, position);
        
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(item, position);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (onItemLongClickListener != null) {
                return onItemLongClickListener.onItemLongClick(item, position);
            }
            return false;
        });
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    /**
     * Get the ViewBinding for this adapter
     */
    protected abstract VB getViewBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent);
    
    /**
     * Bind data to the view holder
     */
    protected abstract void bind(@NonNull VB binding, T item, int position);
    
    /**
     * Update the list of items
     */
    public void submitList(List<T> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }
    
    /**
     * Add item to the list
     */
    public void addItem(T item) {
        items.add(item);
        notifyItemInserted(items.size() - 1);
    }
    
    /**
     * Remove item from the list
     */
    public void removeItem(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);
            notifyItemRemoved(position);
        }
    }
    
    /**
     * Clear all items
     */
    public void clear() {
        items.clear();
        notifyDataSetChanged();
    }
    
    /**
     * Get item at position
     */
    public T getItem(int position) {
        return items.get(position);
    }
    
    /**
     * Set item click listener
     */
    public void setOnItemClickListener(OnItemClickListener<T> listener) {
        this.onItemClickListener = listener;
    }
    
    /**
     * Set item long click listener
     */
    public void setOnItemLongClickListener(OnItemLongClickListener<T> listener) {
        this.onItemLongClickListener = listener;
    }
    
    /**
     * ViewHolder class
     */
    public static class BaseViewHolder<VB extends ViewBinding> extends RecyclerView.ViewHolder {
        public final VB binding;
        
        public BaseViewHolder(@NonNull VB binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
