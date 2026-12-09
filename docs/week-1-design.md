# Week 1 Catalogue Design

## Song fields and validation

The ID and duration in seconds are positive 32-bit integers. Titles, artists, albums, and genres must contain a non-whitespace character. The play count is a nonnegative 64-bit integer. A song has a fixed ID. Updating metadata changes the fields on the existing song object, so playlist and history entries continue to point to the same song.

Duplicate IDs produce “Song ID N already exists.” A missing ID produces “Song ID N was not found.” Invalid field values, incorrect argument counts, and unmatched quotes produce specific errors. Validation runs before catalogue changes.

## Hash table

The catalogue uses the same hash table implementation as recent history and listening totals. The table starts with 16 buckets in a fixed-size array. Each bucket holds a singly linked chain. The bucket index comes from multiplying the key's hash code by an odd constant, mixing the upper bits into the lower bits, and masking to the current capacity. Growth doubles the bucket count before an insertion would exceed a load factor of 0.75. Rehashing relinks the existing entries into the new array. A removal keeps the current capacity, so subsequent insertions can reuse it.

| Operation | Best | Expected | Worst | Additional space |
| --- | --- | --- | --- | --- |
| Lookup, update, removal | O(1) | O(1) | O(n) | O(1) |
| Add | O(1) | Amortized O(1) | O(n) | O(1) normally and O(n) during growth |
| Save | O(b + n + s) | O(b + n + s) | O(b + n + s) | O(l) in memory and O(s) for the temporary file |

Here n is the number of songs, b is the current bucket count, s is the size of the serialized text, and l is the maximum record length. The table occupies O(b + n) space plus metadata. After many removals, b reflects the historical peak capacity. The table operations above count ID comparisons separately from CLI parsing and text validation.

Expected constant time assumes well-distributed IDs. If many IDs land in one bucket, lookup walks a long chain and can take linear time. A balanced tree would guarantee O(log n) lookups and sorted ID iteration. The hash table favors expected constant-time access for the catalogue's exact-ID operations. A direct-index array would also offer constant-time access but could waste memory with sparse IDs.

## UTF-8 file format

Line 1 is the version marker MUSIC_STREAM_V1. Blank lines and lines whose first non-whitespace character is # are ignored after the header. A song record has the following field order:

~~~text
song ID "TITLE" "ARTIST" "ALBUM" SECONDS "GENRE" PLAY_COUNT
~~~

The text quoting rules match the CLI. Save writes one record per line in hash-table order. Load stages a new catalogue, checks the header, validates all records, and rejects duplicate IDs with a line number. The CLI replaces its catalogue only after a successful read. Expected load time is O(n + s), with O(n² + s) worst-case time under heavy collisions. For a load, s is the input text size. The loaded table and its metadata require O(n + s) space in the worst case while the original catalogue remains in memory.

Save writes to a temporary file in the target directory, then atomically replaces the destination. The directory must exist and its filesystem must support atomic replacement. A save error is reported to the user.

### Planned records for later weeks

A future format version can store each playlist in one playlist record followed by one playlist_entry record per occurrence. The identifier links each entry to its playlist, and file order preserves duplicates and positions.

~~~text
playlist PLAYLIST_ID "NAME"
playlist_entry PLAYLIST_ID SONG_ID
history SONG_ID
artist_total "ARTIST" SECONDS
genre_total "GENRE" SECONDS
~~~

History records can preserve most-recent-first order. Play counts already live in song records. A future player record can preserve the queue, its current occurrence, and the repeat and shuffle settings. The later loader can validate references after reading the records and rebuild derived indexes. Week 1 reads and writes song records.
