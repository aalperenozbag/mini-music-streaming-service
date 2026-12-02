final class Player {
    private Playlist queue;
    private Playlist.Entry current;
    private SongLibrary.Entry single;
    private boolean paused;
    private boolean repeat;

    void play(Playlist playlist) {
        if (playlist.first() == null) {
            throw new IllegalArgumentException("Playlist is empty.");
        }
        queue = playlist;
        current = playlist.first();
        single = null;
        paused = false;
    }

    void play(SongLibrary.Entry song) {
        queue = null;
        current = null;
        single = song;
        paused = false;
    }

    void togglePause() {
        requireCurrent();
        paused = !paused;
    }

    void setRepeat(boolean enabled) {
        repeat = enabled;
    }

    void step(boolean forward) {
        requireCurrent();
        if (single != null) {
            if (!repeat) {
                throw boundary(forward);
            }
            return;
        }
        Playlist.Entry neighbor = forward ? current.next() : current.previous();
        if (neighbor == null) {
            if (!repeat) {
                throw boundary(forward);
            }
            neighbor = forward ? queue.first() : queue.last();
        }
        current = neighbor;
    }

    Song currentSong() {
        return current == null ? single.song() : current.song();
    }

    boolean isPaused() {
        return paused;
    }

    void removeEntry(Playlist playlist, Playlist.Entry entry) {
        if (current == entry) {
            current = entry.next() == null ? entry.previous() : entry.next();
            if (current == null) {
                stop();
            }
        }
        playlist.unlink(entry);
    }

    void removeSingleSong(int id) {
        if (single != null && single.song().id() == id) {
            stop();
        }
    }

    private void stop() {
        queue = null;
        current = null;
        single = null;
        paused = false;
    }

    private void requireCurrent() {
        if (current == null && single == null) {
            throw new IllegalArgumentException("Nothing is playing.");
        }
    }

    private static IllegalArgumentException boundary(boolean forward) {
        return new IllegalArgumentException(forward ? "Already at the end of the queue."
                : "Already at the beginning of the queue.");
    }
}
