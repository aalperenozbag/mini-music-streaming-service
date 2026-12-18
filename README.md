# Mini Music Streaming Service

## NetBeans’te açma

1. ZIP dosyasını çıkar.
2. NetBeans’te **File → Open Project** seçeneğini aç.
3. İçinde **build.xml** ve **nbproject** bulunan **mini-music-streaming-service** klasörünü seç.
4. Projeye sağ tıklayıp **Run** seç veya proje seçiliyken **F6** tuşuna bas. Komutları **Output** paneline yaz.

Derleme JDK 17 veya üstünü gerektirir. Ana sınıf **music.Main**’dir. NetBeans’in **Run** eylemi programı **data/sample.txt** ile başlatır. Terminalde proje kökünden **ant jar** ile derleyebilir, **java -jar dist/MiniMusic.jar data/sample.txt** ile çalıştırabilirsin.

## Komutlar

| Komut | İşlem |
| --- | --- |
| add_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Yeni şarkı ekler. |
| update_song ID TITLE ARTIST ALBUM SECONDS GENRE [PLAY_COUNT] | Şarkı bilgilerini günceller. |
| get_song ID / remove_song ID | Şarkıyı bulur veya katalogdan, listelerden ve geçmişten siler. |
| create_playlist NAME / show_playlist NAME | Liste oluşturur veya gösterir. |
| add_to_playlist NAME ID [POSITION] | Sona veya belirtilen konuma ekler. |
| remove_from_playlist NAME POSITION | Belirtilen girdiyi siler. |
| move_in_playlist NAME FROM TO | Girdiyi son konumuna taşır. |
| merge_playlists DESTINATION SOURCE | Kaynak girdilerini sırayla hedefe ekler. |
| deduplicate_playlist NAME | Her şarkının ilk girdisini tutar. |
| play song ID / play playlist NAME | Tek şarkıyı veya listeyi başlatır. |
| pause / next / prev | Duraklatır, devam eder veya komşu girdiye gider. |
| repeat on / repeat off | Sıra sonunda başa dönmeyi açar veya kapatır. |
| shuffle on / shuffle off | Karışık sıra ile normal sıra arasında geçiş yapar. |
| recent [ID] | Son dinlenenleri gösterir veya bir ID’yi kontrol eder. |
| listening_time artist NAME / listening_time genre NAME | Tam adla süre toplamını gösterir. |
| search title TEXT / search artist TEXT / search genre TEXT | Alanın tümüyle eşleşen şarkıları gösterir. |
| autocomplete PREFIX | Başlığı önekle başlayan şarkıları sıralı gösterir. |
| top_songs [GENRE] | Genel listede veya seçilen türde ilk 10 şarkıyı gösterir. |
| save FILE / load FILE | Durumu dosyaya kaydeder veya geri yükler. |
| help / exit | Komut listesini gösterir veya programı kapatır. |

Boşluk içeren adları çift tırnağa al. Liste konumları 1’den başlar. Arama, otomatik tamamlama ve tür sıralaması büyük-küçük harf duyarsızdır. Eşit oynatma sayısında küçük ID önce gelir. Son dinlenenlerin kapasitesi 20’dir. Terminalden **--recent-capacity N** ile değiştirilebilir. Program her oynatma olayında şarkının tam süresini ekleyen bir simülasyon kullanır.

### Deneme oturumu

~~~text
create_playlist "Deneme Listesi"
add_to_playlist "Deneme Listesi" 101
add_to_playlist "Deneme Listesi" 103
play playlist "Deneme Listesi"
next
recent
search artist "Deniz Kaya"
autocomplete "Rü"
top_songs
listening_time genre Ambient
save data/local-session.txt
load data/local-session.txt
show_playlist "Deneme Listesi"
recent
exit
~~~

101 ve 103 birer kez oynatılır. Son dinlenenler 103 ve 101 sırasındadır. Ambient türüne 214 saniye yazılır.

## Dersteki konular kodda nerede?

| Konu | Kodda izleyeceğin yer |
| --- | --- |
| Ders 1 ve 4, büyüme maliyeti ve diziler | **HashTable.grow** doluluk artınca daha büyük bir kova dizisi oluşturur. |
| Ders 2 ve 5, koleksiyon davranışı ve bağlı düğümler | **Playlist.insertBefore** ve **Playlist.unlink** komşu bağlantılarını günceller. Ödevin gereği olarak bağlantılar ve kovalar Java koleksiyonları olmadan yazılmıştır. |
| Ders 6, kuyruk ve liste uçları | **Player.step** komşu girdiyi izler. **RecentHistory** yeni dinlemeyi başa alır ve en eskiyi sondan çıkarır. |
| Ders 3, 7 ve 8, sıralama, inorder dolaşma ve AVL dönüşleri | **AvlSongTree.collect** anahtar sırasıyla dolaşır. **balance**, **rotateLeft** ve **rotateRight** ağacın yüksekliğini dengeler. |

Katalog ID araması ortalama O(1), çok sayıda çakışmada O(n) sürer. Liste ortasındaki konumu bulmak O(n), bulunan düğümün bağlantılarını değiştirmek O(1) sürer. Karışık sırayı hazırlamak O(n) zaman ve alan kullanır. Oynatma imlecinin ilerlemesi kuyruk uzunluğundan bağımsızdır. Oynatma olayı ayrıca iki güncel sıralama ağacını O(log n) sürede günceller.

AVL’de ekleme veya silme O(log n) sürer. Karşılaştırma başına sabit maliyet varsayımıyla, arama ve önek çıktısı O(log n + eşleşme sayısı) sürer. İlk 10 için dolaşma onuncu sonuçta durur.

## Dosya biçimi

Eski **MUSIC_STREAM_V1** şarkı dosyaları yüklenebilir. **MUSIC_STREAM_V2** şarkıları, listeleri ve liste sırasını, son dinlenenleri ve süre toplamlarını saklar. Yükleme başarılı olduğunda oynatıcı durur ve tekrar ile karışık mod varsayılan ayarlarına döner. Hatalı dosya açık oturumu korur.

## Teslim belgeleri

- [User Manual](docs/user-manual.md) — komutlar, çalışma örneği ve dosya formatı.
- [Design Report](docs/design-report.md) — veri yapılarının seçimi, alternatifleri ve karmaşıklık analizi.
- [Performance Measurements](docs/performance.md) — 1.000, 10.000 ve 100.000 kayıtla ölçülen sonuçlar.

Performans testlerini proje klasöründe **ant benchmark** yazarak tekrarlayabilirsin.
