# Week 3 Shuffle and Listening Activity

## Playback order

Shuffle builds an array of references to the playlist's linked nodes. Fisher–Yates shuffles the whole array when starting a playlist in shuffle mode. If a song is already selected when shuffle is enabled, its exact occurrence stays first and the rest of the array is shuffled. Copies of the same song remain distinct entries. The cursor index supports forward and backward movement in constant time. Turning shuffle off releases the array and navigation follows the same node's original links.

With repeat off, moving beyond either end reports a boundary. With repeat on, the same permutation wraps in either direction. A full traversal in one direction visits each occurrence once per pass. Explicitly moving backward can revisit an entry. A modification to the active playlist rebuilds the permutation once per command and starts a new pass from the surviving current occurrence. If the edit removes it, the original linked order supplies the replacement. Edits to other playlists and reapplying the current mode leave the pass intact.

Shuffling the original linked nodes would require reconstructing the original order when shuffle ends. Choosing a random unplayed node on each advance could require search or rebuilding at navigation time. The auxiliary reference array preserves the original links and keeps navigation independent of queue length.

## Recent history

A hash table maps song IDs to nodes in a doubly linked list. The head is the most recent distinct song and the tail is the least recent. Recording an existing ID moves its node to the head. Recording a new ID at capacity evicts the tail and removes its hash entry. Deleting a catalogue song removes it from recent history, including when the same ID is independently added later. Each history node points to the song object, so display uses current metadata.

A list alone would require a linear membership search on every replay. A fixed ring would make tail eviction simple, but moving a replay to the front could shift multiple entries. The linked list and hash table support both operations with expected constant time lookup and constant time relinking.

## Listening event

An explicit play command or a successful next or previous while unpaused records a play. This includes wrapping with repeat. While paused, navigation marks the selected entry for one play on resume. A resume with no pending selection, a failed command, a mode toggle, or a playlist edit generates no play. The simulator credits the full duration at the event rather than tracking a clock. It updates the song's catalogue play count, the recent history, and separate hash tables of seconds by exact artist and genre names.

Totals use the artist, genre, and duration at the event. Later metadata edits and deletion do not rewrite past totals. Play counts and time totals saturate at the largest signed 64-bit integer. The song-only file format retains play counts. History, listening totals, and player modes are session data, and a successful load resets them while retaining the configured history capacity. A failed load preserves the session.

## Operation costs

| Operation | Best | Expected | Worst | Additional space |
| --- | --- | --- | --- | --- |
| Build a shuffle pass of n entries | O(n) | O(n) | O(n) | O(n) |
| Disable shuffle or navigate without recording activity | O(1) | O(1) | O(1) | O(1) |
| Check recent membership or remove a recent entry | O(1) | O(1) | O(h) | O(1) |
| Record recent activity | O(1) | Amortized O(1) | O(h) | O(1) per new entry, O(h) during growth |
| List recent history | O(h + 1) | O(h + 1) | O(h + 1) | O(1) |
| Read one artist or genre total | O(1) | O(1) | O(a) or O(g) | O(1) |
| Record one simulated play | O(1) | Amortized O(1) | O(h + a + g) | O(1) per new key, O(h + a + g) during growth |

Here h is the number of recent entries, a is the number of credited artists, and g is the number of credited genres. Hash bounds assume unit-cost key hashing and equality, and console output is excluded. Navigation has no queue-length dependence, including on wrap. A navigation command that records a play also incurs the activity updates in the table.
