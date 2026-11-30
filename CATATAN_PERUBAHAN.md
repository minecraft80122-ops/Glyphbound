# Catatan Perubahan GlyphBound

Dokumen ini menjelaskan **apa yang diubah, kenapa, dan di file mana**, supaya kamu bisa menjelaskannya saat presentasi / ditanya dosen.
Semua angka yang bisa kamu atur ada di bagian [Cara Mengatur](#cara-mengatur-angka-angka-penting).

---

## 1. Mekanisme Glif (yang kamu bilang kecepetan)

"Kecepetan" ternyata ada **dua** sumber, dan keduanya aku perbaiki.

### a. Bar glif terisi terlalu cepat
**Sebelum:** butuh 6 poin, tiap kartu +1, tiap KOMBO +2 ekstra. Satu giliran bisa mengisi hampir penuh.
Aku ukur dengan bot yang bermain otomatis: glif keluar rata-rata **4–5 kali per pertarungan**. Karena glif Air itu heal + block, boss pertama jadi hampir tidak bisa kalah (**12 dari 12 menang**).

**Sekarang:** butuh **8** poin, tiap kartu +1, tiap KOMBO **+1** ekstra. Glif muncul rata-rata **sekitar 2 kali per pertarungan** (kira-kira tiap 3–4 giliran), jadi terasa sebagai momen spesial, bukan tombol yang ditekan terus.

Karena glif jadi lebih jarang, game otomatis lebih sulit. Supaya tidak tiba-tiba kebanting, aku beri kompensasi kecil:
HP party 60 → **72**, serangan Prajurit 7 → 6, Penembak 6 → 5 (boss tidak diubah).
Hasil uji bot sederhana: boss 1 paling mudah, makin sulit sampai boss final yang paling sulit. Itu kurva kesulitan yang kita mau. *(Pemain manusia biasanya lebih pintar dari bot, jadi kalau masih terasa terlalu mudah/sulit, ubah angkanya, lihat bagian "Cara Mengatur".)*

### b. Teka-teki glif terlalu cepat dan tidak adil
| Masalah lama | Perbaikan |
|---|---|
| Waktu **berjalan saat kubus masih menunjukkan urutan** (kamu rugi hanya karena menonton) | Waktu **berhenti** selama demo kubus, saat kartu di-preview, dan saat pasangan salah ditampilkan |
| Kubus menyala 40 frame, urutan 5 | Tiap kubus 60 frame, urutan **4**, tidak ada kubus sama berturut-turut |
| Memory kartu: 3 putaran dalam ±12 detik, kartu langsung ditutup | **2** putaran, ±25 detik, kartu **diperlihatkan dulu (preview)** supaya bisa dihafal |
| Menara balok: 15 detik untuk minimal 7 langkah | ±25 detik, dan tiang tujuan diberi label **TUJUAN** |
| Tombol langsung terbaca begitu puzzle muncul | Hitung mundur **3-2-1** dulu |
| Puzzle selesai langsung hilang | Banner **BERHASIL! / GAGAL!** tampil sebentar, panel berkedip merah saat salah |

Semua ini ada di `GlyphPuzzle.java` (induk, berlaku untuk ketiganya) dan masing-masing puzzle punya konstanta sendiri di bagian atas file.

---

## 2. Fitur yang ditambahkan

1. **Boss terakhir (Kapten Armada) di Pelabuhan Selatan.** Dulu gerbang pelabuhan langsung ke ending, padahal di README lama itu masih TODO.
   Ada musuh baru (`EnemyType.KAPTEN`), sprite (`Sprites.captain()`), latar pelabuhan (`Scenery.createPort()`), dan mode `finalBattle` di `BattleWorld`. Di sini ketiga teka-teki glif **bergiliran** dan kekuatan glifnya **gabungan** (heal + block + damage ke semua + stun). Menang → tidak ada kartu hadiah → langsung ke ending.
2. **Suara.** Dulu folder `sounds/` tidak ada sama sekali padahal README menyebut aset audio. Sekarang ada `Sfx.java` (satu tempat untuk semua suara; kalau file hilang game **tidak crash**), 19 efek suara, dan 2 musik latar bergaya gamelan (skala slendro): `bgm_calm.wav` untuk peta/candi, `bgm_battle.wav` untuk pertarungan.
3. **Raden dan Dyah sekarang benar-benar dibutuhkan di candi.** README bilang Raden menebas kayu dan Dyah memanah, tapi level-level yang ada tidak memakai barikade/sasaran sama sekali (Dyah tidak pernah diperlukan). Aku tambahkan:
   * **Barikade kayu** di pintu masuk Surya Kencana, hanya bisa ditebas Raden.
   * **Segel panah** di ujung Tirta Amerta dan Surya Kencana: sasaran di balik air yang tidak bisa dijangkau dengan jalan, hanya bisa dipanah Dyah. Dibuat dengan satu fungsi `addArrowSeal(x)` di `ExplorationWorld`, jadi mudah dipakai lagi di level lain.
   * Petunjuk (`H`), NPC Pedagang, dan NPC Penjaga diperbarui supaya sesuai.
4. **Tampilan:** tombol *Glif* dan *End Turn* dipindah ke bawah bar HP musuh; tombol Glif berdenyut saat siap; judul bar menjadi "Tiga Glif" di boss final.

---

## 3. Bug yang diperbaiki

| Bug | Penyebab | Perbaikan (file) |
|---|---|---|
| Tombol Glif/End Turn **menutupi bar HP boss** | Posisi tombol (735,340) tumpang tindih dengan bar boss | Dipindah ke y=374 / 414 (`BattleWorld`) |
| Teks kartu **terpotong** ("KOMBO x2 bila bertand") | Teks lebih lebar dari kartu | `Gfx.fitText()` mengecilkan huruf otomatis; dipakai di `CardActor` |
| Menahan **R** me-restart level **setiap frame** | Tidak ada deteksi "baru ditekan" | Deteksi tepi tombol (`ExplorationWorld`) |
| Turun dari **perahu bisa terjebak di air/dinding selamanya** | Pemain selalu diturunkan 40 px ke kanan, tanpa cek | Coba beberapa posisi sekitar perahu, pakai yang kering; kalau tidak ada, tetap di perahu + pesan (`Boat`, `Explorer.isSpotFree()`) |
| Panah bisa **menembus** sasaran/tembok saat menyentuh air bersamaan | `getOneIntersectingObject` hanya mengembalikan satu objek (bisa jadi air) | Periksa **semua** objek yang disentuh (`Arrow`) |
| Pop-up/timer puzzle terasa mepet | lihat bagian 1b | `GlyphPuzzle` |
| Komentar "puzzle muncul tanpa jeda" menyesatkan | Pembuka puzzle sudah lewat klik, bukan `E` | Dokumentasi diperbarui |

---

## 4. Pembersihan (rapi-rapi)

* **Dihapus** 3 kelas yang tidak pernah dipakai game: `WaterFlowPuzzle`, `LightMirrorPuzzle`, `ShadowMemoryPuzzle` (sisa versi lama; puzzle yang aktif adalah `CardMatchPuzzle`, `CubeSequencePuzzle`, `StackBlocksPuzzle`).
* Dihapus method mati: `getAreaTitle()` (di 3 level + induknya), `BattleWorld.getArea()`, `Lever.act()` kosong.
* `Explorer.isBlocked()` disederhanakan (ada cabang `if` yang hasilnya selalu sama).
* `BattleEnemy` sekarang menggambar sprite **sekali** lalu disimpan (sebelumnya dibuat ulang tiap kali berkedip).
* Konstanta tuning diberi nama dan dikumpulkan di bagian atas file (bukan angka "ajaib" di tengah kode).
* `README.md` ditulis ulang (dulu berisi sisa `[cite: 4]`, bagian Gameplay/Fitur kosong, dan masih menyebut puzzle lama). `README.TXT` (yang tampil di Greenfoot) diperbarui. Tambahan: dokumen ini.
* `project.greenfoot` dibersihkan dari entri kelas yang sudah dihapus (Greenfoot membuatnya lagi otomatis saat dibuka).

---

## 5. Cara mengatur angka-angka penting

| Mau ubah apa | Di mana | Angka |
|---|---|---|
| Glif lebih cepat/lambat | `BattleWorld.java` bagian atas | `GLYPH_MAX` (8), `CHARGE_PER_CARD` (1), `CHARGE_PER_COMBO` (1) |
| Waktu puzzle kubus | `CubeSequencePuzzle` | `SEQ_LEN`, `STEP`, `LIT`, `TIME_LIMIT` |
| Waktu puzzle kartu | `CardMatchPuzzle` | `ROUNDS_NEEDED`, `PEEK_FRAMES`, `TIME_LIMIT` |
| Waktu puzzle balok | `StackBlocksPuzzle` | `TIME_LIMIT` |
| Hitung mundur / banner hasil | `GlyphPuzzle` | `READY_FRAMES`, `RESULT_FRAMES` |
| Kesulitan musuh / boss final | `EnemyType.java` | HP, ATK, DEF, perisai |
| HP party | `GameState.java` | `maxHp` |
| Volume musik | `Sfx.java` | `music.setVolume(60)` |

Satuan "frame" kira-kira 60 frame = 1 detik, tergantung slider kecepatan Greenfoot.

---

## 6. Daftar file

**Baru:** `Sfx.java`, folder `sounds/` (21 file), `CATATAN_PERUBAHAN.md`
**Dihapus:** `WaterFlowPuzzle.java`, `LightMirrorPuzzle.java`, `ShadowMemoryPuzzle.java`
**Diubah banyak:** `GlyphPuzzle`, `CardMatchPuzzle`, `CubeSequencePuzzle`, `StackBlocksPuzzle`, `BattleWorld`, `ExplorationWorld`, `README.md`, `README.TXT`
**Diubah sedikit:** `Arrow`, `Barricade`, `BattleEnemy`, `Boat`, `Card`, `CardActor`, `EnemyType`, `Explorer`, `GameOverWorld`, `GameState`, `Gate`, `Gfx`, `GuardNpc`, `Lever`, `MenuWorld`, `MerchantNpc`, `MyWorld`, `Scenery`, `Sprites`, `SuryaKenconoWorld`, `TirtaAmertaWorld`, `ToggleGate`, `WatuLengkaraWorld`, `project.greenfoot`

---

## 7. Yang perlu kamu cek sendiri

Aku tidak punya Greenfoot asli di lingkungan ini, jadi aku menguji dengan tiruan Greenfoot berbasis Java (semua kelas dikompilasi, setiap world dijalankan tanpa error, bot memainkan battle, ketiga puzzle diselesaikan otomatis, segel panah/barikade/perahu/tombol R diuji). Yang **belum** bisa aku pastikan:

* **Suara belum didengarkan oleh manusia.** File dibuat lewat sintesis dan hanya dicek level/clipping-nya. Anggap sebagai *placeholder*; kalau kurang enak, ganti file dengan nama yang sama.
* **Keseimbangan kesulitan** hanya diukur dengan bot sederhana. Coba main sendiri satu putaran penuh dan ubah angkanya bila perlu.
* Font teks di Greenfoot asli sedikit berbeda dari tiruanku; teks kartu sudah otomatis menyesuaikan lebar, tapi tetap cek sekilas tampilan kartu dan panel puzzle.
* Saat pertama kali dibuka, Greenfoot akan meng-compile ulang semua kelas. Itu normal.

---

## 8. Peta baru, glif baru, latar pertarungan baru (update terbaru)

**Dunia sekarang terdiri dari 5 peta** (`MapArea.java`, `MyWorld.java`). Jalan keluar dari satu peta ke peta lain ditulis di `MyWorld.buildExits()`:

```
                 Benteng Portugis (PORT)
                          | utara
 Reruntuhan Barat Laut -- barat -- DESA -- timur -- Reruntuhan Timur Laut
 (Glif Bayangan, ungu)              | selatan       (Glif Surya, merah)
                          Reruntuhan Selatan
                            (Glif Air, biru)
```

* **Tabrakan (collision):** tiap peta punya gambar *mask* hitam-putih di `images/mask_*.png` (1 piksel = kotak 4x4 piksel peta; putih = bisa dilewati). Rumah, pohon, batu, pagar, air, dan bangunan reruntuhan hitam. Mask dibuat otomatis dari warna peta lalu dicek satu per satu. Kalau ada tempat yang nyangkut, cukup edit mask itu di program gambar apa pun.
* **Pindah peta:** jalan ke ujung peta di jalan setapak -> pindah ke peta tetangga. Peta reruntuhan/benteng punya satu jalan kembali ke desa.
* **Masuk reruntuhan:** dekati gerbang bercahaya di pintu reruntuhan, tekan **E** atau **ENTER** -> masuk ke level puzzle -> pertarungan. Setelah selesai, hero muncul lagi di depan reruntuhan yang sama (`GameState.returnArea`).
* **Benteng Portugis (utara):** tekan E di dekat pasukan Portugis untuk melawan boss terakhir. Terkunci sampai 3 glif terkumpul; angkanya ada di `GameState.GLYPHS_FOR_PORT` (ubah ke 0 kalau mau langsung bisa dilawan saat tes).
* **Glif:** gambar kristal diganti 3 gambar glif (`images/glyph_*.png`): biru = Air (reruntuhan selatan), merah = Surya (timur laut), ungu = Bayangan (barat laut). Warna `Element.SURYA` diubah dari emas ke merah supaya UI cocok. Glif juga tampil di HUD peta (`GlyphHud`).
* **Latar pertarungan:** semua pertarungan memakai `images/battle_bg.png` (`BattleWorld.buildBackground`). Tombol Glif/End Turn digeser ke dalam panel kartu.
* Gambar lama `Designer.png`, `walkmask.png`, `walkmask_preview.png` dihapus (sudah tidak dipakai).
* Posisi NPC di desa disesuaikan dengan peta baru dan dialog Ki Ageng/Pak Sutar memberi arah ke tiap reruntuhan.

**Diuji (dengan tiruan Greenfoot):** dari tengah desa ada jalan ke keempat tepi; berjalan keluar tiap tepi memindahkan ke peta yang benar dan sebaliknya; ketiga gerbang reruntuhan membuka level yang benar; gerbang Benteng terkunci tanpa 3 glif dan membuka pertarungan terakhir dengan 3 glif. **Belum diuji manusia:** rasa jalan di Greenfoot asli (kecepatan, tempat yang terasa sempit). Gambar peta cukup besar (~3.5 MB masing-masing), jadi pertama kali berpindah peta mungkin ada jeda singkat.

---

## 9. Pembersihan & ending (update terbaru)

* **Ending bergambar.** `StoryWorld` "TAMAT (demo)" diganti kelas baru `EndingWorld`: 2 gambar penutup (`images/end/end1.jpg`, `end2.jpg`, sebelumnya tidak terpakai) dengan teks cerita, lalu kartu kredit (judul + 3 anggota tim), lalu kembali ke menu. ENTER = halaman berikutnya. Dipanggil dari `GameState.buildStage(STAGE_ENDING)`.
* **Pesan "needs compiling".** Folder berisi 83 file `.class` lama, termasuk `EndingWorld.class` yatim tanpa source, dan `project.greenfoot` masih menunjuk ke `EndingWorld`. Semua `.class` lama dihapus (Greenfoot membuatnya lagi) dan `EndingWorld.java` sekarang ada. Buka proyek, tekan **Compile All** (Ctrl+K).
* **Saklar alat developer.** Overlay tabrakan `CollisionDebug` (tombol C/V) sekarang dikendalikan `GameState.DEV_TOOLS`. Default `true` (tetap aktif, sesuai keputusan tim); ubah ke `false` untuk menyembunyikannya.
* **Teks konsisten.** Banner kemenangan boss terakhir dan komentar kode masih menyebut "Pelabuhan Selatan"; yang benar Benteng Portugis (utara). `README.md` / `README.TXT` juga diperbarui (nama file peta, mask tabrakan, alur ending).
* **Aset tidak terpakai** dipindah ke `_unused_assets/` (bukan dihapus): `Test_Player_*.png`, `testPlayer/`, `ppl1.png`, `Grasslands.png`, `kapten.jpg`, `mask_town.png.bak`.
* Ditambah `.gitignore` (`*.class`, `*.ctxt`) supaya file hasil compile tidak ikut ke GitHub lagi.
* **Layar Dek & Status (baru).** Di peta, tekan **TAB** (atau **M**) untuk membuka `DeckViewWorld`: bar HP pasukan, 3 slot glif (terang = sudah didapat), dan semua jenis kartu di dek dengan lencana "xN" untuk kartu kembar. ENTER/TAB/M kembali ke peta yang sama (objek `MyWorld` yang lama dipakai lagi, jadi posisi hero tidak berubah). Cocok untuk dijelaskan: konsep *inheritance* (`extends MenuWorld`) dan *object reference* (menyimpan world asal di field `back`).
* **Soundtrack tim dipasang.** Musik latar (`bgm_calm.mp3`: menu, peta, candi, ending) dan musik battle (`bgm_battle.mp3`) memakai file pilihan tim. Efek suara kartu (main kartu + 3 suara bagi kartu tiap giliran, acak), hit, luka (2 variasi acak), perisai dan heal juga diganti dengan file tim, dinormalkan volumenya. File lama dipindah ke `_unused_assets/sounds_old/`.
* **Suara langkah kaki.** `Sfx.walking(boolean)` dipanggil tiap frame oleh `Player` (peta) dan `Explorer` (candi): loop langkah (`walk.wav`, dari `Walking.mp3`) menyala saat hero berjalan, mati saat berhenti, saat dialog terbuka, naik perahu, atau pindah ke battle.
* **Suara dialog 8-bit.** `DialogueBox` memanggil `Sfx.talk(speaker)` di setiap 2 huruf yang muncul. Bunyinya gelombang kotak (*pulse wave*) pendek buatan kode; Raden bernada rendah, Dyah tinggi, NPC lain mendapat nada dari namanya (`talk0..3`, masing-masing 2 variasi).
* **Kontrol sentuh (baru).** Semua pengecekan tombol sekarang lewat `Controls.isDown(...)` (menggantikan `Greenfoot.isKeyDown`) dan `Controls.readKey()` (menggantikan `Greenfoot.getKey`): jawabannya "ya" bila tombol keyboard ditekan ATAU tombol layar yang mewakilinya sedang ditahan, jadi keyboard tetap jalan. Kelas baru: `Controls`, `TouchControl` (induk), `DPad` (pad 8 arah, satu jari), `TouchButton` (tombol bulat; mode tahan atau ketik-sekali), `TouchHud` (tata letak tombol per layar). Peta: D-pad + BICARA/GANTI/DEK. Candi: D-pad + AKSI/GANTI/HINT/ULANG. Pertarungan: tombol angka 1..n di bawah panel teka-teki (`GlyphPuzzle.touchKeys()`), kartu & End Turn tetap lewat klik/ketuk. Dialog: ketuk kotak dialog. Layar menu/cerita/ending: ketuk layar = ENTER (`MenuWorld.tapped()`). Saklar: `GameState.TOUCH_CONTROLS`.
* Batasan: layar sentuh dipetakan ke mouse, jadi hanya **satu jari** sekaligus (tidak bisa jalan sambil menekan tombol aksi). Tombol aksi hanya aktif ditekan satu per satu.
