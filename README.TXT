GLYPHBOUND (Legenda Demak) - Greenfoot project
===============================================

HOW TO RUN
  Open the folder in Greenfoot, right-click TitleWorld -> new TitleWorld(), press Run.

THE GAME
  Title -> prolog story -> OVERWORLD village (scrolling camera)
    - WASD/arrows walk, Q swaps Raden <-> Dyah, E talks / enters gates
    - 3 temple gates (N = Tirta Amerta, E = Surya Kencana, W = Watu Lengkara)
    - each temple: puzzle level -> CARD battle vs a boss -> story page -> glyph collected
    - with all 3 glyphs the Portuguese Fort (north road) opens: FINAL BOSS battle -> ending pictures -> credits

TEMPLE PUZZLES (in the temple)
  Raden (SPACE): cuts wooden barricades, pushes heavy crates.
  Dyah  (SPACE): shoots targets - including ARROW SEALS that cannot be reached on foot.
  R restarts the temple (e.g. a stuck crate).

CARD BATTLE
  3 energy + 5 cards per turn. Raden's attacks MARK enemies; Dyah's attack on a marked enemy = KOMBO x2.
  Every card (and every KOMBO) charges the Glif meter (8 to fill). Click Glif -> calm timed puzzle
  (3-2-1 countdown, the timer is frozen while you only watch) -> glyph power.
  Bosses have a blue SHIELD that only KOMBO and glyph powers break fast.

FILE MAP (read these first)
  GameState.java          story flow + shared data      BattleWorld.java   the card battle (tuning knobs at the top)
  MyWorld.java            overworld                     GlyphPuzzle.java   parent of the 3 battle puzzles
  ExplorationWorld.java   parent of the 3 temples       Sfx.java           all sound + music in one place
  Card.java / EnemyType.java   cards and enemies: add new ones here

TUNING (all in BattleWorld.java / puzzle classes, each one a named constant)
  GLYPH_MAX, CHARGE_PER_CARD, CHARGE_PER_COMBO   how fast the glyph meter fills
  TIME_LIMIT, STEP, PEEK_FRAMES, ...              how fast/long each glyph puzzle is

SOUND
  sounds/ holds the 2 music tracks (mp3), sound effects, footsteps (walk.wav) and the 8-bit dialogue blips (talk*.wav). All played through Sfx.java.
  Replace any file with your own .wav (same file name) and the game uses it.

EDITING THE MAP COLLISION
  Each map has a black/white mask: images/mask_town.png, mask_topleft.png, mask_topright.png,
  mask_bottom.png, mask_port.png. White = walkable, black = blocked. ONE mask pixel = a 4x4 square of the map.

DEVELOPER TOOLS
  GameState.DEV_TOOLS = true turns on the C / V collision overlay (CollisionDebug). It is ON by default; set it to false to hide the overlay.

IDEAS FOR NEXT STEPS
  1. A deck-viewer screen and more cards
  2. Real art for the enemies / Raden / Dyah
  3. More NPCs and a side quest (new class that extends Npc)
  4. Save/load and a pause menu


OVERWORLD MAPS (latest update)
  5 maps: Town (centre), Reruntuhan Selatan (south, Glif Air), Reruntuhan Timur Laut (east, Glif Surya),
  Reruntuhan Barat Laut (west, Glif Bayangan), Benteng Portugis (north, final fight). Walk to the edge
  along the trail to change map; press E / ENTER at a glowing gate to enter a ruin or fight.
  Collision = images/mask_*.png (white walkable, 1 pixel = 4x4 map pixels). Details: CATATAN_PERUBAHAN.md #8.
