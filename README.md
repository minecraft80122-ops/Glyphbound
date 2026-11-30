<div align="center">
  <h1>GlyphBound</h1>
  <p><b>Game kartu taktis + teka-teki berlatar Kesultanan Demak</b></p>
  <p><i>Dibuat dengan Greenfoot (Java) &mdash; Tugas Akhir UAS</i></p>
</div>

## 📋 Daftar Isi

* [Deskripsi](#deskripsi)
* [Cara Menjalankan](#cara-menjalankan)
* [Kontrol](#kontrol)
* [Alur Cerita](#alur-cerita)
* [Gameplay](#gameplay)
* [Fitur](#fitur)
* [Struktur Kode](#struktur-kode)
* [Aset Game](#aset-game)
* [Author](#author)

---

## Deskripsi

Genre: Tactical Card Battler, Puzzle, Fantasy | Platform: PC | Engine: Greenfoot 3.x (Java) | Visual Style: 2D Fantasy | Target Player: Anak-anak hingga dewasa, penggemar game strategi, deckbuilding, dan teka-teki taktis.

## Cara Menjalankan

1. Buka folder proyek ini di **Greenfoot** (File → Open → pilih folder, bukan file zip).
2. Klik kanan kelas **TitleWorld** → `new TitleWorld()`, lalu tekan **Run**.
3. Pastikan suara komputer aktif (musik dan efek suara ada di folder `sounds/`).

## Kontrol

| Situasi | Kontrol |
|---|---|
| Peta desa & candi | `WASD` / panah = jalan, `E` = bicara / masuk gerbang, `TAB` = lihat dek & status |
| Di dalam candi | `SPACE` = aksi (ambil/taruh bentuk, tarik tuas, naik perahu, tebas/panah), `Q` = ganti Raden ↔ Dyah, `H` = petunjuk, `R` = ulangi candi |
| Pertarungan kartu | Klik kartu (serangan: lalu klik musuh), klik **Glif** bila penuh, klik **End Turn** |
| Teka-teki Glif | Angka `1`–`9` sesuai teka-teki yang muncul di layar |
| **Layar sentuh** | Tombol di layar: **D-pad** (8 arah) untuk jalan; peta: BICARA (E), GANTI (Q), DEK (TAB); candi: AKSI (SPACE), GANTI, HINT (H), ULANG (R); teka-teki: tombol angka di bawah panel; dialog & layar cerita: ketuk layar. Nyalakan/matikan di `GameState.TOUCH_CONTROLS` |

## Alur Cerita

GlyphBound mengusung latar sejarah Kesultanan Demak. Kamu memandu perjuangan Raden Kalifatullah dan adiknya, Dyah Sekar, mengusir penjajah Portugis. Permainan menggabungkan penjelajahan candi, teka-teki lingkungan, dan pertarungan kartu.

**Eksplorasi karakter tunggal.** Saat menjelajah hanya satu karakter aktif; tekan `Q` untuk berganti. Raden menebas barikade kayu dan mendorong peti berat. Dyah memanah sasaran jauh, termasuk **segel panah** yang tidak bisa dijangkau dengan berjalan.

**Pertarungan dua pahlawan.** Di arena kedua karakter tampil bersamaan. Serangan Raden *menandai* musuh, lalu panah Dyah pada musuh yang ditandai menjadi **KOMBO** (damage x2).

**Glif & teka-teki bertarung.** Setiap candi menyimpan Glif Air, Surya, atau Bayangan. Isi bar Glif dengan memainkan kartu, lalu selesaikan teka-teki singkat (pasangan kartu, urutan kubus, atau susunan balok) untuk melepas kekuatan glif.

**Perjalanan.** Candi Tirta Amerta, Menara Surya Kencana, dan Gua Watu Lengkara, masing-masing dengan bos yang punya pola serangan unik. Setelah tiga glif terkumpul, Benteng Portugis (jalan utara dari desa) terbuka untuk **pertarungan terakhir** melawan Kapten Armada, lalu permainan berakhir dengan dua gambar penutup dan kredit.

## Gameplay

* **Pertarungan:** 3 energi dan 5 kartu per giliran. Musuh menampilkan niat serangannya (`ATK`, `DEF`, `!` untuk serangan berat) sehingga kamu bisa merencanakan blok.
* **Perisai bos:** bos punya perisai biru; hanya KOMBO dan kekuatan glif yang cepat memecahkannya. Perisai pecah = bos pingsan satu giliran.
* **Glif:** bar terisi +1 per kartu dan +1 ekstra per KOMBO (butuh 8). Teka-teki berjalan santai: ada hitungan 3-2-1, waktu berhenti saat kamu hanya menonton, dan musuh menunggu.
  * Air: sembuhkan dan beri blok. Surya: damage besar ke semua musuh, memecah perisai. Bayangan: membuat semua musuh pingsan.
  * Pertarungan terakhir: ketiga teka-teki bergiliran dan efeknya digabung.
* **Hadiah:** setelah menang, HP penuh dan pilih 1 dari 3 kartu baru (dek bertambah).

## Fitur

* Dunia 5 peta (desa + 4 area) dengan kamera bergulir, mini-map, 4 NPC dengan dialog mesin ketik
* 3 candi berisi teka-teki berbeda: bentuk & kolam, tuas, perahu & pelat tekan, peti, barikade, segel panah
* Pertarungan kartu giliran dengan niat musuh, kombo, perisai bos, dek yang berkembang
* 3 teka-teki Glif (memori kartu, urutan kubus, menara balok) + versi gabungan di bos terakhir
* Bos terakhir di Benteng Portugis dengan latar sendiri, diikuti ending bergambar dan kredit
* Efek suara dan musik latar bergaya gamelan (skala slendro)
* Semua grafis pertarungan digambar lewat kode (`Sprites.java`, `Scenery.java`)

## Struktur Kode

| Kelompok | Kelas |
|---|---|
| Alur & data | `GameState`, `TitleWorld`, `IntroWorld`, `StoryWorld`, `EndingWorld`, `GameOverWorld`, `MenuWorld` |
| Peta desa | `MyWorld`, `Player`, `MapActor`, `Interactable`, `DeckViewWorld`, `Npc` (+4 NPC), `DomainGate`, `MiniMap`, `DialogueBox` |
| Candi | `ExplorationWorld` (induk) + `TirtaAmertaWorld`, `SuryaKenconoWorld`, `WatuLengkaraWorld`; objek: `Explorer`, `Wall`, `Gate`, `ToggleGate`, `Lever`, `PressurePlate`, `Crate`, `Barricade`, `Target`, `Arrow`, `Boat`, `Water`, `Shape*` |
| Pertarungan | `BattleWorld`, `Card`, `CardActor`, `EnemyType`, `BattleEnemy`, `BattleHero`, `GlyphHud`, `GlyphBlast` |
| Teka-teki Glif | `GlyphPuzzle` (abstrak) + `CardMatchPuzzle`, `CubeSequencePuzzle`, `StackBlocksPuzzle` |
| Pendukung | `Sfx` (suara), `Gfx` (gambar teks/bar), `Sprites`, `Scenery`, `SpriteSheet`, `CharacterArt`, `HeroAnimator` |

Konsep OOP yang dipakai: **inheritance** (`ExplorationWorld`, `GlyphPuzzle`, `MenuWorld`, `Npc`), **abstract class**, **polymorphism** (`Obstacle.onArrowHit()`, `updatePuzzle()`), **interface** (`Interactable`, `LeverListener`, `PlateListener`), **encapsulation** (`GameState`, `Sfx`).

## Aset Game

* Aset visual: peta (`images/map_*.png` + `images/mask_*.png` untuk tabrakan), karakter & NPC (`images/raden`, `images/dyah`, `images/npc`), musuh (`images/enemies`), intro & ending (`images/intro`, `images/end`); sprite musuh Portugis dan latar candi digambar lewat kode
* Aset audio (folder `sounds/`): 2 musik latar (`bgm_calm.mp3` untuk menu/peta/candi/ending, `bgm_battle.mp3` untuk pertarungan), efek suara (kartu, serangan, luka, perisai, penyembuhan), suara langkah kaki (`walk.wav`, hanya bunyi saat hero berjalan), dan suara dialog 8-bit (`talk*.wav`, tiap karakter punya nada sendiri). Semua diatur lewat `Sfx.java`; ganti file dengan **nama yang sama** dan game langsung memakainya.

---

## Author

* 412025015 Enrico Abner Setiawan
* 412025029 Justin Augusto Liusri
* 412025036 Christian Gunawan Kusnandar
