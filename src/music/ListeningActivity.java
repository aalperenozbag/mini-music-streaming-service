package music;

import java.io.BufferedWriter;
import java.io.IOException;

final class ListeningActivity {
    private static final class Total {
        private final String name;
        private long seconds;

        Total(String name, long seconds) {
            this.name = name;
            this.seconds = seconds;
        }
    }

    private final RecentHistory recent;
    private final PersonalHistory personal = new PersonalHistory();
    private final SongLibrary library;
    private final HashTable<String, Total> artists = new HashTable<>();
    private final HashTable<String, Total> genres = new HashTable<>();

    ListeningActivity(SongLibrary library, int historyCapacity) {
        this.library = library;
        recent = new RecentHistory(historyCapacity);
    }

    RecentHistory recent() {
        return recent;
    }

    PersonalHistory personal() {
        return personal;
    }

    long seconds(boolean byArtist, String name) {
        Total total = (byArtist ? artists : genres).get(name);
        return total == null ? 0 : total.seconds;
    }

    void record(Song song) {
        library.recordPlay(song);
        recent.record(song);
        personal.record(song.id());
        addSeconds(artists, song.artist(), song.durationSeconds());
        addSeconds(genres, song.genre(), song.durationSeconds());
    }

    void restoreTotal(boolean byArtist, String name, long seconds) {
        HashTable<String, Total> totals = byArtist ? artists : genres;
        if (name.isBlank() || seconds < 0 || totals.get(name) != null) {
            throw new IllegalArgumentException("Invalid or duplicate listening total.");
        }
        totals.insert(name, new Total(name, seconds));
    }

    void write(BufferedWriter writer) throws IOException {
        recent.write(writer);
        personal.write(writer);
        writeTotals(writer, "artist", artists);
        writeTotals(writer, "genre", genres);
    }

    private static void writeTotals(BufferedWriter writer, String kind,
                                    HashTable<String, Total> totals) throws IOException {
        totals.forEachValue(total -> {
            writer.write("total " + kind + " " + SongText.quote(total.name) + " " + total.seconds);
            writer.newLine();
        });
    }

    private static void addSeconds(HashTable<String, Total> totals, String name, int seconds) {
        Total total = totals.get(name);
        if (total == null) {
            total = new Total(name, 0);
            totals.insert(name, total);
        }
        if (total.seconds <= Long.MAX_VALUE - seconds) {
            total.seconds += seconds;
        } else {
            total.seconds = Long.MAX_VALUE;
        }
    }
}
