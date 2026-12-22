# Mini Music Streaming Service – Design Report

## 1. Project overview

The application is a Java command-line simulation of a music service. It keeps songs, playlists, playback state, recent history, listening totals and live search indexes. Song playback credits the full duration to the artist and genre when an unpaused play event occurs. The structures are implemented with arrays and linked nodes.

## 2. Song catalogue

`Song` has a fixed integer ID and mutable metadata. `SongLibrary` stores each song in `HashTable<Integer, Song>`. A hash table starts with 16 buckets, uses separate chaining for collisions, and doubles its capacity before the load factor exceeds 0.75. Resizing relinks the existing bucket nodes.

The playlist and recent-history nodes point to the same Song object. Changing metadata updates that object and replaces its old search and ranking keys. Deleting a song also removes every playlist occurrence and its recent-history entry.

A plain array is easy to traverse but requires a scan to find an arbitrary ID. An AVL tree provides logarithmic lookup. Hashing gives expected constant-time ID lookup while AVL trees handle the operations requiring sorted order.

## 3. Playlists and playback

`Playlist.Entry` has a Song reference, a previous link and a next link. The list stores its size and both ends. Insertions and removals change a fixed number of links once the position has been found. A positional lookup starts from the nearer end. A move detaches and reinserts the same node to retain its identity.

`Playlists` stores named playlists in a singly linked list. A merge appends copies of the source nodes in order and retains duplicates. Deduplication scans from the first entry and remembers previously seen IDs in a hash table.

`Player` stores a cursor pointing to the active entry. Next and previous follow its neighbor references. Repeat wraps to the first or last entry. Shuffle copies node references into an array and uses Fisher–Yates swaps. Index movement in this array takes constant time. Disabling shuffle returns to the original links of the selected node. Editing the active queue rebuilds the shuffled order once per edit. A removed current entry selects its original successor or predecessor.

A resizable array would give constant-time positional lookup but require shifting many elements for middle edits. A singly linked list would make previous navigation expensive. A doubly linked list supports both navigation directions and direct removal. A hash table could speed up name lookup if the application often contained many playlists.

## 4. Recent history and listening totals

`RecentHistory` combines a hash table of song IDs and a doubly linked list ordered by recency. Replaying a song moves its node to the front, while a new song at capacity evicts the last node. The history capacity defaults to 20 and can be supplied at startup.

`ListeningActivity` maintains two hash tables of total seconds, keyed by exact artist and genre names. A play increments the song count, moves it to the front of recent history, and adds the duration to each total. While paused, explicit navigation defers the play event until playback resumes. Saturating arithmetic prevents negative counts or totals caused by overflow. Renaming or deleting metadata does not change historical time totals.

A simple queue alone would require scanning for repeated IDs. A running list of artist or genre totals would need a linear lookup during every play. Hashing avoids these repeated scans.

## 5. Search, autocomplete and charts

`SongIndexes` maintains five AVL trees. Three index normalized title, artist and genre together with the ID. The other two maintain overall and genre rankings. Ranking keys use descending play count and ascending ID as a tie-breaker. An immutable key snapshot records the values used for tree order.

`AvlSongTree` uses recursive binary-search-tree insertion and removal, node height updates and single or double rotations. Exact search and autocomplete use a pruned inorder traversal. Titles are ordered lexicographically after case normalization and duplicate titles are distinguished by ID. Charts stop traversal after ten matches. Playback removes the old ranking keys, increments the count and inserts the new ranking keys.

A scan would examine every song on each search. Repeated full sorting would cost O(n log n) per chart in typical comparison sorts. An ordinary unbalanced BST would risk linear height for sorted inputs. AVL trees guarantee logarithmic height. A trie is another suitable prefix index but would require a separate ordering structure for charts.

## 6. Persistence and validation

The UTF-8 file format uses one record per line and a version header. Version 1 contains songs. Version 2 writes songs, named playlists and their ordered entries, history in oldest-to-newest order, and artist and genre time totals. The indexes are rebuilt when songs are loaded. Loading constructs a new state and replaces the current state only when parsing succeeds. Saving writes a temporary file then atomically replaces the destination. The player starts stopped after a successful load with repeat and shuffle disabled. The history limit comes from the startup configuration.

A direct in-place load would risk partially changing the catalogue after a malformed record. Writing directly over a saved file would risk leaving an incomplete file if the write fails.

## 7. Time and space complexity

Let n be the number of songs, b the current song hash bucket capacity, m the length of one playlist, p the number of playlists, e the total number of playlist entries, h the number of recent songs, a and g the number of credited artists and genres, k the number of matching results and t the text size. Let c be the combined bucket capacity of the artist and genre tables, and L the maximum serialized record length. Table costs assume bounded key lengths and exclude console formatting.

