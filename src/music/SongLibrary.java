package music;

import java.io.BufferedWriter;
import java.io.IOException;

final class SongLibrary {
    private final HashTable<Integer, Song> songs = new HashTable<>();
    private final SongIndexes indexes = new SongIndexes();

    SongIndexes indexes() {
        return indexes;
    }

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
        indexes.add(song);
    }

    void update(Song song) {
        Song existing = get(song.id());
        indexes.remove(existing);
        existing.copyDetailsFrom(song);
        indexes.add(existing);
    }

    void remove(int id) {
        Song removed = songs.remove(id);
        if (removed == null) {
            throw missing(id);
        }
        indexes.remove(removed);
    }

    void recordPlay(Song song) {
        indexes.removeRank(song);
        song.recordPlay();
        indexes.addRank(song);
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
