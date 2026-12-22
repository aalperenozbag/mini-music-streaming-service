package music;

import java.io.BufferedWriter;
import java.io.IOException;

final class PersonalHistory {
    static final int FAVORITE_LIMIT = 3;

    private static final class PlayCount {
        final int id;
        long count;

        PlayCount(int id, long count) {
            this.id = id;
            this.count = count;
        }
    }

    private final HashTable<Integer, PlayCount> played = new HashTable<>();

    void record(int id) {
        PlayCount entry = played.get(id);
        if (entry == null) {
            played.insert(id, new PlayCount(id, 1));
        } else if (entry.count < Long.MAX_VALUE) {
            entry.count++;
        }
    }

    boolean contains(int id) {
        return played.get(id) != null;
    }

    boolean isEmpty() {
        return played.size() == 0;
    }

    void remove(int id) {
        played.remove(id);
    }

    void restore(int id, long count) {
        if (count < 1 || contains(id)) {
            throw new IllegalArgumentException("Invalid or duplicate personal play count.");
        }
        played.insert(id, new PlayCount(id, count));
    }

    int[] favorites() {
        PlayCount[] best = new PlayCount[FAVORITE_LIMIT];
        played.forEachValue(candidate -> {
            for (int index = 0; index < best.length; index++) {
                PlayCount current = best[index];
                if (current == null || candidate.count > current.count
                        || (candidate.count == current.count && candidate.id < current.id)) {
                    for (int shift = best.length - 1; shift > index; shift--) {
                        best[shift] = best[shift - 1];
                    }
                    best[index] = candidate;
                    break;
                }
            }
        });
        int[] ids = new int[best.length];
        for (int index = 0; index < best.length && best[index] != null; index++) {
            ids[index] = best[index].id;
        }
        return ids;
    }

    void write(BufferedWriter writer) throws IOException {
        played.forEachValue(entry -> {
            writer.write("heard " + entry.id + " " + entry.count);
            writer.newLine();
        });
    }
}
