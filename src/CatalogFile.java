import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class CatalogFile {
    private static final String HEADER = "MUSIC_STREAM_V1";

    private CatalogFile() {
    }

    static SongLibrary load(Path file) throws IOException {
        SongLibrary loaded = new SongLibrary();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            if (!HEADER.equals(reader.readLine())) {
                throw new IOException("Line 1: expected " + HEADER + ".");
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
                    if (!fields[0].equals("song") || fields.length != 8) {
                        throw new IllegalArgumentException("Expected a song record with seven fields.");
                    }
                    loaded.add(SongText.parseSong(fields, 0));
                } catch (IllegalArgumentException error) {
                    throw new IOException("Line " + lineNumber + ": " + error.getMessage(), error);
                }
            }
        }
        return loaded;
    }

    static void save(Path file, SongLibrary library) throws IOException {
        Path target = file.toAbsolutePath().normalize();
        Path temporary = Files.createTempFile(target.getParent(), ".music-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary)) {
                writer.write(HEADER);
                writer.newLine();
                library.writeSongs(writer);
            }
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
