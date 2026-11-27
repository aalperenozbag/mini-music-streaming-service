record Song(int id, String title, String artist, String album,
            int durationSeconds, String genre, long playCount) {
    Song {
        if (id <= 0) {
            throw new IllegalArgumentException("Song ID must be positive.");
        }
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }
        if (playCount < 0) {
            throw new IllegalArgumentException("Play count must be nonnegative.");
        }
        requireText(title, "Title");
        requireText(artist, "Artist");
        requireText(album, "Album");
        requireText(genre, "Genre");
    }

    private static void requireText(String value, String field) {
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
    }
}
