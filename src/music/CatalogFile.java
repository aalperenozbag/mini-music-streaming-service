package music;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class CatalogFile {
    private static final String ORIGINAL_HEADER = "MUSIC_STREAM_V1";
    private static final String HEADER = "MUSIC_STREAM_V2";

    record State(SongLibrary library, Playlists playlists, ListeningActivity listening) {
    }

    static State load(Path file, int recentCapacity) throws IOException {
        SongLibrary library = new SongLibrary();
        State state = new State(library, new Playlists(), new ListeningActivity(library, recentCapacity));
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String header = reader.readLine();
            if (!HEADER.equals(header) && !ORIGINAL_HEADER.equals(header)) {
                throw new IOException("Line 1: expected " + ORIGINAL_HEADER + " or " + HEADER + ".");
            }
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.stripLeading().startsWith("#")) {
                    continue;
                }
                try {
                    String[] fields = SongText.tokens(line);
                    if (ORIGINAL_HEADER.equals(header) && !fields[0].equals("song")) {
                        throw new IllegalArgumentException("Expected a song record.");
                    }
                    readRecord(fields, state);
                } catch (IllegalArgumentException error) {
                    throw new IOException("Line " + lineNumber + ": " + error.getMessage(), error);
                }
            }
        }
        return state;
    }

    private static void readRecord(String[] fields, State state) {
        switch (fields[0]) {
            case "song" -> {
                requireFields(fields, 8);
                state.library().add(SongText.parseSong(fields, 0));
            }
            case "playlist" -> {
                requireFields(fields, 2);
                state.playlists().create(fields[1]);
            }
            case "entry" -> {
                requireFields(fields, 3);
                Song song = state.library().get(SongText.songId(fields[2]));
                state.playlists().get(fields[1]).append(song);
            }
            case "recent" -> {
                requireFields(fields, 2);
                Song song = state.library().get(SongText.songId(fields[1]));
                state.listening().recent().record(song);
            }
            case "total" -> {
                requireFields(fields, 4);
                if (!fields[1].equals("artist") && !fields[1].equals("genre")) {
                    throw new IllegalArgumentException("Total type must be artist or genre.");
                }
                state.listening().restoreTotal(fields[1].equals("artist"), fields[2],
                        Long.parseLong(fields[3]));
            }
            default -> throw new IllegalArgumentException("Unknown record " + fields[0] + ".");
        }
    }

    private static void requireFields(String[] fields, int size) {
        if (fields.length != size) {
            throw new IllegalArgumentException("Wrong number of fields in the " + fields[0] + " record.");
        }
    }

    static void save(Path file, SongLibrary library, Playlists playlists,
                     ListeningActivity listening) throws IOException {
        Path target = file.toAbsolutePath().normalize();
        Path temporary = Files.createTempFile(target.getParent(), ".music-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary)) {
                writer.write(HEADER);
                writer.newLine();
                library.writeSongs(writer);
                playlists.write(writer);
                listening.write(writer);
            }
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
