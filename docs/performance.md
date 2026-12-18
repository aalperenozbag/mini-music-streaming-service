# Performance Measurements

## Method

`ant benchmark` compiles and runs `benchmarks/music/Benchmark.java`. The program creates catalogues and playlists of 1,000, 10,000 and 100,000 entries. Each dataset uses the same deterministic song generation rules, 100 artists, 10 genres and initial play counts from 0 to 49. It creates exactly 20 titles with the measured prefix. The recent-history capacity is fixed at 20.

Each operation runs three warm-up batches and five measured batches. Timing uses `System.nanoTime()`. The median elapsed time divided by the number of repetitions is reported in nanoseconds. Data generation, console formatting and file I/O are outside the measured intervals. A checksum consumes lookup and traversal results. Middle edits operate on a numbered position and return the list to its previous length. Pair measurements include one forward and one backward operation, or one insertion and one removal. The paused navigation case isolates the cursor from play-count and history updates.

The following measurements were collected on Windows with Java HotSpot JDK 21.0.11, using the supplied Ant target. The raw measurements are in [benchmark-results.csv](benchmark-results.csv).

| Operation | Repetitions per batch | 1,000 (ns) | 10,000 (ns) | 100,000 (ns) |
| --- | ---: | ---: | ---: | ---: |
| ID lookup | 10,000 | 70.7 | 25.3 | 35.6 |
| Middle insert/remove pair | 200 | 2,329.0 | 25,499.0 | 543,585.0 |
| Paused next/previous pair | 10,000 | 73.5 | 6.4 | 5.1 |
| Record recent history | 10,000 | 95.4 | 45.0 | 44.9 |
| Check recent membership | 10,000 | 52.2 | 17.0 | 19.2 |
| Autocomplete, 20 matches | 1,000 | 706.3 | 373.5 | 366.2 |
| Top 10 overall | 1,000 | 356.1 | 154.2 | 163.0 |
| Top 10 by genre | 1,000 | 354.9 | 243.1 | 237.6 |
| Play-count and rank update | 10,000 | 927.4 | 1,394.0 | 2,019.7 |
| Playing next/previous pair | 10,000 | 846.8 | 1,191.1 | 1,299.2 |

## Interpretation

- ID lookup remains in the same nanosecond range across the three sizes. Recent membership and updates also remain bounded as the catalogue grows, since their own hash table contains at most 20 entries.
- Numbered middle edits grow sharply with playlist length. Finding the position traverses links, which is O(m) for middle positions. Changes after the node is located require only a fixed number of assignments. Memory locality can increase traversal cost at larger sizes.
- Paused navigation follows the current node's neighbor and does not traverse the queue. Its measured results show no increase with queue length. The complete playing command also records activity and updates AVL rankings, so the playing measurements include these additional costs.
- Autocomplete uses the same 20 matching titles for every size. The relevant cost is O(log n + k), and k is constant here. Both chart reads stop after 10 results.
- Rank updates become more expensive with larger trees, which is consistent with the O(log n) update cost.
- Some operations are faster in the second and third datasets than in the first. JVM compilation and cache state can affect results, even after warm-up. The measured intervals include loop overhead and object allocation where applicable. These numbers describe this particular run and do not establish exact asymptotic bounds.
