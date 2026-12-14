package music;

import java.util.Locale;
import java.util.function.Consumer;

final class SongIndexes {
    private final AvlSongTree titles = new AvlSongTree();
    private final AvlSongTree artists = new AvlSongTree();
    private final AvlSongTree genres = new AvlSongTree();
    private final AvlSongTree overall = new AvlSongTree();
    private final AvlSongTree genreCharts = new AvlSongTree();

    void add(Song song) {
        titles.add(textKey(song.title(), song), song);
        artists.add(textKey(song.artist(), song), song);
        genres.add(textKey(song.genre(), song), song);
        addRank(song);
    }

    void remove(Song song) {
        titles.remove(textKey(song.title(), song));
        artists.remove(textKey(song.artist(), song));
        genres.remove(textKey(song.genre(), song));
        removeRank(song);
    }

    void addRank(Song song) {
        overall.add(rankKey("", song), song);
        genreCharts.add(rankKey(normalize(song.genre()), song), song);
    }

    void removeRank(Song song) {
        overall.remove(rankKey("", song));
        genreCharts.remove(rankKey(normalize(song.genre()), song));
    }

    int search(String field, String value, Consumer<Song> print) {
        AvlSongTree tree = switch (field) {
            case "title" -> titles;
            case "artist" -> artists;
            case "genre" -> genres;
            default -> throw new IllegalArgumentException("Search by title, artist, or genre.");
        };
        return tree.show(normalize(value), false, Integer.MAX_VALUE, print);
    }

    int autocomplete(String prefix, Consumer<Song> print) {
        return titles.show(normalize(prefix), true, Integer.MAX_VALUE, print);
    }

    int top(String genre, Consumer<Song> print) {
        if (genre == null) {
            return overall.show("", false, 10, print);
        }
        return genreCharts.show(normalize(genre), false, 10, print);
    }

    private static AvlSongTree.Key textKey(String group, Song song) {
        return new AvlSongTree.Key(normalize(group), 0, song.id());
    }

    private static AvlSongTree.Key rankKey(String group, Song song) {
        return new AvlSongTree.Key(group, song.playCount(), song.id());
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT);
    }
}
