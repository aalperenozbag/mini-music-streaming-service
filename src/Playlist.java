final class Playlist {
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

        SongLibrary.Entry songReference() {
            return song;
        }

        Entry previous() {
            return previous;
        }

        Entry next() {
            return next;
        }
    }

    private Entry first;
    private Entry last;
    private int size;

    Entry first() {
        return first;
    }

    Entry last() {
        return last;
    }

    int size() {
        return size;
    }

    void append(SongLibrary.Entry song) {
        insertBefore(new Entry(song), null);
    }

    void insert(SongLibrary.Entry song, int position) {
        if (position == size + 1) {
            append(song);
        } else {
            insertBefore(new Entry(song), entryAt(position));
        }
    }

    Entry entryAt(int position) {
        if (position < 1 || position > size) {
            throw new IllegalArgumentException("Position " + position
                    + " is out of range for a playlist with " + size + " entries.");
        }
        if (position - 1 <= size - position) {
            Entry entry = first;
            for (int index = 1; index < position; index++) {
                entry = entry.next;
            }
            return entry;
        }
        Entry entry = last;
        for (int index = size; index > position; index--) {
            entry = entry.previous;
        }
        return entry;
    }

    void move(int from, int to) {
        Entry entry = entryAt(from);
        if (from == to) {
            return;
        }
        Entry target = entryAt(to);
        // A forward move inserts after the old occupant of the final position.
        Entry successor = from < to ? target.next : target;
        unlink(entry);
        insertBefore(entry, successor);
    }

    int appendFrom(Playlist source) {
        int originalSize = source.size;
        Entry entry = source.first;
        for (int index = 0; index < originalSize; index++) {
            append(entry.song);
            entry = entry.next;
        }
        return originalSize;
    }

    void unlink(Entry entry) {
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
        size--;
    }

    private void insertBefore(Entry entry, Entry successor) {
        Entry predecessor = successor == null ? last : successor.previous;
        entry.previous = predecessor;
        entry.next = successor;
        if (predecessor == null) {
            first = entry;
        } else {
            predecessor.next = entry;
        }
        if (successor == null) {
            last = entry;
        } else {
            successor.previous = entry;
        }
        size++;
    }
}
