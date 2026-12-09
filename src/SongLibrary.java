import java.io.BufferedWriter;
import java.io.IOException;

final class SongLibrary {
    private final HashTable<Integer, Song> songs = new HashTable<>();

    int size() {
        return songs.size();
    }

    Song get(int id) {
        Song song = songs.get(id);
        if (song == null) {
            throw missing(id);
        }
        return song;
    }

    void add(Song song) {
        if (songs.get(song.id()) != null) {
            throw new IllegalArgumentException("Song ID " + song.id() + " already exists.");
        }
        songs.insert(song.id(), song);
    }

    void update(Song song) {
        get(song.id()).copyDetailsFrom(song);
    }

    void remove(int id) {
        if (songs.remove(id) == null) {
            throw missing(id);
        }
    }

    void writeSongs(BufferedWriter writer) throws IOException {
        songs.forEachValue(song -> {
            writer.write("song " + SongText.format(song));
            writer.newLine();
        });
    }

    private static IllegalArgumentException missing(int id) {
        return new IllegalArgumentException("Song ID " + id + " was not found.");
    }
}
