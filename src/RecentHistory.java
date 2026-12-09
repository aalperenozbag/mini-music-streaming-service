final class RecentHistory {
    static final class Entry {
        private final SongLibrary.Entry song;
        private Entry previous;
        private Entry next;

        private Entry(SongLibrary.Entry song) {
            this.song = song;
        }

        Song song() {
            return song.song();
        }

        Entry next() {
            return next;
        }
    }

    private final int capacity;
    private final HashTable<Integer, Entry> byId = new HashTable<>();
    private Entry first;
    private Entry last;
    private int size;

    RecentHistory(int capacity) {
        this.capacity = capacity;
    }

    Entry first() {
        return first;
    }

    boolean contains(int id) {
        return byId.get(id) != null;
    }

    void record(SongLibrary.Entry song) {
        int id = song.song().id();
        Entry entry = byId.get(id);
        if (entry != null) {
            unlink(entry);
        } else {
            if (size == capacity) {
                remove(last.song().id());
            }
            entry = new Entry(song);
            byId.insert(id, entry);
            size++;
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
            size--;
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
