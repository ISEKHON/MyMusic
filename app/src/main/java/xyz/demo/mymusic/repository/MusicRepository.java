package xyz.demo.mymusic.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import xyz.demo.mymusic.database.MusicDatabase;
import xyz.demo.mymusic.database.dao.AlbumDao;
import xyz.demo.mymusic.database.dao.ArtistDao;
import xyz.demo.mymusic.database.dao.LyricsDao;
import xyz.demo.mymusic.database.dao.PlaylistDao;
import xyz.demo.mymusic.database.dao.SearchHistoryDao;
import xyz.demo.mymusic.database.dao.SongDao;
import xyz.demo.mymusic.database.entities.AlbumEntity;
import xyz.demo.mymusic.database.entities.ArtistEntity;
import xyz.demo.mymusic.database.entities.PlaylistEntity;
import xyz.demo.mymusic.database.entities.PlaylistSongCrossRef;
import xyz.demo.mymusic.database.entities.SearchHistoryEntity;
import xyz.demo.mymusic.database.entities.SongEntity;
import xyz.demo.mymusic.models.Album;
import xyz.demo.mymusic.models.Artist;
import xyz.demo.mymusic.models.Playlist;
import xyz.demo.mymusic.models.Song;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository for local database operations
 */
public class MusicRepository {
    
    private final MusicDatabase database;
    private final SongDao songDao;
    private final AlbumDao albumDao;
    private final ArtistDao artistDao;
    private final PlaylistDao playlistDao;
    private final SearchHistoryDao searchHistoryDao;
    private final LyricsDao lyricsDao;
    private final ExecutorService executorService;
    
    public MusicRepository(Context context) {
        this.database = MusicDatabase.getInstance(context);
        this.songDao = database.songDao();
        this.albumDao = database.albumDao();
        this.artistDao = database.artistDao();
        this.playlistDao = database.playlistDao();
        this.searchHistoryDao = database.searchHistoryDao();
        this.lyricsDao = database.lyricsDao();
        this.executorService = Executors.newFixedThreadPool(4);
    }
    
    // ========== Song Operations ==========
    
    public LiveData<List<Song>> getAllSongs() {
        return Transformations.map(songDao.getAllSongs(), entities -> {
            List<Song> songs = new ArrayList<>();
            if (entities != null) {
                for (SongEntity entity : entities) {
                    songs.add(Song.fromEntity(entity));
                }
            }
            return songs;
        });
    }
    
    public LiveData<List<Song>> getLikedSongs() {
        return Transformations.map(songDao.getLikedSongs(), entities -> {
            List<Song> songs = new ArrayList<>();
            if (entities != null) {
                for (SongEntity entity : entities) {
                    songs.add(Song.fromEntity(entity));
                }
            }
            return songs;
        });
    }
    
    public LiveData<List<Song>> getRecentlyPlayed(int limit) {
        return Transformations.map(songDao.getRecentlyPlayed(limit), entities -> {
            List<Song> songs = new ArrayList<>();
            if (entities != null) {
                for (SongEntity entity : entities) {
                    songs.add(Song.fromEntity(entity));
                }
            }
            return songs;
        });
    }
    
    public LiveData<Song> getSongById(String songId) {
        return Transformations.map(songDao.getSongById(songId), Song::fromEntity);
    }
    
    public void insertSong(Song song) {
        executorService.execute(() -> {
            if (song != null) {
                songDao.insert(song.toEntity());
            }
        });
    }
    
    public void updateSong(Song song) {
        executorService.execute(() -> {
            if (song != null) {
                songDao.update(song.toEntity());
            }
        });
    }
    
    public void toggleLike(String songId, boolean liked) {
        executorService.execute(() -> {
            songDao.updateLikedStatus(songId, liked);
        });
    }
    
    public void incrementPlayCount(String songId) {
        executorService.execute(() -> {
            songDao.incrementPlayCount(songId, System.currentTimeMillis());
        });
    }
    
    public LiveData<List<Song>> searchSongs(String query) {
        return Transformations.map(songDao.searchSongs(query), entities -> {
            List<Song> songs = new ArrayList<>();
            if (entities != null) {
                for (SongEntity entity : entities) {
                    songs.add(Song.fromEntity(entity));
                }
            }
            return songs;
        });
    }
    
    // ========== Album Operations ==========
    
    public LiveData<List<Album>> getAllAlbums() {
        return Transformations.map(albumDao.getAllAlbums(), entities -> {
            List<Album> albums = new ArrayList<>();
            if (entities != null) {
                for (AlbumEntity entity : entities) {
                    albums.add(Album.fromEntity(entity));
                }
            }
            return albums;
        });
    }
    
