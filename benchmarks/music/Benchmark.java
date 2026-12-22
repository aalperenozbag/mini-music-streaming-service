package music;

import java.util.Locale;

public final class Benchmark {
    private static final int WARMUP = 3;
    private static final int ROUNDS = 5;
    private static final int QUERIES = 10000;
    private static long checksum;

    public static void main(String[] args) {
        System.out.println("songs,operation,repetitions,matches,median_ns_per_operation");
        for (int size : new int[]{1000, 10000, 100000}) {
            run(size);
        }
        System.err.println("Checksum: " + checksum);
    }

    private static void run(int size) {
        SongLibrary library = new SongLibrary();
        Playlist playlist = new Playlist();
        for (int id = 1; id <= size; id++) {
            String title = id <= 20 ? "Prefix " + id : "Song " + id;
            Song song = new Song(id, title, "Artist " + (id % 100),
                    "Album", 180, "Genre " + (id % 10), id % 50);
            library.add(song);
            playlist.append(song);
        }

        Song[] targets = new Song[QUERIES];
        for (int index = 0; index < QUERIES; index++) {
            int id = (int) ((8191L * index + 17) % size) + 1;
            targets[index] = library.get(id);
        }
        SongIndexes indexes = library.indexes();
        ListeningActivity activity = new ListeningActivity(library, 20);
        Player player = new Player(activity);
        player.setRepeat(true);
        player.play(playlist);
        player.togglePause();
        RecentHistory recent = new RecentHistory(20);

        measure(size, "id_lookup", QUERIES, 0, () -> {
            for (Song target : targets) {
                checksum += library.get(target.id()).id();
            }
        });
        measure(size, "middle_insert_remove_pair", 200, 0, () -> {
            for (int index = 0; index < 200; index++) {
                int middle = playlist.size() / 2;
                playlist.insert(targets[index], middle);
                playlist.unlink(playlist.entryAt(middle));
            }
        });
        measure(size, "next_previous_paused_pair", QUERIES, 0, () -> {
            for (int index = 0; index < QUERIES; index++) {
                player.step(true);
                player.step(false);
                checksum += player.currentSong().id();
            }
        });
        measure(size, "recent_record", QUERIES, 0, () -> {
            for (Song target : targets) {
                recent.record(target);
            }
        });
        measure(size, "recent_contains", QUERIES, 0, () -> {
            for (Song target : targets) {
                if (recent.contains(target.id())) {
                    checksum++;
                }
            }
        });
        int matches = indexes.autocomplete("prefix ", song -> {});
        measure(size, "autocomplete", 1000, matches, () -> {
            for (int index = 0; index < 1000; index++) {
                checksum += indexes.autocomplete("prefix ", song -> checksum += song.id());
            }
        });
        measure(size, "top_overall", 1000, 10, () -> {
            for (int index = 0; index < 1000; index++) {
                checksum += indexes.top(null, song -> checksum += song.id());
            }
        });
        measure(size, "top_genre", 1000, 10, () -> {
            for (int index = 0; index < 1000; index++) {
                checksum += indexes.top("Genre 0", song -> checksum += song.id());
            }
        });
        measure(size, "play_count_update", QUERIES, 0, () -> {
            for (Song target : targets) {
                library.recordPlay(target);
            }
        });
        player.togglePause();
        measure(size, "next_previous_playing_pair", QUERIES, 0, () -> {
            for (int index = 0; index < QUERIES; index++) {
                player.step(true);
                player.step(false);
                checksum += player.currentSong().id();
            }
        });
        measureRecommendations(size);
    }

    private static void measureRecommendations(int size) {
        Recommendations recommendations = new Recommendations();
        for (int start = 1; start <= size; start += 5) {
            String user = "listener " + start;
            for (int id = start; id < start + 5 && id <= size; id++) {
                recommendations.add("other_playlist", user, "Mix", id);
            }
            if (start > 1) {
                recommendations.add("other_history", user, "Session", start - 1);
                recommendations.add("other_history", user, "Session", start);
                recommendations.add("other_history", user, "Session", start + 1);
            }
        }
        PersonalHistory personal = new PersonalHistory();
        personal.record(1);
        personal.record(size / 2);
        personal.record(size);
        int matches = 0;
        for (Recommendations.Candidate candidate : recommendations.recommend(personal)) {
            if (candidate != null) {
                matches++;
            }
        }
        measure(size, "recommend", 1000, matches, () -> {
            for (int index = 0; index < 1000; index++) {
                for (Recommendations.Candidate candidate : recommendations.recommend(personal)) {
                    if (candidate != null) {
                        checksum += candidate.id() + candidate.score();
                    }
                }
            }
        });
    }

    private static void measure(int size, String name, int repetitions,
                                int matches, Runnable operation) {
        for (int index = 0; index < WARMUP; index++) {
            operation.run();
        }
        long[] times = new long[ROUNDS];
        for (int index = 0; index < ROUNDS; index++) {
            long start = System.nanoTime();
            operation.run();
            times[index] = System.nanoTime() - start;
        }
        // Insertion sort, as covered in Lecture 3, to find the median.
        for (int index = 1; index < times.length; index++) {
            long value = times[index];
            int previous = index - 1;
            while (previous >= 0 && times[previous] > value) {
                times[previous + 1] = times[previous];
                previous--;
            }
            times[previous + 1] = value;
        }
        System.out.printf(Locale.ROOT, "%d,%s,%d,%d,%.1f%n", size, name,
                repetitions, matches, (double) times[ROUNDS / 2] / repetitions);
    }
}
