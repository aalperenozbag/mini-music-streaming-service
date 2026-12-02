# Week 2 Playlist and Playback Design

## Playlist entries

Each occurrence has its own node with a previous link, a next link, and a reference to the song catalogue entry. Two occurrences can share a song reference and still occupy distinct positions. The catalogue keeps the reference stable when song metadata is updated or when the hash table grows. The playlist stores its first and last entries and its size.

A positional lookup starts at the nearer end. Once the program has the relevant nodes, insertion and removal change a fixed number of links. Moving an entry first locates both positions, then unlinks and reinserts the same node. The destination denotes the final one-based position. Keeping the node preserves the current playback position when that entry moves.

Merge appends copies of the source nodes in order and preserves duplicates. Merging a playlist into itself appends one copy of its original sequence. Deduplication scans from the front and uses a temporary instance of the catalogue hash table to record IDs already seen. Its entries share the existing immutable song records. A later occurrence of the same ID is removed in place.

The name registry is a singly linked list of names and playlist references. It checks names by exact match. A hash table keyed by name could reduce lookup time with many playlists. The linked registry keeps the first implementation small and supports a single traversal across all playlists for catalogue deletions.

A resizable array would give constant-time positional reads. Mid-list edits would shift entries, and preserving the exact active occurrence would require tracking its position through each shift. The linked design supports direct navigation and relinking through the node references.

## Playback cursor

The player holds a reference to the live playlist and its current node, or a catalogue reference for single-song playback. Next and previous use the current node's links, with the first and last links used for repeat wrapping. Reading the song for display also uses a stored reference. Navigation performs a fixed number of operations regardless of playlist or catalogue size.

An empty playlist cannot start. With repeat off, a boundary command reports an error and leaves the cursor in place. With repeat on, a one-entry queue stays on that entry in either direction. Pause toggles playback state. Next and previous keep the pause state, and starting a new song or playlist resumes playback. Week 2 reports the simulated current song. Playback-driven play counts and listening history are planned for Week 3.

All playlist removals go through the same cursor update. If the current entry is removed, the cursor takes its successor or falls back to its predecessor. Bulk removal applies this rule until the cursor points to a surviving entry. An empty queue stops playback. Removing a song from the catalogue scans every playlist for every occurrence and also stops single-song playback if it references the deleted song.

File loading remains staged. A successful load starts a new session with the loaded songs, empty playlists, and repeat off. A failed load preserves the session. The Week 1 file format remains readable and writable.

## Operation costs

| Operation | Best | Typical or expected | Worst | Additional space |
| --- | --- | --- | --- | --- |
| Playlist name lookup or creation | O(1) for a front lookup or empty registry | O(p) for a linear scan | O(p) | O(1) |
| Append with a known song and playlist | O(1) | O(1) | O(1) | O(1) |
| Locate, insert, or remove at a position | O(1) at an end | O(n) for uniformly chosen middle positions | O(n) | O(1) |
| Move using two positions | O(1) at the ends | O(n) for uniformly chosen positions | O(n) | O(1) |
| Merge m source entries | O(m + 1) | O(m + 1) | O(m + 1) | O(m) new nodes |
| Deduplicate n entries | O(n + 1) | O(n + 1) | O(n² + 1) | O(u + 1) |
| Next, previous, or pause | O(1) | O(1) | O(1) | O(1) |
| Remove all occurrences after catalogue deletion | O(p + e + 1) | O(p + e + 1) | O(p + e + 1) | O(1) |

Here p is the number of playlists, n is one playlist's length, e is the total number of entries across playlists, and u is the number of distinct IDs being deduplicated. The table counts name comparisons as unit operations and excludes separate name and catalogue lookups where applicable. It also excludes console output. The links for each playlist require O(n) storage.
