package xyz.demo.mymusic.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.google.android.material.card.MaterialCardView;
import xyz.demo.mymusic.R;
import xyz.demo.mymusic.databinding.ItemQueueSongBinding;
import xyz.demo.mymusic.models.Song;

/**
 * Adapter for queue songs
 */
public class QueueSongAdapter extends ListAdapter<Song, QueueSongAdapter.ViewHolder> {
    
    private OnItemClickListener listener;
    private OnRemoveClickListener removeListener;
    private String currentSongId;
    
    public interface OnItemClickListener {
        void onItemClick(Song song, int position);
    }
    
    public interface OnRemoveClickListener {
        void onRemoveClick(Song song, int position);
    }
    
    public QueueSongAdapter() {
        super(DIFF_CALLBACK);
    }
    
    private static final DiffUtil.ItemCallback<Song> DIFF_CALLBACK = new DiffUtil.ItemCallback<Song>() {
        @Override
        public boolean areItemsTheSame(@NonNull Song oldItem, @NonNull Song newItem) {
            return oldItem.getId().equals(newItem.getId());
        }
        
        @Override
        public boolean areContentsTheSame(@NonNull Song oldItem, @NonNull Song newItem) {
            return oldItem.getId().equals(newItem.getId()) &&
                   oldItem.getTitle().equals(newItem.getTitle()) &&
                   oldItem.getArtistName().equals(newItem.getArtistName());
        }
    };
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQueueSongBinding binding = ItemQueueSongBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Song song = getItem(position);
        holder.bind(song, position);
    }
    
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
    
    public void setOnRemoveClickListener(OnRemoveClickListener listener) {
        this.removeListener = listener;
    }
    
    public void setCurrentSongId(String songId) {
        this.currentSongId = songId;
        notifyDataSetChanged();
    }
    
    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemQueueSongBinding binding;
        
        ViewHolder(ItemQueueSongBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        void bind(Song song, int position) {
            binding.queueSongTitle.setText(song.getTitle());
            binding.queueSongArtist.setText(song.getArtistName());
            
            // Load thumbnail
            Glide.with(itemView.getContext())
                .load(song.getThumbnailUrl())
                .transform(new RoundedCorners(16))
                .placeholder(R.drawable.ic_music_note)
                .error(R.drawable.ic_music_note)
                .into(binding.queueSongThumbnail);
            
            // Highlight current song
            boolean isCurrentSong = song.getId().equals(currentSongId);
            MaterialCardView cardView = (MaterialCardView) itemView;
            cardView.setStrokeColor(itemView.getContext().getColor(
                isCurrentSong ? R.color.colorPrimary : android.R.color.transparent
            ));
            cardView.setStrokeWidth(isCurrentSong ? 4 : 0);
            
            // Click listener
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(song, getBindingAdapterPosition());
                }
            });
            
            // Remove button
            binding.removeButton.setOnClickListener(v -> {
                if (removeListener != null) {
                    removeListener.onRemoveClick(song, getBindingAdapterPosition());
                }
            });
        }
    }
}