| Operation | Best time | Average or expected time | Worst time | Auxiliary space |
| --- | --- | --- | --- | --- |
| Song lookup by ID | O(1) | O(1) | O(n) | O(1) |
| Song add or update including indexes | O(log n) | O(log n) amortized | O(n + log n) | O(log n), O(n) during hash growth |
| Song remove including playlists, history and indexes | O(p + e + log n) | O(p + e + log n) | O(n + h + p + e) | O(log n), up to O(m) for shuffle rebuild |
| Playlist name lookup or creation | O(1) | O(p) | O(p) | O(1) |
| Append with known playlist and song | O(1) | O(1) | O(1) | O(1) |
| Positional insert, remove or move | O(1) | O(m) | O(m) | O(1) |
| Merge q source entries | O(q + 1) | O(q + 1) | O(q + 1) | O(q) new nodes |
| Deduplicate m entries | O(m + 1) | O(m + 1) | O(m² + 1) | O(m) |
| Next or previous cursor movement | O(1) | O(1) | O(1) | O(1) |
| Build shuffle order | O(m) | O(m) | O(m) | O(m) |
| Recent contains or remove | O(1) | O(1) | O(h) | O(1) |
| Recent record | O(1) | O(1) amortized | O(h) | O(1), O(h) during resize |
| Recent list display | O(h + 1) | O(h + 1) | O(h + 1) | O(1) |
| Listening total lookup | O(1) | O(1) | O(a) or O(g) | O(1) |
| Play event including rank update and totals | O(log n) | O(log n) amortized | O(log n + a + g + h) | O(log n), plus resize space |
| Exact search or autocomplete | O(1 + k) | O(log n + k) | O(log n + k) | O(log n) |
| Top 10 overall or by genre | O(1) | O(log n + 10) | O(log n + 10) | O(log n) |
| Save current state | O(b + c + p + e + h + t) | O(b + c + p + e + h + t) | O(b + c + p + e + h + t) | O(L) in memory, O(t) on disk |
| Load current state | O(t + n log n) | O(t + n log n + (p + e)p) | O(t + n² + (p + e)p + a² + g² + h²) for collisions | New state and O(log n) recursion |

Playlist operation rows assume the correct playlist and song have already been located. Name lookup and song lookup add their respective costs. When shuffle is active on the edited queue, an additional O(m) time and space rebuild occurs once after the edit. Saving also scans the allocated buckets of the listening-total hash tables. The load row includes worst-case linear playlist-registry scans for each playlist or entry record. The persistent data structures occupy O(b + n + p + e + h + a + g) space, plus retained hash bucket capacity and stored strings.

### Additional space by case

The following table makes the memory costs explicit for best, typical and worst cases. It includes temporary allocations and new data-structure nodes created during an operation. The catalogue, playlist and history objects that already exist are included in the persistent space bound above.

| Operation | Best additional space | Typical additional space | Worst additional space |
| --- | --- | --- | --- |
| Song ID lookup | O(1) | O(1) | O(1) |
| Song addition | O(log n) | O(log n) | O(n) during hash-table growth |
| Song metadata update | O(log n) | O(log n) | O(log n) |
| Song removal | O(1) | O(log n) | O(log n + m) if the active shuffle order is rebuilt |
| Playlist name lookup or creation | O(1) | O(1) | O(1) |
| Append, positional insert, removal or move | O(1) | O(1) | O(1) |
| Merge q entries | O(q + 1) | O(q + 1) | O(q + 1) |
| Deduplicate m entries | O(1) for one distinct ID | O(u + 1) for u distinct IDs | O(m + 1) |
| Next, previous or pause without generating a play event | O(1) | O(1) | O(1) |
| Construct shuffle order | O(m) | O(m) | O(m) |
| Recent membership or removal | O(1) | O(1) | O(1) |
| Record recent history | O(1) | O(1) | O(h + 1) during hash-table growth |
| Display recent history | O(1) | O(1) | O(1) |
| Listening total lookup | O(1) | O(1) | O(1) |
| Play event and rank update | O(1) | O(log n) | O(log n + h + a + g) with simultaneous table growth |
| Exact search, autocomplete or chart read | O(1) | O(log n) | O(log n) |
| Save | O(L) RAM, O(t) disk | O(L) RAM, O(t) disk | O(L) RAM, O(t) disk |
| Load | O(n + p + e + h + a + g + t) | O(n + p + e + h + a + g + t) | O(n + p + e + h + a + g + t) |

An active shuffle rebuild adds O(m) auxiliary space to the playlist edit rows. The recursion stack in AVL operations is bounded by tree height. Loading constructs the new state while retaining the current state until validation finishes. These bounds count the retained text and the newly allocated hash buckets and tree nodes.

## 8. Benchmark results and interpretation

See [Performance Measurements](performance.md) for reproducible measurements on 1,000, 10,000 and 100,000 songs and the comparison with these complexity estimates.

The recommendation bonus is outside the implemented core. The command interface, test data and instructions are provided in the [user manual](user-manual.md).