    public LiveData<Album> getAlbumById(String albumId) {
        return Transformations.map(albumDao.getAlbumById(albumId), Album::fromEntity);
    }
    
    public void insertAlbum(Album album) {
        executorService.execute(() -> {
            if (album != null) {
                albumDao.insert(album.toEntity());
            }
        });
    }
    
    public LiveData<List<Album>> searchAlbums(String query) {
        return Transformations.map(albumDao.searchAlbums(query), entities -> {
            List<Album> albums = new ArrayList<>();
            if (entities != null) {
                for (AlbumEntity entity : entities) {
                    albums.add(Album.fromEntity(entity));
                }
            }
            return albums;
        });
    }
    
    // ========== Artist Operations ==========
    
    public LiveData<List<Artist>> getAllArtists() {
        return Transformations.map(artistDao.getAllArtists(), entities -> {
            List<Artist> artists = new ArrayList<>();
            if (entities != null) {
                for (ArtistEntity entity : entities) {
                    artists.add(Artist.fromEntity(entity));
                }
            }
            return artists;
        });
    }
    
    public LiveData<Artist> getArtistById(String artistId) {
        return Transformations.map(artistDao.getArtistById(artistId), Artist::fromEntity);
    }
    
    public void insertArtist(Artist artist) {
        executorService.execute(() -> {
            if (artist != null) {
                artistDao.insert(artist.toEntity());
            }
        });
    }
    
    public LiveData<List<Artist>> searchArtists(String query) {
        return Transformations.map(artistDao.searchArtists(query), entities -> {
            List<Artist> artists = new ArrayList<>();
            if (entities != null) {
                for (ArtistEntity entity : entities) {
                    artists.add(Artist.fromEntity(entity));
                }
            }
            return artists;
        });
    }
    
    // ========== Playlist Operations ==========
    
    public LiveData<List<Playlist>> getAllPlaylists() {
        return Transformations.map(playlistDao.getAllPlaylists(), entities -> {
            List<Playlist> playlists = new ArrayList<>();
            if (entities != null) {
                for (PlaylistEntity entity : entities) {
                    playlists.add(Playlist.fromEntity(entity));
                }
            }
            return playlists;
        });
    }
    
    public LiveData<Playlist> getPlaylistById(long playlistId) {
        return Transformations.map(playlistDao.getPlaylistById(playlistId), Playlist::fromEntity);
    }
    
    public void createPlaylist(Playlist playlist, OnPlaylistCreatedListener listener) {
        executorService.execute(() -> {
            if (playlist != null) {
                long id = playlistDao.insert(playlist.toEntity());
                if (listener != null) {
                    listener.onPlaylistCreated(id);
                }
            }
        });
    }
    
    public void updatePlaylist(Playlist playlist) {
        executorService.execute(() -> {
            if (playlist != null) {
                playlistDao.update(playlist.toEntity());
            }
        });
    }
    
    public void deletePlaylist(long playlistId) {
        executorService.execute(() -> {
            playlistDao.deleteById(playlistId);
        });
    }
    
    public void addSongToPlaylist(long playlistId, String songId, int position) {
        executorService.execute(() -> {
            PlaylistSongCrossRef crossRef = new PlaylistSongCrossRef(playlistId, songId);
            crossRef.setPosition(position);
            playlistDao.addSongToPlaylist(crossRef);
            
            // Update song count
            List<String> songIds = playlistDao.getSongIdsInPlaylistSync(playlistId);
            playlistDao.updateSongCount(playlistId, songIds.size(), System.currentTimeMillis());
        });
    }
    
    public void removeSongFromPlaylist(long playlistId, String songId) {
        executorService.execute(() -> {
            playlistDao.removeSongFromPlaylist(playlistId, songId);
            
            // Update song count
            List<String> songIds = playlistDao.getSongIdsInPlaylistSync(playlistId);
            playlistDao.updateSongCount(playlistId, songIds.size(), System.currentTimeMillis());
        });
    }
    
    // ========== Search History ==========
    
    public LiveData<List<SearchHistoryEntity>> getSearchHistory(int limit) {
        return searchHistoryDao.getSearchHistory(limit);
    }
    
    public void addSearchHistory(String query) {
        executorService.execute(() -> {
            searchHistoryDao.insert(new SearchHistoryEntity(query));
        });
    }
    
    public void clearSearchHistory() {
        executorService.execute(() -> {
            searchHistoryDao.clearAll();
        });
    }
    
    // ========== Callback Interfaces ==========
    
    public interface OnPlaylistCreatedListener {
        void onPlaylistCreated(long playlistId);
    }
    
    /**
     * Shutdown executor service
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
