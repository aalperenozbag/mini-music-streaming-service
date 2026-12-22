package music;

import java.io.BufferedWriter;
import java.io.IOException;

final class Recommendations {
    private static final int GROUP_LIMIT = 30;
    private static final int INTERMEDIATE_LIMIT = 10;
    private static final int RESULT_LIMIT = 10;

    private record GroupKey(String kind, String user, String name) {
    }

    private static final class Group {
        final GroupKey key;
        final int[] ids = new int[GROUP_LIMIT];
        int size;

        Group(GroupKey key) {
            this.key = key;
        }

        boolean add(int id) {
            for (int index = 0; index < size; index++) {
                if (ids[index] == id) {
                    return false;
                }
            }
            if (size == GROUP_LIMIT) {
                throw new IllegalArgumentException("An external playlist or history group may contain at most "
                        + GROUP_LIMIT + " distinct songs.");
            }
            ids[size++] = id;
            return true;
        }

        void remove(int id) {
            for (int index = 0; index < size; index++) {
                if (ids[index] == id) {
                    for (int shift = index; shift < size - 1; shift++) {
                        ids[shift] = ids[shift + 1];
                    }
                    size--;
                    return;
                }
            }
        }
    }

    private static final class Membership {
        final Group group;
        final Membership next;

        Membership(Group group, Membership next) {
            this.group = group;
            this.next = next;
        }
    }

    private static final class SongGroups {
        Membership first;
    }

    static final class Candidate {
        private final int id;
        private long direct;
        private long indirect;

        Candidate(int id) {
            this.id = id;
        }

        int id() {
            return id;
        }

        boolean isDirect() {
            return direct > 0;
        }

        long score() {
            return isDirect() ? direct : indirect;
        }
    }

    private final HashTable<GroupKey, Group> groups = new HashTable<>();
    // Inverted index: each song points to the other users' groups that contain it.
    private final HashTable<Integer, SongGroups> bySong = new HashTable<>();

    void add(String kind, String user, String name, int id) {
        if ((!kind.equals("other_playlist") && !kind.equals("other_history"))
                || user.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException("Invalid recommendation group.");
        }
        GroupKey key = new GroupKey(kind, user, name);
        Group group = groups.get(key);
        if (group == null) {
            group = new Group(key);
            groups.insert(key, group);
        }
        if (group.add(id)) {
            SongGroups memberships = bySong.get(id);
            if (memberships == null) {
                memberships = new SongGroups();
                bySong.insert(id, memberships);
            }
            memberships.first = new Membership(group, memberships.first);
        }
    }

    void removeSong(int id) {
        SongGroups memberships = bySong.remove(id);
        if (memberships == null) {
            return;
        }
        for (Membership member = memberships.first; member != null; member = member.next) {
            member.group.remove(id);
        }
    }

    Candidate[] recommend(PersonalHistory personal) {
        HashTable<Integer, Candidate> scores = new HashTable<>();
        for (int favorite : personal.favorites()) {
            if (favorite == 0) {
                break;
            }
            HashTable<Integer, Candidate> neighbors = neighborsOf(favorite);
            neighbors.forEachValue(neighbor -> {
                if (!personal.contains(neighbor.id)) {
                    candidate(scores, neighbor.id).direct += 2 * neighbor.direct;
                }
            });
            // Follow only the strongest first-hop links to limit the second-hop work.
            for (Candidate middle : strongest(neighbors, INTERMEDIATE_LIMIT)) {
                if (middle == null) {
                    break;
                }
                neighborsOf(middle.id).forEachValue(neighbor -> {
                    if (!personal.contains(neighbor.id)) {
                        candidate(scores, neighbor.id).indirect += Math.min(middle.direct, neighbor.direct);
                    }
                });
            }
        }
        return strongest(scores, RESULT_LIMIT);
    }

    private HashTable<Integer, Candidate> neighborsOf(int id) {
        HashTable<Integer, Candidate> neighbors = new HashTable<>();
        SongGroups memberships = bySong.get(id);
        if (memberships == null) {
            return neighbors;
        }
        for (Membership member = memberships.first; member != null; member = member.next) {
            Group group = member.group;
            for (int index = 0; index < group.size; index++) {
                int other = group.ids[index];
                if (other != id) {
                    candidate(neighbors, other).direct++;
                }
            }
        }
        return neighbors;
    }

    private static Candidate candidate(HashTable<Integer, Candidate> scores, int id) {
        Candidate existing = scores.get(id);
        if (existing == null) {
            existing = new Candidate(id);
            scores.insert(id, existing);
        }
        return existing;
    }

    // A bounded insertion-sort pass keeps only the best candidates.
    private static Candidate[] strongest(HashTable<Integer, Candidate> scores, int limit) {
        Candidate[] best = new Candidate[limit];
        scores.forEachValue(candidate -> {
            for (int index = 0; index < best.length; index++) {
                if (best[index] == null || comesBefore(candidate, best[index])) {
                    for (int shift = best.length - 1; shift > index; shift--) {
                        best[shift] = best[shift - 1];
                    }
                    best[index] = candidate;
                    break;
                }
            }
        });
        return best;
    }

    private static boolean comesBefore(Candidate first, Candidate second) {
        if (first.isDirect() != second.isDirect()) {
            return first.isDirect();
        }
        if (first.score() != second.score()) {
            return first.score() > second.score();
        }
        return first.id < second.id;
    }

    void write(BufferedWriter writer) throws IOException {
        groups.forEachValue(group -> {
            for (int index = 0; index < group.size; index++) {
                writer.write(group.key.kind() + " " + SongText.quote(group.key.user()) + " "
                        + SongText.quote(group.key.name()) + " " + group.ids[index]);
                writer.newLine();
            }
        });
    }
}
