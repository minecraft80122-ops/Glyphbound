<div align="center">
  <h1>GlyphBound</h1>
  <p><b>Game kartu taktis + teka-teki berlatar Kesultanan Demak</b></p>
  <p><i>Dibuat dengan Greenfoot (Java) &mdash; Tugas Akhir UAS</i></p>
</div>

![Java](https://img.shields.io/badge/Java-Greenfoot%203.x-orange?logo=openjdk&logoColor=white)
![Genre](https://img.shields.io/badge/Genre-Card%20Battler%20%7C%20Puzzle-8A2BE2)
![Platform](https://img.shields.io/badge/Platform-PC-blue)
![Bahasa](https://img.shields.io/badge/Bahasa-Indonesia-red)

</div>

---

## 📋 Daftar Isi

* [Deskripsi](#-deskripsi)
* [Cara Menjalankan](#-cara-menjalankan)
* [Kontrol](#-kontrol)
* [Storyline lengkap](GlyphBound_STORYLINE.md)
* [Gameplay](https://drive.google.com/drive/folders/1X7SoLe9Km3jAt0zKml8Gm-DitqBbhZCG?usp=sharing)
* [Fitur](#-fitur)
* [Struktur Kode](#-struktur-kode)
* [Aset Game](#-aset-game)
* [Author](#-author)

---

## 📖 Deskripsi

**GlyphBound** adalah game petualangan yang memadukan penjelajahan candi, teka-teki lingkungan, dan pertarungan kartu berbasis giliran. Kamu memerankan dua bersaudara, **Raden Kalifatullah** dan **Dyah Sekar**, yang mengumpulkan tiga **Glif** kuno untuk mengusir penjajah Portugis dari tanah Demak.

| | |
|---|---|
| **Genre** | Tactical Card Battler, Puzzle, Fantasy |
| **Platform** | PC |
| **Engine** | Greenfoot 3.x (Java) |
| **Visual** | 2D Fantasy |
| **Target Pemain** | Anak-anak hingga dewasa; penggemar game strategi, deckbuilding, dan teka-teki taktis |

> 📜 Cerita lengkap ada di [STORYLINE.md](STORYLINE.md).

## 🚀 Cara Menjalankan

**Prasyarat:** [Greenfoot 3.x](https://www.greenfoot.org/download) dan Java JDK yang terpasang.

1. Unduh atau *clone* repositori ini, lalu **ekstrak** jika berbentuk zip.
   ```bash
   git clone https://github.com/<username>/Glyphbound.git
   ```
2. Buka **Greenfoot** → `Scenario` → `Open...` → pilih **folder** proyek (bukan file zip).
3. Klik kanan kelas **`TitleWorld`** → `new TitleWorld()`, lalu tekan **Run**.
4. Pastikan suara komputer aktif (musik dan efek suara ada di folder `sounds/`).

> 💡 File `*.class` dan `*.ctxt` dibuat otomatis oleh Greenfoot saat dikompilasi, jadi tidak ikut di-*commit* (lihat `.gitignore`).

## 🎮 Kontrol

| Situasi | Kontrol |
|---|---|
| Peta desa & candi | `WASD` / panah = jalan, `E` = bicara / masuk gerbang, `TAB` = lihat dek & status |
| Di dalam candi | `SPACE` = aksi (ambil/taruh bentuk, tarik tuas, naik perahu, tebas/panah), `Q` = ganti Raden ↔ Dyah, `H` = petunjuk, `R` = ulangi candi |
| Pertarungan kartu | Klik kartu (serangan: lalu klik musuh), klik **Glif** bila penuh, klik **End Turn** |
| Teka-teki Glif | Angka `1`–`9` sesuai teka-teki yang muncul di layar |
| Pengaturan | `ESC` = buka menu pengaturan (volume musik & efek suara) |
| **Layar sentuh** | Tombol di layar: **D-pad** (8 arah) untuk jalan; peta: BICARA (E), GANTI (Q), DEK (TAB); candi: AKSI (SPACE), GANTI, HINT (H), ULANG (R); teka-teki: tombol angka di bawah panel; dialog & layar cerita: ketuk layar |

Mode layar sentuh dapat dinyalakan/dimatikan lewat `GameState.TOUCH_CONTROLS`.

## 🗺️ Alur Cerita

GlyphBound mengusung latar sejarah Kesultanan Demak. Sebuah desa pesisir yang damai diserbu Portugis; Raden dan Dyah selamat dengan membawa **glif**, artefak kuno yang hanya bisa digunakan oleh darah keturunan keluarga mereka. Atas petunjuk **Ki Ageng**, keduanya menyusuri tiga candi tua untuk mengumpulkan glif lainnya, lalu kembali merebut desa mereka.

**Eksplorasi karakter tunggal.** Saat menjelajah hanya satu karakter aktif; tekan `Q` untuk berganti. Raden menebas barikade kayu dan mendorong peti berat. Dyah memanah sasaran jauh, termasuk **segel panah** yang tidak bisa dijangkau dengan berjalan.

**Pertarungan dua pahlawan.** Di arena kedua karakter tampil bersamaan. Serangan Raden *menandai* musuh, lalu panah Dyah pada musuh yang ditandai menjadi **KOMBO** (damage ×2).

**Glif & teka-teki bertarung.** Setiap candi menyimpan Glif Air, Surya, atau Bayangan. Isi bar Glif dengan memainkan kartu, lalu selesaikan teka-teki singkat (pasangan kartu, urutan kubus, atau susunan balok) untuk melepas kekuatan glif.

**Perjalanan.**

| Lokasi | Glif | Arah dari desa | Bos |
|---|---|---|---|
| Candi Tirta Amerta | Air | Selatan | Buto Ijo |
| Menara Surya Kencana | Surya | Timur laut | Genderuwo |
| Gua Watu Lengkara | Bayangan | Barat laut | Rangda |
| Benteng Portugis | Gabungan | Utara (terbuka setelah 3 glif) | Kapten Armada |

Setelah tiga glif terkumpul, Benteng Portugis terbuka untuk **pertarungan terakhir** melawan Kapten Armada, lalu permainan berakhir dengan dua gambar penutup dan kredit.

## ⚔️ Gameplay

🎬 **Video gameplay:** [Tonton di Google Drive](https://drive.google.com/drive/folders/1X7SoLe9Km3jAt0zKml8Gm-DitqBbhZCG?usp=sharing)

* **Pertarungan:** 3 energi dan 5 kartu per giliran. Musuh menampilkan niat serangannya (`ATK`, `DEF`, `!` untuk serangan berat) sehingga kamu bisa merencanakan blok.
* **Kartu dua pahlawan:** setiap kartu dimiliki Raden atau Dyah.

  | Raden (jarak dekat & bertahan) | Dyah (jarak jauh & dukungan) |
  |---|---|
  | Tebas, Tebasan Cepat, Hantam Berat, Sapuan Pedang (semua musuh), Tangkis, Banting Perisai | Panah, Panah Tepat, Hujan Panah (semua musuh), Jamu (pulih HP), Bidik |

* **Perisai bos:** bos punya perisai biru; hanya KOMBO dan kekuatan glif yang cepat memecahkannya. Perisai pecah = bos pingsan satu giliran.
* **Glif:** bar terisi +1 per kartu dan +1 ekstra per KOMBO (butuh 8). Teka-teki berjalan santai: ada hitungan 3-2-1, waktu berhenti saat kamu hanya menonton, dan musuh menunggu.
  * **Air:** sembuhkan dan beri blok.
  * **Surya:** damage besar ke semua musuh, memecah perisai.
  * **Bayangan:** membuat semua musuh pingsan.
  * **Pertarungan terakhir:** ketiga teka-teki bergiliran dan efeknya digabung.
* **Hadiah:** setelah menang, HP penuh dan pilih 1 dari 3 kartu baru (dek bertambah).
* **Musuh bernuansa folklor Jawa:** Pocong, Kuntilanak, Wayang, Buto Ijo, Genderuwo, dan Rangda, berdampingan dengan pasukan Portugis (Prajurit, Penembak, Kapten Armada).

## ✨ Fitur

* Dunia 5 peta (desa + 4 area) dengan kamera bergulir, mini-map, 4 NPC dengan dialog mesin ketik
* 3 candi berisi teka-teki berbeda: bentuk & kolam, tuas, perahu & pelat tekan, peti, barikade, segel panah
* Pertarungan kartu giliran dengan niat musuh, kombo, perisai bos, dek yang berkembang
* 3 teka-teki Glif (memori kartu, urutan kubus, menara balok) + versi gabungan di bos terakhir
* Bos terakhir di Benteng Portugis dengan latar sendiri, diikuti ending bergambar dan kredit
* Intro bergambar (8 adegan) dengan narasi
* Menu pengaturan volume musik dan efek suara, plus kontrol layar sentuh opsional
* Efek suara dan musik latar bergaya gamelan (skala slendro)
* Semua grafis pertarungan digambar lewat kode (`Sprites.java`, `Scenery.java`)

## 🧩 Struktur Kode

| Kelompok | Kelas |
|---|---|
| Alur & data | `GameState`, `TitleWorld`, `IntroWorld`, `StoryWorld`, `EndingWorld`, `GameOverWorld`, `MenuWorld`, `SettingsWorld` |
| Peta desa | `MyWorld`, `Player`, `MapActor`, `Interactable`, `DeckViewWorld`, `Npc` (+4 NPC), `DomainGate`, `MiniMap`, `DialogueBox` |
| Candi | `ExplorationWorld` (induk) + `TirtaAmertaWorld`, `SuryaKenconoWorld`, `WatuLengkaraWorld`; objek: `Explorer`, `Wall`, `Gate`, `ToggleGate`, `Lever`, `PressurePlate`, `Crate`, `Barricade`, `Target`, `Arrow`, `Boat`, `Water`, `Shape*` |
| Pertarungan | `BattleWorld`, `Card`, `CardActor`, `EnemyType`, `BattleEnemy`, `BattleHero`, `GlyphHud`, `GlyphBlast` |
| Teka-teki Glif | `GlyphPuzzle` (abstrak) + `CardMatchPuzzle`, `CubeSequencePuzzle`, `StackBlocksPuzzle` |
| Pendukung | `Sfx` (suara), `Gfx` (gambar teks/bar), `Sprites`, `Scenery`, `SpriteSheet`, `CharacterArt`, `HeroAnimator`, `TouchHud` |

**Konsep OOP yang dipakai:**

* **Inheritance:** `ExplorationWorld`, `GlyphPuzzle`, `MenuWorld`, `Npc`
* **Abstract class:** `GlyphPuzzle`, `Obstacle`
* **Polymorphism:** `Obstacle.onArrowHit()`, `updatePuzzle()`
* **Interface:** `Interactable`, `LeverListener`, `PlateListener`
* **Encapsulation:** `GameState`, `Sfx`

Catatan perubahan dan alasan desain (keseimbangan glif, teka-teki, fitur tambahan) ada di [CATATAN_PERUBAHAN.md](CATATAN_PERUBAHAN.md).

## 🎨 Aset Game

📁 **Aset lengkap:** [Folder Google Drive]([https://drive.google.com/drive/folders/1Ms_5S1p_4Fi8LghYy8MYt_qQXpUCAQWz?usp=sharing](https://drive.google.com/drive/folders/1nU-5Jvmvj_leCyM_J90xSLrDh6jdpxK1?usp=sharing))](https://drive.google.com/drive/folders/1nU-5Jvmvj_leCyM_J90xSLrDh6jdpxK1?usp=sharing)

* **Visual:** peta (`images/map_*.png` + `images/mask_*.png` untuk tabrakan), karakter & NPC (`images/raden`, `images/dyah`, `images/npc`), musuh (`images/enemies`), intro & ending (`images/intro`, `images/end`). Sprite musuh Portugis dan latar candi digambar lewat kode.
* **Audio** (folder `sounds/`): 2 musik latar (`bgm_calm.mp3` untuk menu/peta/candi/ending, `bgm_battle.mp3` untuk pertarungan), efek suara (kartu, serangan, luka, perisai, penyembuhan), suara langkah kaki (hanya bunyi saat hero berjalan), dan suara dialog 8-bit (`talk*.wav`, tiap karakter punya nada sendiri). Semua diatur lewat `Sfx.java`; ganti file dengan **nama yang sama** dan game langsung memakainya.

---

## 👥 Author

| NIM | Nama |
|---|---|
| 412025015 | Enrico Abner Setiawan |
| 412025029 | Justin Augusto Liusri |
| 412025036 | Christian Gunawan Kusnandar |
