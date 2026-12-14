package music;

import java.io.BufferedWriter;
import java.io.IOException;

final class RecentHistory {
    static final class Entry {
        private final Song song;
        private Entry previous;
        private Entry next;

        private Entry(Song song) {
            this.song = song;
        }

        Song song() {
            return song;
        }

        Entry next() {
            return next;
        }
    }

    private final int capacity;
    private final HashTable<Integer, Entry> byId = new HashTable<>();
    private Entry first;
    private Entry last;

    RecentHistory(int capacity) {
        this.capacity = capacity;
    }

    Entry first() {
        return first;
    }

    boolean contains(int id) {
        return byId.get(id) != null;
    }

    void write(BufferedWriter writer) throws IOException {
        // Load uses record(), so write the oldest first.
        for (Entry entry = last; entry != null; entry = entry.previous) {
            writer.write("recent " + entry.song().id());
            writer.newLine();
        }
    }

    void record(Song song) {
        int id = song.id();
        Entry entry = byId.get(id);
        if (entry != null) {
            unlink(entry);
        } else {
            if (byId.size() == capacity) {
                remove(last.song().id());
            }
            entry = new Entry(song);
            byId.insert(id, entry);
        }
        entry.next = first;
        if (first == null) {
            last = entry;
        } else {
            first.previous = entry;
        }
        first = entry;
    }

    void remove(int id) {
        Entry entry = byId.remove(id);
        if (entry != null) {
            unlink(entry);
        }
    }

    private void unlink(Entry entry) {
        if (entry.previous == null) {
            first = entry.next;
        } else {
            entry.previous.next = entry.next;
        }
        if (entry.next == null) {
            last = entry.previous;
        } else {
            entry.next.previous = entry.previous;
        }
        entry.previous = null;
        entry.next = null;
    }
}
