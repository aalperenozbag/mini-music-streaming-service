final class Player {
    private final ListeningActivity listening;
    private Playlist queue;
    private Playlist.Entry current;
    private SongLibrary.Entry single;
    private boolean paused;
    private boolean pendingPlay;
    private boolean repeat;
    private boolean shuffle;
    private Playlist.Entry[] shuffled;
    private int shuffleIndex;

    Player(ListeningActivity listening) {
        this.listening = listening;
    }

    void play(Playlist playlist) {
        if (playlist.first() == null) {
            throw new IllegalArgumentException("Playlist is empty.");
        }
        queue = playlist;
        current = null;
        single = null;
        paused = false;
        if (shuffle) {
            rebuildShuffle();
        } else {
            current = playlist.first();
        }
        recordSelection();
    }

    void play(SongLibrary.Entry song) {
        queue = null;
        current = null;
        single = song;
        shuffled = null;
        paused = false;
        recordSelection();
    }

    void togglePause() {
        requireCurrent();
        paused = !paused;
        if (!paused && pendingPlay) {
            recordSelection();
        }
    }

    void setRepeat(boolean enabled) {
        repeat = enabled;
    }

    void setShuffle(boolean enabled) {
        if (shuffle == enabled) {
            return;
        }
        shuffle = enabled;
        if (shuffle && queue != null) {
            rebuildShuffle();
        } else {
            shuffled = null;
        }
    }

    void playlistChanged(Playlist playlist) {
        if (shuffle && queue == playlist) {
            rebuildShuffle();
        }
    }

    void step(boolean forward) {
        requireCurrent();
        if (single != null) {
            if (!repeat) {
                throw boundary(forward);
            }
        } else if (shuffled != null) {
            int nextIndex = shuffleIndex + (forward ? 1 : -1);
            if (nextIndex < 0 || nextIndex == shuffled.length) {
                if (!repeat) {
                    throw boundary(forward);
                }
                nextIndex = forward ? 0 : shuffled.length - 1;
            }
            shuffleIndex = nextIndex;
            current = shuffled[shuffleIndex];
        } else {
            Playlist.Entry neighbor = forward ? current.next() : current.previous();
            if (neighbor == null) {
                if (!repeat) {
                    throw boundary(forward);
                }
                neighbor = forward ? queue.first() : queue.last();
            }
            current = neighbor;
        }
        recordSelection();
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
            pendingPlay = false;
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
        pendingPlay = false;
        shuffled = null;
    }

    private void rebuildShuffle() {
        shuffled = new Playlist.Entry[queue.size()];
        int next = 0;
        if (current != null) {
            shuffled[next++] = current;
        }
        for (Playlist.Entry entry = queue.first(); entry != null; entry = entry.next()) {
            if (entry != current) {
                shuffled[next++] = entry;
            }
        }
        // Fisher–Yates. When an occurrence is already selected, keep it first.
        int start = current == null ? 0 : 1;
        for (int index = shuffled.length - 1; index > start; index--) {
            int chosen = start + (int) (Math.random() * (index - start + 1));
            Playlist.Entry entry = shuffled[index];
            shuffled[index] = shuffled[chosen];
            shuffled[chosen] = entry;
        }
        shuffleIndex = 0;
        current = shuffled[shuffleIndex];
    }

    private void recordSelection() {
        pendingPlay = paused;
        if (!paused) {
            listening.record(single == null ? current.songReference() : single);
        }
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
