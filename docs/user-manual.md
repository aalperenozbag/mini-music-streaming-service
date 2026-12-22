# User Manual

## Start the program

Install JDK 17 or newer. In NetBeans, choose File → Open Project and select the directory containing build.xml and nbproject. Run the project using F6 or the Run action. The supplied run target loads data/sample.txt.

From a terminal in the project directory with Ant available:

~~~text
ant jar
java -jar dist/MiniMusic.jar data/sample.txt
~~~

Use `java -jar dist/MiniMusic.jar` to start with an empty catalogue. To set the recent-history limit to two entries, run `java -jar dist/MiniMusic.jar --recent-capacity 2 data/sample.txt`. The default limit is 20.

## Commands

Enter commands one per line. Put double quotes around names, search terms or paths containing spaces. In quoted fields, a backslash and a double quote can be escaped with a backslash. Playlist positions start at 1. Command names are case-sensitive.

| Command | Description |
| --- | --- |
| add_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Add a unique song. Play count defaults to zero. |
| update_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Replace metadata. Omitting play count preserves it. |
| get_song ID | Display one song. |
| remove_song ID | Delete the song and all playlist occurrences and its recent-history entry. |
| create_playlist NAME | Create a named empty playlist. |
| show_playlist NAME | Print entries in original playlist order. |
| add_to_playlist NAME ID [POSITION] | Append or insert a song occurrence. |
| remove_from_playlist NAME POSITION | Remove one occurrence. |
| move_in_playlist NAME FROM TO | Move one occurrence to its final position. |
| merge_playlists DESTINATION SOURCE | Append copies of source entries to the destination. |
| deduplicate_playlist NAME | Keep the first occurrence of each song ID. |
| play song ID / play playlist NAME | Start a single song or playlist. |
| pause | Toggle pause and resume. |
| next / prev | Move to the next or previous entry. |
| repeat on / repeat off | Enable or disable wrapping at queue boundaries. |
| shuffle on / shuffle off | Enable shuffle or restore the original order. |
| recent [ID] | List distinct recently played songs or test membership by ID. |
| listening_time artist NAME | Show total listening seconds for the exact artist name. |
| listening_time genre NAME | Show total listening seconds for the exact genre name. |
| search title TEXT / search artist TEXT / search genre TEXT | Search for exact field matches, ignoring case. |
| autocomplete PREFIX | List titles starting with the prefix in alphabetical order, ignoring case. |
| top_songs [GENRE] | Show at most ten songs overall or in the requested genre. Ties favor the lower ID. |
| recommend | Suggest up to ten songs the current user has not played. |
| save FILE / load FILE | Save or reload session data. |
| help / exit | Display commands or close the program. |

Song IDs and durations must be positive. Play counts must be nonnegative. Playlist names must be unique and nonempty. The same song may appear several times in a playlist.

Playback is simulated. Each unpaused play, next or previous credits the song's full duration and increments its count. Navigation while paused defers the play event to resume. Repeat wraps the queue. Shuffle retains the current occurrence when changing back to the original order. Removing the playing entry selects the next surviving original entry or the previous one.

## Sample session

Load data/sample.txt, then type or paste the commands in [data/test-commands.txt](../data/test-commands.txt). In the example:

- The Demo playlist is created with song IDs 101 and 103. Playback starts at 101 and advances to 103.
- Recent history lists 103 before 101. Hip-Hop/Rap listening time is 153 seconds. The play counts of 101 and 103 increase to 99 and 100.
- Searching for Mabel Matiz finds six songs. The prefixes Um and Çok find songs 103 and 105 respectively. Both chart commands return ten results, led by song 102.
- The saved file contains both playlist entries and listening activity. Reload restores the same playlist and history.
- The final invalid operations produce error messages. The playlist can still be printed afterward.

From a terminal, the same sample can run without typing every command:

~~~text
java -jar dist/MiniMusic.jar data/sample.txt < data/test-commands.txt
~~~

This redirection syntax works in Command Prompt and common Unix shells. In PowerShell use `Get-Content -Encoding UTF8 data/test-commands.txt | java -jar dist/MiniMusic.jar data/sample.txt` with UTF-8 pipeline encoding.

## File format

Files are UTF-8 text. The application reads MUSIC_STREAM_V1 song files and MUSIC_STREAM_V2 session files. It saves MUSIC_STREAM_V3 sessions, whose records appear in this order:

~~~text
MUSIC_STREAM_V3
song 101 "Kayıp Kalp" "BLOK3" "KAYIP PERSONA" 153 "Hip-Hop/Rap" 99
playlist "Demo"
entry "Demo" 101
recent 101
heard 101 1
total artist "BLOK3" 153
total genre "Hip-Hop/Rap" 153
~~~

The song fields are ID, title, artist, album, duration in seconds, genre and play count. Each entry references a previously defined playlist and song. Recent records are written from oldest to newest. The heard record stores a song ID and its personal play count. After reloading, the player starts stopped and the configured recent-history limit is applied. When loading an older V2 file, retained recent songs are treated as personally heard once because earlier personal counts are unavailable.

Save writes a replacement file. Use a path in an existing writable directory. If loading a malformed or missing file fails during the session, the existing state stays available.

## Recommendations

Start with data/sample.txt and run the commands in [data/recommendation-test-commands.txt](../data/recommendation-test-commands.txt). The recommendation command initially asks you to play a song. After playing song 101, song 102 is the strongest direct recommendation with score 6. Songs 114 and 115 have an indirect score of 1. Playing song 102 makes it ineligible for future suggestions, including after leaving recent history or reloading the saved session.

The favorite songs are the three songs played most frequently by the current user. The file's overall chart play counts are independent of these personal counts. Direct suggestions precede indirect suggestions. Within each type, larger scores come first and equal scores use ascending IDs.

The sample file includes fictional external groups. For custom data, add records after the relevant songs in a V3 file, for example:

~~~text
other_playlist "listener-1" "Rap Mix" 101
other_playlist "listener-1" "Rap Mix" 102
other_history "listener-2" "Evening" 102
other_history "listener-2" "Evening" 114
~~~

Each line specifies a kind, a user name, a playlist or history-session name, and a catalogue song ID. Each distinct song contributes once per group. A group supports up to 30 distinct songs. Long histories can be divided into multiple sessions. Missing song IDs and oversized groups produce a readable load error. These records are saved with the session.

## Run the performance measurements

Run `ant benchmark` in the project directory. It creates reproducible song datasets in memory with 1,000, 10,000 and 100,000 entries and prints timed results. The [design report](design-report.md) and [performance measurements](performance.md) explain the data structures and recorded results.
