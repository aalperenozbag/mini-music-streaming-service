# Mini Music Streaming Service

Weeks 1 and 2 of a Data Structures and Algorithms project. The command-line application manages a song catalogue, editable playlists, and simulated playback.

## Build and run

From the repository root with JDK 17 or newer:

~~~text
javac -encoding UTF-8 -d out src/*.java
java -cp out Main data/sample.txt
~~~

Omit the file argument to start with an empty catalogue. Type commands inside the application. See the [catalogue design](docs/week-1-design.md) and [playlist and playback design](docs/week-2-design.md).

## Commands

| Command | Behavior |
| --- | --- |
| add_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Adds a new song. The default play count is 0. |
| update_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Replaces the metadata for an existing song. Omit the play count to preserve it. |
| get_song ID | Displays the record in field order. |
| remove_song ID | Removes the song from the catalogue and every occurrence from all playlists. |
| load FILE | Validates the entire file, replaces the catalogue, and resets playlists and playback on success. |
| save FILE | Writes the catalogue to a UTF-8 text file and replaces the target on success. |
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
| play playlist NAME | Starts at the first entry of a playlist. |
| pause | Toggles pause and resume. |
| next / prev | Moves one entry and preserves the pause state. |
| repeat on / repeat off | Enables or disables wrapping in both directions. |

Positions start at 1. Insertion at length plus one appends. A move from position 1 to 3 changes A, B, C, D to B, C, A, D.

Playback uses the live playlist order. Moving the current entry keeps it selected. If an edit removes the current entry, playback selects the next surviving entry, or the previous one if there is no successor. An empty queue stops playback. Week 2 simulates playback in the terminal. File persistence covers songs.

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
