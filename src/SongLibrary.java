import java.io.BufferedWriter;
import java.io.IOException;

final class SongLibrary {
    static final class Entry {
        private Song song;
        private Entry next;

        private Entry(Song song, Entry next) {
            this.song = song;
            this.next = next;
        }

        Song song() {
            return song;
        }

        void recordPlay() {
            if (song.playCount() < Long.MAX_VALUE) {
                song = new Song(song.id(), song.title(), song.artist(), song.album(),
                        song.durationSeconds(), song.genre(), song.playCount() + 1);
            }
        }
    }

    private Entry[] buckets = new Entry[16];
    private int size;

    int size() {
        return size;
    }

    Song get(int id) {
        return reference(id).song();
    }

    void add(Song song) {
        if (!addIfAbsent(song)) {
            throw new IllegalArgumentException("Song ID " + song.id() + " already exists.");
        }
    }

    boolean addIfAbsent(Song song) {
        if (find(song.id()) != null) {
            return false;
        }
        if (size == buckets.length - buckets.length / 4) {
            grow();
        }
        int index = bucket(song.id(), buckets.length);
        buckets[index] = new Entry(song, buckets[index]);
        size++;
        return true;
    }

    void update(Song song) {
        reference(song.id()).song = song;
    }

    void remove(int id) {
        int index = bucket(id, buckets.length);
        Entry previous = null;
        for (Entry entry = buckets[index]; entry != null; entry = entry.next) {
            if (entry.song.id() == id) {
                if (previous == null) {
                    buckets[index] = entry.next;
                } else {
                    previous.next = entry.next;
                }
                size--;
                return;
            }
            previous = entry;
        }
        throw missing(id);
    }

    void writeSongs(BufferedWriter writer) throws IOException {
        for (Entry head : buckets) {
            for (Entry entry = head; entry != null; entry = entry.next) {
                writer.write("song " + SongText.format(entry.song));
                writer.newLine();
            }
        }
    }

    Entry reference(int id) {
        Entry entry = find(id);
        if (entry == null) {
            throw missing(id);
        }
        return entry;
    }

    private Entry find(int id) {
        for (Entry entry = buckets[bucket(id, buckets.length)]; entry != null; entry = entry.next) {
            if (entry.song.id() == id) {
                return entry;
            }
        }
        return null;
    }

    private void grow() {
        Entry[] larger = new Entry[buckets.length * 2];
        for (Entry head : buckets) {
            Entry entry = head;
            while (entry != null) {
                Entry next = entry.next;
                int index = bucket(entry.song.id(), larger.length);
                entry.next = larger[index];
                larger[index] = entry;
                entry = next;
            }
        }
        buckets = larger;
    }

    private static int bucket(int id, int capacity) {
        int hash = id * 0x9E3779B9;
        hash ^= hash >>> 16;
        return hash & (capacity - 1);
    }

    private static IllegalArgumentException missing(int id) {
        return new IllegalArgumentException("Song ID " + id + " was not found.");
    }
}
