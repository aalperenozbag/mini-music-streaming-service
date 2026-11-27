# Mini Music Streaming Service

Week 1 of a Data Structures and Algorithms project. The command-line application manages a song catalogue and saves it as a text file.

## Build and run

From the repository root with JDK 17 or newer:

~~~text
javac -encoding UTF-8 -d out src/Main.java src/Song.java src/SongLibrary.java src/SongText.java src/CatalogFile.java
java -cp out Main data/sample.txt
~~~

Omit the file argument to start with an empty catalogue. Type commands inside the application. See the [design notes](docs/week-1-design.md) for the hash table and file format.

## Commands

| Command | Behavior |
| --- | --- |
| add_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Adds a new song. The default play count is 0. |
| update_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Replaces the metadata for an existing song. Omit the play count to preserve it. |
| get_song ID | Displays the record in field order. |
| remove_song ID | Removes the song from the catalogue. |
| load FILE | Replaces the in-memory catalogue after reading and validating the entire file. |
| save FILE | Writes the catalogue to a UTF-8 text file and replaces the target on success. |
| help | Lists the commands. |
| exit | Ends the session. End of input also exits. |

Use double quotes around names and paths containing spaces. Within a quoted field, escape a double quote with backslash plus double quote and a backslash with two backslashes. Forward slashes in Windows paths work without escaping. Commands are case-sensitive and blank lines are ignored.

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
