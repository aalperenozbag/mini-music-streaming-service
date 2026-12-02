import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class Main {
    private static final PrintStream OUTPUT = System.console() == null
            ? new PrintStream(System.out, true, StandardCharsets.UTF_8)
            : System.out;
    private static final String ADD = "add_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT]";
    private static final String UPDATE = "update_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT]";
    private static final String ADD_ENTRY = "add_to_playlist NAME SONG_ID [POSITION]";
    private static final String REMOVE_ENTRY = "remove_from_playlist NAME POSITION";
    private static final String MOVE_ENTRY = "move_in_playlist NAME FROM TO";
    private static final String MERGE = "merge_playlists DESTINATION SOURCE";
    private static final String DEDUPLICATE = "deduplicate_playlist NAME";
    private static final String PLAY = "play song ID | play playlist NAME";
    private static final String REPEAT = "repeat on|off";
    private static final String HELP = String.join(System.lineSeparator(),
            ADD, UPDATE, "get_song ID", "remove_song ID",
            "create_playlist NAME", "show_playlist NAME", ADD_ENTRY, REMOVE_ENTRY,
            MOVE_ENTRY, MERGE, DEDUPLICATE, PLAY, "pause", "next", "prev", REPEAT,
            "load FILE", "save FILE", "help", "exit");

    private SongLibrary library = new SongLibrary();
    private Playlists playlists = new Playlists();
    private Player player = new Player();

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Usage: java -cp out Main [FILE]");
            System.exit(2);
        }

        Main cli = new Main();
        if (args.length == 1) {
            try {
                cli.load(args[0]);
            } catch (IOException | IllegalArgumentException error) {
                System.err.println("Error: " + error.getMessage());
                System.exit(1);
            }
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in, System.console() == null
                        ? StandardCharsets.UTF_8 : System.console().charset()))) {
            cli.run(reader);
        } catch (IOException error) {
            System.err.println("Error reading commands: " + error.getMessage());
            System.exit(1);
        }
    }

    private void run(BufferedReader reader) throws IOException {
        OUTPUT.println("Mini Music Streaming Service. Type help for commands.");
        while (true) {
            if (System.console() != null) {
                OUTPUT.print("music> ");
                OUTPUT.flush();
            }
            String line = reader.readLine();
            if (line == null) {
                return;
            }
            try {
                String[] fields = SongText.tokens(line);
                if (fields.length > 0 && !execute(fields)) {
                    return;
                }
            } catch (IOException | IllegalArgumentException error) {
                OUTPUT.println("Error: " + error.getMessage());
            }
        }
    }

    private boolean execute(String[] fields) throws IOException {
        switch (fields[0]) {
            case "add_song" -> {
                requireLength(fields, 7, 8, ADD);
                Song song = SongText.parseSong(fields, 0);
                library.add(song);
                OUTPUT.println("Added song " + song.id() + ".");
            }
            case "update_song" -> {
                requireLength(fields, 7, 8, UPDATE);
                Song previous = library.get(SongText.songId(fields[1]));
                Song song = SongText.parseSong(fields, previous.playCount());
                library.update(song);
                OUTPUT.println("Updated song " + song.id() + ".");
            }
            case "get_song" -> {
                requireLength(fields, 2, 2, "get_song ID");
                OUTPUT.println(SongText.format(library.get(SongText.songId(fields[1]))));
            }
            case "remove_song" -> {
                requireLength(fields, 2, 2, "remove_song ID");
                int id = SongText.songId(fields[1]);
                library.remove(id);
                playlists.removeSong(id, player);
                OUTPUT.println("Removed song " + id + ".");
            }
            case "create_playlist" -> {
                requireLength(fields, 2, 2, "create_playlist NAME");
                playlists.create(fields[1]);
                OUTPUT.println("Created playlist " + SongText.quote(fields[1]) + ".");
            }
            case "show_playlist" -> {
                requireLength(fields, 2, 2, "show_playlist NAME");
                showPlaylist(playlists.get(fields[1]));
            }
            case "add_to_playlist" -> {
                requireLength(fields, 3, 4, ADD_ENTRY);
                Playlist playlist = playlists.get(fields[1]);
                SongLibrary.Entry song = library.reference(SongText.songId(fields[2]));
                if (fields.length == 3) {
                    playlist.append(song);
                } else {
                    playlist.insert(song, SongText.positiveInt(fields[3], "Position"));
                }
                OUTPUT.println("Added song " + song.song().id() + " to " + SongText.quote(fields[1]) + ".");
            }
            case "remove_from_playlist" -> {
                requireLength(fields, 3, 3, REMOVE_ENTRY);
                Playlist playlist = playlists.get(fields[1]);
                int position = SongText.positiveInt(fields[2], "Position");
                player.removeEntry(playlist, playlist.entryAt(position));
                OUTPUT.println("Removed entry at position " + position + ".");
            }
            case "move_in_playlist" -> {
                requireLength(fields, 4, 4, MOVE_ENTRY);
                Playlist playlist = playlists.get(fields[1]);
                int from = SongText.positiveInt(fields[2], "Source position");
                int to = SongText.positiveInt(fields[3], "Destination position");
                playlist.move(from, to);
                OUTPUT.println("Moved entry from position " + from + " to " + to + ".");
            }
            case "merge_playlists" -> {
                requireLength(fields, 3, 3, MERGE);
                int count = playlists.get(fields[1]).appendFrom(playlists.get(fields[2]));
                OUTPUT.println("Appended " + count + " playlist entries.");
            }
            case "deduplicate_playlist" -> {
                requireLength(fields, 2, 2, DEDUPLICATE);
                int count = playlists.deduplicate(fields[1], player);
                OUTPUT.println("Removed " + count + " duplicate entries.");
            }
            case "play" -> {
                requireLength(fields, 3, 3, PLAY);
                switch (fields[1]) {
                    case "song" -> player.play(library.reference(SongText.songId(fields[2])));
                    case "playlist" -> player.play(playlists.get(fields[2]));
                    default -> throw new IllegalArgumentException("Usage: " + PLAY);
                }
                showPlayback();
            }
            case "pause" -> {
                requireLength(fields, 1, 1, "pause");
                player.togglePause();
                showPlayback();
            }
            case "next", "prev" -> {
                requireLength(fields, 1, 1, fields[0]);
                player.step(fields[0].equals("next"));
                showPlayback();
            }
            case "repeat" -> {
                requireLength(fields, 2, 2, REPEAT);
                if (!fields[1].equals("on") && !fields[1].equals("off")) {
                    throw new IllegalArgumentException("Usage: " + REPEAT);
                }
                player.setRepeat(fields[1].equals("on"));
                OUTPUT.println("Repeat " + fields[1] + ".");
            }
            case "load" -> {
                requireLength(fields, 2, 2, "load FILE");
                load(fields[1]);
            }
            case "save" -> {
                requireLength(fields, 2, 2, "save FILE");
                CatalogFile.save(Path.of(fields[1]), library);
                OUTPUT.println("Saved " + library.size() + " song(s).");
            }
            case "help" -> {
                requireLength(fields, 1, 1, "help");
                OUTPUT.println(HELP);
            }
            case "exit" -> {
                requireLength(fields, 1, 1, "exit");
                return false;
            }
            default -> throw new IllegalArgumentException("Unknown command. Type help for commands.");
        }
        return true;
    }

    private void load(String filename) throws IOException {
        library = CatalogFile.load(Path.of(filename));
        playlists = new Playlists();
        player = new Player();
        OUTPUT.println("Loaded " + library.size() + " song(s).");
    }

    private static void showPlaylist(Playlist playlist) {
        if (playlist.first() == null) {
            OUTPUT.println("Playlist is empty.");
            return;
        }
        int position = 1;
        for (Playlist.Entry entry = playlist.first(); entry != null; entry = entry.next()) {
            OUTPUT.println(position++ + ". " + playbackLabel(entry.song()));
        }
    }

    private void showPlayback() {
        String status = player.isPaused() ? "Paused: " : "Playing: ";
        OUTPUT.println(status + playbackLabel(player.currentSong()));
    }

    private static String playbackLabel(Song song) {
        return song.id() + " " + SongText.quote(song.title()) + " by " + SongText.quote(song.artist());
    }

    private static void requireLength(String[] fields, int min, int max, String usage) {
        if (fields.length < min || fields.length > max) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }
}
