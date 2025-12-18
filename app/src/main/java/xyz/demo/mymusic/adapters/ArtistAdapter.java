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
import xyz.demo.mymusic.models.Artist;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying artists in RecyclerView
 */
public class ArtistAdapter extends RecyclerView.Adapter<ArtistAdapter.ArtistViewHolder> {
    
    private List<Artist> artists;
    private OnArtistClickListener listener;
    
    public ArtistAdapter() {
        this.artists = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public ArtistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_artist, parent, false);
        return new ArtistViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ArtistViewHolder holder, int position) {
        Artist artist = artists.get(position);
        holder.bind(artist);
    }
    
    @Override
    public int getItemCount() {
        return artists.size();
    }
    
    /**
     * Update artists list using DiffUtil
     */
    public void setArtists(List<Artist> newArtists) {
        if (newArtists == null) {
            newArtists = new ArrayList<>();
        }
        
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new ArtistDiffCallback(artists, newArtists));
        artists.clear();
        artists.addAll(newArtists);
        diffResult.dispatchUpdatesTo(this);
    }
    
    /**
     * Get artist at position
     */
    public Artist getArtistAt(int position) {
        if (position >= 0 && position < artists.size()) {
            return artists.get(position);
        }
        return null;
    }
    
    /**
     * Set click listener
     */
    public void setOnArtistClickListener(OnArtistClickListener listener) {
        this.listener = listener;
    }
    
    /**
     * ViewHolder for artist items
     */
    class ArtistViewHolder extends RecyclerView.ViewHolder {
        private final ImageView photoImageView;
        private final TextView nameTextView;
        
        public ArtistViewHolder(@NonNull View itemView) {
            super(itemView);
            photoImageView = itemView.findViewById(R.id.artistPhoto);
            nameTextView = itemView.findViewById(R.id.artistName);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onArtistClick(artists.get(position), position);
                }
            });
        }
        
        public void bind(Artist artist) {
            nameTextView.setText(artist.getName());
            
            // Load artist photo with Glide (circular)
            Glide.with(itemView.getContext())
                .load(artist.getThumbnailUrl())
                .transform(new RoundedCorners(999)) // Very large radius for circular effect
                .placeholder(R.drawable.ic_artist)
                .error(R.drawable.ic_artist)
                .into(photoImageView);
        }
    }
    
    /**
     * DiffUtil callback
     */
    static class ArtistDiffCallback extends DiffUtil.Callback {
        private final List<Artist> oldList;
        private final List<Artist> newList;
        
        public ArtistDiffCallback(List<Artist> oldList, List<Artist> newList) {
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
            Artist oldArtist = oldList.get(oldItemPosition);
            Artist newArtist = newList.get(newItemPosition);
            return oldArtist.getName().equals(newArtist.getName());
        }
    }
    
    /**
     * Click listener interface
     */
    public interface OnArtistClickListener {
        void onArtistClick(Artist artist, int position);
    }
}
