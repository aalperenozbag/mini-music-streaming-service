final class SongText {
    private SongText() {
    }

    static String[] tokens(String line) {
        String[] fields = new String[8];
        int count = 0;
        int cursor = 0;
        while (cursor < line.length()) {
            if (Character.isWhitespace(line.charAt(cursor))) {
                cursor++;
                continue;
            }
            if (count == fields.length) {
                throw new IllegalArgumentException("Too many fields.");
            }
            if (line.charAt(cursor) != '"') {
                int start = cursor;
                while (cursor < line.length() && !Character.isWhitespace(line.charAt(cursor))) {
                    if (line.charAt(cursor) == '"') {
                        throw new IllegalArgumentException("Double quotes must enclose the whole field.");
                    }
                    cursor++;
                }
                fields[count++] = line.substring(start, cursor);
                continue;
            }
            StringBuilder value = new StringBuilder();
            cursor++;
            while (cursor < line.length() && line.charAt(cursor) != '"') {
                char character = line.charAt(cursor++);
                if (character == '\\') {
                    if (cursor == line.length()) {
                        throw new IllegalArgumentException("Incomplete escape in quoted field.");
                    }
                    character = line.charAt(cursor++);
                    if (character != '"' && character != '\\') {
                        throw new IllegalArgumentException("Only double quote and backslash can be escaped.");
                    }
                }
                value.append(character);
            }
            if (cursor == line.length()) {
                throw new IllegalArgumentException("Unclosed double quote.");
            }
            cursor++;
            if (cursor < line.length() && !Character.isWhitespace(line.charAt(cursor))) {
                throw new IllegalArgumentException("Separate fields with whitespace.");
            }
            fields[count++] = value.toString();
        }
        String[] result = new String[count];
        System.arraycopy(fields, 0, result, 0, count);
        return result;
    }

    static Song parseSong(String[] fields, long defaultPlayCount) {
        return new Song(songId(fields[1]), fields[2], fields[3], fields[4],
                positiveInt(fields[5], "Duration"), fields[6],
                fields.length == 8 ? playCount(fields[7]) : defaultPlayCount);
    }

    static int songId(String field) {
        return positiveInt(field, "Song ID");
    }

    private static int positiveInt(String field, String name) {
        int number;
        try {
            number = Integer.parseInt(field);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(name + " must be a positive 32-bit integer.");
        }
        if (number <= 0) {
            throw new IllegalArgumentException(name + " must be positive.");
        }
        return number;
    }

    private static long playCount(String field) {
        try {
            return Long.parseLong(field);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Play count must be a nonnegative 64-bit integer.");
        }
    }

    static String format(Song song) {
        return song.id() + " " + quote(song.title()) + " " + quote(song.artist()) + " "
                + quote(song.album()) + " " + song.durationSeconds() + " " + quote(song.genre())
                + " " + song.playCount();
    }

    private static String quote(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
