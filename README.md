# Mini Music Streaming Service

Weeks 1 through 3 of a Data Structures and Algorithms project. The command-line application manages a song catalogue, editable playlists, simulated playback, and listening activity.

## Build and run

From the repository root with JDK 17 or newer:

~~~text
javac -encoding UTF-8 -d out src/*.java
java -cp out Main data/sample.txt
~~~

Omit the file argument to start with an empty catalogue. Type commands inside the application. See the [catalogue design](docs/week-1-design.md), [playlist and playback design](docs/week-2-design.md), and [shuffle and listening activity design](docs/week-3-design.md).

## Where to start in the code

1. Follow `add_song` in `Main.java`. It reads the command and calls `SongLibrary.add`, which stores the song in `HashTable` under its ID.
2. Follow `add_to_playlist` into `Playlist.java`. Each new playlist node points to a song and to its two neighbors. Draw a list of three nodes and trace what changes when the middle one is removed.
3. Follow `next` into `Player.java`. In normal order, the player follows the next link. With shuffle on, it advances one position in an array of playlist nodes. `ListeningActivity` updates the count, recent history, and time totals when a play is recorded.

## Commands

| Command | Behavior |
| --- | --- |
| add_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Adds a new song. The default play count is 0. |
| update_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Replaces the metadata for an existing song. Omit the play count to preserve it. |
| get_song ID | Displays the record in field order. |
| remove_song ID | Removes the song from the catalogue, recent history, and every playlist. |
| load FILE | Validates the file, replaces the catalogue, and resets playlists, playback, and listening activity on success. |
| save FILE | Writes the catalogue, including song play counts, to a UTF-8 text file. |
| help | Lists the commands. |
| exit | Ends the session. End of input also exits. |

Use double quotes around names and paths containing spaces. Within a quoted field, escape a double quote with backslash plus double quote and a backslash with two backslashes. Forward slashes in Windows paths work without escaping. Commands are case-sensitive and blank lines are ignored.

### Playlists and playback

| Command | Behavior |
| --- | --- |
| create_playlist NAME | Creates an empty playlist with a unique, case-sensitive name. |
| show_playlist NAME | Displays entries in their current order with positions and song IDs. |
| add_to_playlist NAME SONG_ID [POSITION] | Appends or inserts one occurrence of a catalogue song. |
| remove_from_playlist NAME POSITION | Removes the entry at the given position. |
| move_in_playlist NAME FROM TO | Moves an entry to its final position. |
| merge_playlists DESTINATION SOURCE | Copies all source entries to the end of the destination in order. |
| deduplicate_playlist NAME | Keeps the first occurrence of each song ID. |
| play song ID | Starts a single song. |
| play playlist NAME | Starts at the first entry in the selected playback order. |
| pause | Toggles pause and resume. |
| next / prev | Moves one entry and preserves the pause state. |
| repeat on / repeat off | Enables or disables wrapping in both directions. |
| shuffle on / shuffle off | Enables a shuffled playlist order or returns to the original order with the same entry selected. |

Positions start at 1. Insertion at length plus one appends. A move from position 1 to 3 changes A, B, C, D to B, C, A, D.

Moving the current entry keeps it selected. If an edit removes it, playback takes the next surviving entry in original playlist order, or the previous one if there is no successor. An empty queue stops playback. Editing the active playlist in shuffle mode starts a fresh pass from the selected entry. Repeat wraps around the current pass.

### Listening activity

| Command | Behavior |
| --- | --- |
| recent | Lists distinct recently played songs, newest first. |
| recent SONG_ID | Checks if the ID is in recent history. |
| listening_time artist NAME | Shows the total seconds credited to the exact artist name. |
| listening_time genre NAME | Shows the total seconds credited to the exact genre name. |

History keeps up to 20 songs by default. To set a different positive limit at startup, run:

~~~text
java -cp out Main --recent-capacity 2 data/sample.txt
~~~

The simulator records one play and credits the full song duration on play, next, or prev while playing. Moving while paused records only the final selection when playback resumes. Resuming an already counted song, changing modes, and edits to the playlist do not add time.

With capacity 2 and the sample data, try:

~~~text
play song 101
play song 102
play song 101
play song 103
recent
recent 102
get_song 101
listening_time artist "Ada Rivers"
listening_time genre Ambient
~~~

History shows 103 and 101 in that order, and 102 has been evicted. Song 101 has nine total plays, including seven already in the file. Ada Rivers and Ambient each have 428 seconds in the current session.

## Playlist walkthrough

Start with the sample catalogue and enter these commands:

~~~text
create_playlist "Evening Mix"
create_playlist Extras
add_to_playlist "Evening Mix" 101
add_to_playlist "Evening Mix" 103
add_to_playlist "Evening Mix" 102 2
move_in_playlist "Evening Mix" 1 3
add_to_playlist Extras 102
add_to_playlist Extras 103
merge_playlists "Evening Mix" Extras
deduplicate_playlist "Evening Mix"
show_playlist "Evening Mix"
play playlist "Evening Mix"
next
pause
prev
pause
remove_song 102
show_playlist Extras
next
repeat on
next
prev
exit
~~~

The first listing shows 102, 103, 101. Playback starts at 102. After removal, the current entry becomes 103 and Extras shows only 103. The next three navigation commands play 101, 103, and 101 in that order.

## Save and reload walkthrough

Start with the sample file using the run command above and enter:

~~~text
get_song 101
add_song 104 "Evening Train" "Ada Rivers" "Night Lines" 195 Ambient
update_song 104 "Evening Train Live" "Ada Rivers" "Night Lines" 205 Ambient 3
add_song 104 "Another Song" Artist Album 200 Rock
update_song 104 Broken Artist Album -5 Ambient
get_song 104
remove_song 102
save data/local-round-trip.txt
exit
~~~

The duplicate ID and negative duration produce readable errors. The lookup for 104 still shows the updated title, duration 205, and play count 3. The saved catalogue contains three songs.

Restart with java -cp out Main data/local-round-trip.txt. The lookup get_song 104 returns the same record, get_song 102 reports a missing ID, and get_song 103 still shows the original UTF-8 metadata.
