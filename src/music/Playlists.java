package music;

import java.io.BufferedWriter;
import java.io.IOException;

final class Playlists {
    private record NamedPlaylist(String name, Playlist playlist, NamedPlaylist next) {
    }

    private NamedPlaylist first;

    void create(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Playlist name cannot be blank.");
        }
        if (find(name) != null) {
            throw new IllegalArgumentException("Playlist " + SongText.quote(name) + " already exists.");
        }
        first = new NamedPlaylist(name, new Playlist(), first);
    }

    Playlist get(String name) {
        Playlist playlist = find(name);
        if (playlist == null) {
            throw new IllegalArgumentException("Playlist " + SongText.quote(name) + " was not found.");
        }
        return playlist;
    }

    void write(BufferedWriter writer) throws IOException {
        for (NamedPlaylist named = first; named != null; named = named.next()) {
            String name = SongText.quote(named.name());
            writer.write("playlist " + name);
            writer.newLine();
            for (Playlist.Entry entry = named.playlist().first(); entry != null; entry = entry.next()) {
                writer.write("entry " + name + " " + entry.song().id());
                writer.newLine();
            }
        }
    }

    void removeSong(int id, Player player) {
        for (NamedPlaylist named = first; named != null; named = named.next()) {
            Playlist playlist = named.playlist();
            boolean changed = false;
            for (Playlist.Entry entry = playlist.first(); entry != null; ) {
                Playlist.Entry next = entry.next();
                if (entry.song().id() == id) {
                    player.removeEntry(playlist, entry);
                    changed = true;
                }
                entry = next;
            }
            if (changed) {
                player.playlistChanged(playlist);
            }
        }
        player.removeSingleSong(id);
    }

    int deduplicate(String name, Player player) {
        Playlist playlist = get(name);
        HashTable<Integer, Boolean> seen = new HashTable<>();
        int removed = 0;
        for (Playlist.Entry entry = playlist.first(); entry != null; ) {
            Playlist.Entry next = entry.next();
            int id = entry.song().id();
            if (seen.get(id) == null) {
                seen.insert(id, true);
            } else {
                player.removeEntry(playlist, entry);
                removed++;
            }
            entry = next;
        }
        if (removed > 0) {
            player.playlistChanged(playlist);
        }
        return removed;
    }

    private Playlist find(String name) {
        for (NamedPlaylist named = first; named != null; named = named.next()) {
            if (named.name().equals(name)) {
                return named.playlist();
            }
        }
        return null;
    }
}
