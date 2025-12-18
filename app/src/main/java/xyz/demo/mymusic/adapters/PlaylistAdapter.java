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
import xyz.demo.mymusic.models.Playlist;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying playlists
 */
public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {
    
    private List<Playlist> playlists;
    private OnPlaylistClickListener listener;
    
    public PlaylistAdapter() {
        this.playlists = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_playlist, parent, false);
        return new PlaylistViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {
        Playlist playlist = playlists.get(position);
        holder.bind(playlist);
    }
    
    @Override
    public int getItemCount() {
        return playlists.size();
    }
    
    /**
     * Update playlists using DiffUtil
     */
    public void setPlaylists(List<Playlist> newPlaylists) {
        if (newPlaylists == null) {
            newPlaylists = new ArrayList<>();
        }
        
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new PlaylistDiffCallback(playlists, newPlaylists));
        playlists.clear();
        playlists.addAll(newPlaylists);
        diffResult.dispatchUpdatesTo(this);
    }
    
    /**
     * Set click listener
     */
    public void setOnPlaylistClickListener(OnPlaylistClickListener listener) {
        this.listener = listener;
    }
    
    /**
     * ViewHolder for playlist items
     */
    class PlaylistViewHolder extends RecyclerView.ViewHolder {
        private final ImageView coverImageView;
        private final TextView titleTextView;
        private final TextView songCountTextView;
        
        public PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            coverImageView = itemView.findViewById(R.id.playlistCover);
            titleTextView = itemView.findViewById(R.id.playlistTitle);
            songCountTextView = itemView.findViewById(R.id.playlistSongCount);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onPlaylistClick(playlists.get(position), position);
                }
            });
        }
        
        public void bind(Playlist playlist) {
            titleTextView.setText(playlist.getName());
            
            int songCount = playlist.getSongCount();
            String countText = songCount + " " + (songCount == 1 ? "song" : "songs");
            songCountTextView.setText(countText);
            
            // Load cover - use first song's thumbnail or default
            Glide.with(itemView.getContext())
                .load(playlist.getThumbnailUrl())
                .transform(new RoundedCorners(16))
                .placeholder(R.drawable.ic_playlist)
                .error(R.drawable.ic_playlist)
                .into(coverImageView);
        }
    }
    
    /**
     * DiffUtil callback
     */
    static class PlaylistDiffCallback extends DiffUtil.Callback {
        private final List<Playlist> oldList;
        private final List<Playlist> newList;
        
        public PlaylistDiffCallback(List<Playlist> oldList, List<Playlist> newList) {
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
            Playlist oldPlaylist = oldList.get(oldItemPosition);
            Playlist newPlaylist = newList.get(newItemPosition);
            return oldPlaylist.getName().equals(newPlaylist.getName()) &&
                   oldPlaylist.getSongCount() == newPlaylist.getSongCount();
        }
    }
    
    /**
     * Click listener interface
     */
    public interface OnPlaylistClickListener {
        void onPlaylistClick(Playlist playlist, int position);
    }
}
