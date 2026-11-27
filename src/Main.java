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
    private static final String HELP = String.join(System.lineSeparator(),
            ADD, UPDATE, "get_song ID", "remove_song ID", "load FILE", "save FILE", "help", "exit");

    private SongLibrary library = new SongLibrary();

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
                OUTPUT.println("Removed song " + id + ".");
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
        OUTPUT.println("Loaded " + library.size() + " song(s).");
    }

    private static void requireLength(String[] fields, int min, int max, String usage) {
        if (fields.length < min || fields.length > max) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }
}
