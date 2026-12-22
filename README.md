# Mini Music Streaming Service

A Java command-line project for a Data Structures and Algorithms course. It simulates a music catalogue, playlists, playback, search, listening history, charts and personalized recommendations. The main data structures are implemented from scratch.

## Getting started

Requires JDK 17 or newer.

1. Download or clone the repository and extract the ZIP if needed.
2. In NetBeans, select **File → Open Project**.
3. Select the **mini-music-streaming-service** folder containing **build.xml** and **nbproject**.
4. Right-click the project and select **Run**, or press **F6** with the project selected. Enter commands in the Output panel.

The main class is `music.Main`. NetBeans loads `data/sample.txt` automatically. With Ant installed, the program can also be built and run from a terminal:

~~~text
ant jar
java -jar dist/MiniMusic.jar data/sample.txt
~~~

## Commands

| Command | Description |
| --- | --- |
| add_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Add a song. |
| update_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Update a song's metadata. |
| get_song ID / remove_song ID | Find a song or remove it from the catalogue, playlists and recent history. |
| create_playlist NAME / show_playlist NAME | Create a playlist or display its contents. |
| add_to_playlist NAME ID [POSITION] | Append or insert an occurrence. |
| remove_from_playlist NAME POSITION | Remove an entry at a specified position. |
| move_in_playlist NAME FROM TO | Move an entry to its final position. |
| merge_playlists DESTINATION SOURCE | Append the source entries to the destination. |
| deduplicate_playlist NAME | Keep the first occurrence of each song. |
| play song ID / play playlist NAME | Start a song or playlist. |
| pause / next / prev | Toggle pause or move to the neighboring entry. |
| repeat on / repeat off | Enable or disable queue wrapping. |
| shuffle on / shuffle off | Switch between shuffled and original order. |
| recent [ID] | Show recently played songs or check a song ID. |
| listening_time artist NAME / listening_time genre NAME | Show total listening seconds for an exact name. |
| search title TEXT / search artist TEXT / search genre TEXT | Find songs matching an exact field, ignoring case. |
| autocomplete PREFIX | Show titles starting with the prefix in alphabetical order. |
| top_songs [GENRE] | Show up to ten songs overall or within a genre. |
| recommend | Suggest up to ten unheard songs using other users' playlists and listening sessions. |
| save FILE / load FILE | Save or reload the session. |
| help / exit | Display commands or exit. |

Quote names with spaces. Playlist positions start at 1. Search, autocomplete and genre chart matching ignore case. Ranking ties favor the lower song ID. The recent-history capacity defaults to 20 and can be set with the startup option `--recent-capacity N`. A simulated play credits the song's full duration.

## Sample session

The example catalogue contains all 100 tracks from the Apple Music Top 100: Türkiye chart snapshot dated December 22, 2026. Track metadata and simulated starting play counts are described in [Sample data sources](docs/sample-data-sources.md).

~~~text
create_playlist Demo
add_to_playlist Demo 101
add_to_playlist Demo 103
play playlist Demo
next
recent
search artist "Mabel Matiz"
autocomplete Um
top_songs
listening_time genre Hip-Hop/Rap
save data/local-session.txt
load data/local-session.txt
show_playlist Demo
recent
exit
~~~

Songs 101 and 103 each play once. Recent history lists 103 first, followed by 101. Hip-Hop/Rap listening time increases by 153 seconds. Searching for Mabel Matiz returns six tracks in the sample catalogue.

## Recommendation bonus

Start a fresh session with the sample file and enter:

~~~text
play song 101
recommend
play song 102
recommend
~~~

The first recommendation is song 102, Sebebi Yar, because three external playlist or history groups link it to song 101. Songs 114 and 115 appear through a second song and receive indirect scores. After song 102 plays, it is excluded from subsequent suggestions.

The sample contains synthetic other-user playlists and listening sessions covering the entire catalogue. See the [design report](docs/design-report.md) for the scoring and search limits.

## Source code overview

| Class | Responsibility |
| --- | --- |
| Main | Reads commands and connects the application components. |
| Song | Stores song metadata and its play count. |
| SongText | Parses commands and formats music records. |
| SongLibrary | Manages songs by ID and synchronizes the indexes. |
| HashTable | Implements separate chaining and resizing. |
| Playlist | Implements a doubly linked list of song occurrences. |
| Playlists | Manages named playlists, deduplication and removal across lists. |
| Player | Maintains the current entry, repeat, pause and shuffle. |
| RecentHistory | Stores distinct recent songs in a hash table and doubly linked list. |
| PersonalHistory | Counts the current user's plays and finds their three favorite songs. |
| ListeningActivity | Records play events, counts and listening totals. |
| Recommendations | Indexes other users' listening groups and ranks direct and indirect suggestions. |
| SongIndexes | Maintains search and chart indexes. |
| AvlSongTree | Implements balanced search trees and pruned inorder traversal. |
| CatalogFile | Reads and writes the versioned session file. |

## Connection to the course

| Topic | Example in the source |
| --- | --- |
| Lectures 1 and 4: algorithm analysis and array growth | `HashTable.grow` allocates a larger bucket array. |
| Lectures 2 and 5: collections and linked nodes | `Playlist.insertBefore` and `Playlist.unlink` update neighboring links. |
| Lecture 6: queues and list ends | `Player.step` follows neighbors; `RecentHistory` evicts the oldest entry. |
| Lectures 3, 7 and 8: sorting, BST traversal and AVL rotations | `AvlSongTree.collect`, `balance`, `rotateLeft`, and `rotateRight` maintain and traverse sorted indexes. |
| Lectures 2, 4 and 5: hash tables, arrays and linked nodes | `Recommendations` indexes group membership and keeps the strongest suggestions using bounded insertion into arrays from Lecture 3. |

ID lookup takes expected O(1) time and O(n) in the worst case. Locating a middle playlist position takes O(n), while relinking known nodes takes O(1). Shuffle preparation takes O(n) time and space. Playback cursor movement is O(1) with additional O(log n) ranking updates per play.

AVL insertions and deletions take O(log n). Assuming bounded-length keys, search and autocomplete take O(log n + k), where k is the number of matches. Chart traversal stops after ten results.

## File format

The application can read song-only `MUSIC_STREAM_V1` files and the previous `MUSIC_STREAM_V2` session format. `MUSIC_STREAM_V3` also stores personal play counts and other users' recommendation groups. A successful load starts with stopped playback and default repeat and shuffle settings. A failed load preserves the current session.

## Documentation and testing

- [User Manual](docs/user-manual.md) — commands, example session and persistence format.
- [Design Report](docs/design-report.md) — data structure choices, alternatives and complexity analysis.
- [Performance Measurements](docs/performance.md) — timings for 1,000, 10,000 and 100,000 records.

Run `ant benchmark` from the project folder to repeat the measurements. The sample integration commands are in `data/test-commands.txt`.
