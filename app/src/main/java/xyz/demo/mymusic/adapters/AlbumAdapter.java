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
import xyz.demo.mymusic.models.Album;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying albums in RecyclerView
 */
public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder> {
    
    private List<Album> albums;
    private OnAlbumClickListener listener;
    
    public AlbumAdapter() {
        this.albums = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_album, parent, false);
        return new AlbumViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull AlbumViewHolder holder, int position) {
        Album album = albums.get(position);
        holder.bind(album);
    }
    
    @Override
    public int getItemCount() {
        return albums.size();
    }
    
    /**
     * Update albums list using DiffUtil
     */
    public void setAlbums(List<Album> newAlbums) {
        if (newAlbums == null) {
            newAlbums = new ArrayList<>();
        }
        
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new AlbumDiffCallback(albums, newAlbums));
        albums.clear();
        albums.addAll(newAlbums);
        diffResult.dispatchUpdatesTo(this);
    }
    
    /**
     * Get album at position
     */
    public Album getAlbumAt(int position) {
        if (position >= 0 && position < albums.size()) {
            return albums.get(position);
        }
        return null;
    }
    
    /**
     * Set click listener
     */
    public void setOnAlbumClickListener(OnAlbumClickListener listener) {
        this.listener = listener;
    }
    
    /**
     * ViewHolder for album items
     */
    class AlbumViewHolder extends RecyclerView.ViewHolder {
        private final ImageView coverImageView;
        private final TextView titleTextView;
        private final TextView artistTextView;
        private final TextView yearTextView;
        
        public AlbumViewHolder(@NonNull View itemView) {
            super(itemView);
            coverImageView = itemView.findViewById(R.id.albumCover);
            titleTextView = itemView.findViewById(R.id.albumTitle);
            artistTextView = itemView.findViewById(R.id.albumArtist);
            yearTextView = itemView.findViewById(R.id.albumYear);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onAlbumClick(albums.get(position), position);
                }
            });
        }
        
        public void bind(Album album) {
            titleTextView.setText(album.getTitle());
            artistTextView.setText(album.getArtistName());
            
            if (album.getYear() > 0) {
                yearTextView.setVisibility(View.VISIBLE);
                yearTextView.setText(String.valueOf(album.getYear()));
            } else {
                yearTextView.setVisibility(View.GONE);
            }
            
            // Load album cover with Glide
            Glide.with(itemView.getContext())
                .load(album.getThumbnailUrl())
                .transform(new RoundedCorners(24))
                .placeholder(R.drawable.ic_album)
                .error(R.drawable.ic_album)
                .into(coverImageView);
        }
    }
    
    /**
     * DiffUtil callback
     */
    static class AlbumDiffCallback extends DiffUtil.Callback {
        private final List<Album> oldList;
        private final List<Album> newList;
        
        public AlbumDiffCallback(List<Album> oldList, List<Album> newList) {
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
            Album oldAlbum = oldList.get(oldItemPosition);
            Album newAlbum = newList.get(newItemPosition);
            return oldAlbum.getTitle().equals(newAlbum.getTitle()) &&
                   oldAlbum.getArtistName().equals(newAlbum.getArtistName());
        }
    }
    
    /**
     * Click listener interface
     */
    public interface OnAlbumClickListener {
        void onAlbumClick(Album album, int position);
    }
}
