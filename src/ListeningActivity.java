final class ListeningActivity {
    private static final class Total {
        private long seconds;
    }

    private final RecentHistory recent;
    private final HashTable<String, Total> artists = new HashTable<>();
    private final HashTable<String, Total> genres = new HashTable<>();

    ListeningActivity(int historyCapacity) {
        recent = new RecentHistory(historyCapacity);
    }

    RecentHistory recent() {
        return recent;
    }

    long seconds(boolean byArtist, String name) {
        Total total = (byArtist ? artists : genres).get(name);
        return total == null ? 0 : total.seconds;
    }

    void record(SongLibrary.Entry entry) {
        Song song = entry.song();
        entry.recordPlay();
        recent.record(entry);
        addSeconds(artists, song.artist(), song.durationSeconds());
        addSeconds(genres, song.genre(), song.durationSeconds());
    }

    private static void addSeconds(HashTable<String, Total> totals, String name, int seconds) {
        Total total = totals.get(name);
        if (total == null) {
            total = new Total();
            totals.insert(name, total);
        }
        if (total.seconds <= Long.MAX_VALUE - seconds) {
            total.seconds += seconds;
        } else {
            total.seconds = Long.MAX_VALUE;
        }
    }
}
