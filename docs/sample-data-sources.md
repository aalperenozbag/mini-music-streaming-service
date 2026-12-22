# Sample Data Sources

The demo catalogue contains all 100 tracks in the [Apple Music Top 100: Türkiye daily chart](https://music.apple.com/tr/playlist/top-100-t%C3%BCrkiye/pl.f3e0d6ef238542609572c18b0de1513b?l=tr) from December 22, 2026 at 07:47:43 UTC. The chart order, song IDs, titles and artists come from the [Apple public chart feed](https://rss.applemarketingtools.com/api/v2/tr/music/most-played/100/songs.json). Release names, track duration in milliseconds and primary genre are obtained by matching each Apple track ID using the [iTunes lookup endpoint](https://itunes.apple.com/lookup?country=tr&id=6773421035).

Each source track has one catalogue record. Durations are converted to whole seconds using integer division. Text is normalized to Unicode NFC. Turkish Pop and Traditional Pop are grouped under Pop. Turkish Hip-Hop/Rap, Rap, Hip-Hop and Alternative Rap are grouped under Hip-Hop/Rap. Other genre labels follow the lookup metadata.

The catalogue contains 56 Pop tracks, 34 Hip-Hop/Rap tracks and 10 tracks across other genres. The local IDs 101 through 120 were retained from the preceding sample, and IDs 121 through 200 identify the added tracks. Initial play counts are simulated as 101 minus the source chart position. This makes the application's initial ranking reproduce the source ordering. Subsequent playback updates the local counts during the session. The application loads the fixed sample file and does not fetch live chart data.

The recommendation example adds 46 synthetic playlist and history groups covering all 100 tracks. The other listeners and their listening behavior are fictional test data. Their relationships are separate from the public Apple chart and are used only to demonstrate direct and indirect recommendations.
