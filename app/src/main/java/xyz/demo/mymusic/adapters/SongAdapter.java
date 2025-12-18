package xyz.demo.mymusic.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import xyz.demo.mymusic.R;
import xyz.demo.mymusic.models.Song;
import xyz.demo.mymusic.utils.FormatUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying songs in RecyclerView
 */
public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {
    
    private List<Song> songs;
    private OnSongClickListener listener;
    private OnSongLongClickListener longClickListener;
    
    public SongAdapter() {
        this.songs = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_song, parent, false);
        return new SongViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        Song song = songs.get(position);
        holder.bind(song);
    }
    
    @Override
    public int getItemCount() {
        return songs.size();
    }
    
    /**
     * Update songs list using DiffUtil for efficient updates
     */
    public void setSongs(List<Song> newSongs) {
        if (newSongs == null) {
            newSongs = new ArrayList<>();
        }
        
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new SongDiffCallback(songs, newSongs));
        songs.clear();
        songs.addAll(newSongs);
        diffResult.dispatchUpdatesTo(this);
    }
    
    /**
     * Get song at position
     */
    public Song getSongAt(int position) {
        if (position >= 0 && position < songs.size()) {
            return songs.get(position);
        }
        return null;
    }
    
    /**
     * Set click listener
     */
    public void setOnSongClickListener(OnSongClickListener listener) {
        this.listener = listener;
    }
    
    /**
     * Set long click listener
     */
    public void setOnSongLongClickListener(OnSongLongClickListener listener) {
        this.longClickListener = listener;
    }
    
    /**
     * ViewHolder for song items
     */
    class SongViewHolder extends RecyclerView.ViewHolder {
        private final ImageView thumbnailImageView;
        private final TextView titleTextView;
        private final TextView artistTextView;
        private final TextView durationTextView;
        private final ImageView moreOptionsImageView;
        
        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            thumbnailImageView = itemView.findViewById(R.id.songThumbnail);
            titleTextView = itemView.findViewById(R.id.songTitle);
            artistTextView = itemView.findViewById(R.id.songArtist);
            durationTextView = itemView.findViewById(R.id.songDuration);
            moreOptionsImageView = itemView.findViewById(R.id.songMoreOptions);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onSongClick(songs.get(position), position);
                }
            });
            
            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onSongLongClick(songs.get(position), position);
                    return true;
                }
                return false;
            });
            
            moreOptionsImageView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onSongLongClick(songs.get(position), position);
                }
            });
        }
        
        public void bind(Song song) {
            titleTextView.setText(song.getTitle());
            artistTextView.setText(song.getArtistName());
            
            // Hide duration if not available (common for quick picks from home page)
            if (song.getDuration() > 0) {
                durationTextView.setText(FormatUtils.formatDuration(song.getDuration()));
                durationTextView.setVisibility(View.VISIBLE);
            } else {
                durationTextView.setVisibility(View.GONE);
            }
            
            // Load thumbnail with Glide
            Glide.with(itemView.getContext())
                .load(song.getThumbnailUrl())
                .transform(new RoundedCorners(16))
                .placeholder(R.drawable.ic_music_note)
                .error(R.drawable.ic_music_note)
                .into(thumbnailImageView);
        }
    }
    
    /**
     * DiffUtil callback for efficient list updates
     */
    static class SongDiffCallback extends DiffUtil.Callback {
        private final List<Song> oldList;
        private final List<Song> newList;
        
        public SongDiffCallback(List<Song> oldList, List<Song> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }
        
        @Override
        public int getOldListSize() {
            return oldList.size();
        }
        
        @Override
        public int getNewListSize() {
            return newList.size();
        }
        
        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            return oldList.get(oldItemPosition).getId() == newList.get(newItemPosition).getId();
        }
        
        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            Song oldSong = oldList.get(oldItemPosition);
            Song newSong = newList.get(newItemPosition);
            return oldSong.getTitle().equals(newSong.getTitle()) &&
                   oldSong.getArtistName().equals(newSong.getArtistName());
        }
    }
    
    /**
     * Click listener interface
     */
    public interface OnSongClickListener {
        void onSongClick(Song song, int position);
    }
    
    /**
     * Long click listener interface
     */
    public interface OnSongLongClickListener {
        void onSongLongClick(Song song, int position);
    }
}
