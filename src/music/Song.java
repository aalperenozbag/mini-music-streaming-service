package music;

final class Song {
    private final int id;
    private String title;
    private String artist;
    private String album;
    private int durationSeconds;
    private String genre;
    private long playCount;

    Song(int id, String title, String artist, String album,
         int durationSeconds, String genre, long playCount) {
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
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.durationSeconds = durationSeconds;
        this.genre = genre;
        this.playCount = playCount;
    }

    int id() { return id; }
    String title() { return title; }
    String artist() { return artist; }
    String album() { return album; }
    int durationSeconds() { return durationSeconds; }
    String genre() { return genre; }
    long playCount() { return playCount; }

    // Playlists and history keep a reference to this song, so update it in place.
    void copyDetailsFrom(Song updated) {
        title = updated.title;
        artist = updated.artist;
        album = updated.album;
        durationSeconds = updated.durationSeconds;
        genre = updated.genre;
        playCount = updated.playCount;
    }

    void recordPlay() {
        if (playCount < Long.MAX_VALUE) {
            playCount++;
        }
    }

    private static void requireText(String value, String field) {
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
    }
}
