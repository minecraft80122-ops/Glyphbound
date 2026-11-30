import greenfoot.*;

/**
 * Sfx - ONE place for all sound: short sound effects and looping background music.
 *
 * Why a helper class?
 *  - Every other class just writes Sfx.play(Sfx.HIT) - no file names scattered everywhere.
 *  - If a sound file is missing, the game does NOT crash (Greenfoot throws an exception for a
 *    missing file; we catch it here and stay silent instead).
 *  - Music keeps playing smoothly when the world changes (we only restart it if the track changed).
 *
 * All files live in the "sounds" folder. You can replace any file with your own .wav
 * (keep the same file name) and the game will use it.
 */
public class Sfx {

    // ---- sound effects ----
    public static final String CLICK = "click.wav";
    public static final String CARD = "card.wav";            // a card is played
    public static final String HIT = "hit.wav";              // damage lands on an enemy
    public static final String COMBO = "combo.wav";          // Raden mark + Dyah arrow
    public static final String BLOCK = "block.wav";
    public static final String HEAL = "heal.wav";
    public static final String HURT = "hurt.wav";            // the party takes damage
    public static final String SHIELD_BREAK = "shield_break.wav";
    public static final String GLYPH_READY = "glyph_ready.wav";
    public static final String GLYPH_POWER = "glyph_power.wav";
    public static final String CORRECT = "correct.wav";      // right step inside a glyph puzzle
    public static final String WRONG = "wrong.wav";          // mistake inside a glyph puzzle
    public static final String WIN = "win.wav";
    public static final String LOSE = "lose.wav";
    public static final String PICKUP = "pickup.wav";        // pick up / place a shape, collect a glyph
    public static final String LEVER = "lever.wav";
    public static final String GATE = "gate.wav";            // a gate opens
    public static final String ARROW = "arrow.wav";
    public static final String SLASH = "slash.wav";
    public static final String HURT_2 = "hurt2.wav";         // a second "ouch" so hits don't always sound the same
    public static final String DRAW1 = "draw1.wav";          // three card-draw sounds, one is picked at random
    public static final String DRAW2 = "draw2.wav";          // when a new hand is dealt
    public static final String DRAW3 = "draw3.wav";
    public static final String WALK = "walk.wav";            // footsteps (a loop of several steps)
    public static final String WALK_MAP    = "walk_map.mp3";    // overworld map footsteps (custom audio)
    public static final String WALK_TEMPLE = "walk_temple.mp3"; // temple/ruin footsteps (custom audio)

    // ---- music ----
    public static final String MUSIC_CALM = "bgm_calm.mp3";       // title, story, map, temples, ending
    public static final String MUSIC_BATTLE = "bgm_battle.mp3";   // card battles

    private static GreenfootSound music = null;
    private static String musicName = null;

    private static int musicVolume = 50;                 // 0..100 (a bit lower than effects so they stay clear)
    private static int sfxVolume = 100;                  // 0..100
    private static final int WALK_VOLUME = 55;
    private static final long WALK_TIMEOUT_MS = 250;     // no "I'm walking" call for this long = stop the steps

    private static GreenfootSound walkSound = null;
    private static long lastWalkCall = 0;
    private static String walkCurrentFile = "";

    public static int getMusicVolume() {
        return musicVolume;
    }

    public static void setMusicVolume(int vol) {
        musicVolume = Math.max(0, Math.min(100, vol));
        if (music != null) music.setVolume(musicVolume);
    }

    public static int getSfxVolume() {
        return sfxVolume;
    }

    public static void setSfxVolume(int vol) {
        sfxVolume = Math.max(0, Math.min(100, vol));
    }

    /** Play a sound effect once. Never throws. */
    public static void play(String file) {
        try {
            GreenfootSound s = new GreenfootSound(file);
            s.setVolume(sfxVolume);
            s.play();
        } catch (Exception e) {
            // missing file or no sound device: just stay silent
        }
    }

    /**
     * Make sure this music track is looping. Safe to call every frame:
     * if the track is already playing nothing happens. If the player pressed Pause/Reset in
     * Greenfoot (which silences the sound), the next call starts it again.
     */
    public static void music(String file) {
        // Every world calls music() each frame. We reuse that as a safety net for the footsteps:
        // if the hero stopped asking for footsteps (for example a battle just started), silence them.
        if (walkSound != null && System.currentTimeMillis() - lastWalkCall > WALK_TIMEOUT_MS) {
            stopWalking();
        }
        try {
            if (music != null && file.equals(musicName) && music.isPlaying()) return;
            if (music != null && !file.equals(musicName)) music.stop();
            if (music == null || !file.equals(musicName)) {
                music = new GreenfootSound(file);
                music.setVolume(musicVolume);
                musicName = file;
            }
            music.playLoop();
        } catch (Exception e) {
            music = null;
            musicName = null;
        }
    }

    /** Choose one file at random, e.g. Sfx.play(Sfx.pick(Sfx.HURT, Sfx.HURT_2)). */
    public static String pick(String... files) {
        return files[Greenfoot.getRandomNumber(files.length)];
    }

    /**
     * Footsteps with an explicit sound file. Call every frame; starts the loop when moving,
     * stops it when not. Swaps the file automatically if the world type changes.
     */
    public static void walkingFile(boolean moving, String file) {
        try {
            if (moving) {
                lastWalkCall = System.currentTimeMillis();
                // Swap file if world changed
                if (walkSound == null || !walkCurrentFile.equals(file)) {
                    if (walkSound != null) { try { walkSound.stop(); } catch (Exception ignored) {} }
                    walkSound = new GreenfootSound(file);
                    walkSound.setVolume(WALK_VOLUME);
                    walkCurrentFile = file;
                }
                if (!walkSound.isPlaying()) walkSound.playLoop();
            } else {
                stopWalking();
            }
        } catch (Exception e) {
            walkSound = null;
            walkCurrentFile = "";
        }
    }

    /** Overworld map footsteps. */
    public static void walking(boolean moving, boolean onMap) {
        walkingFile(moving, onMap ? WALK_MAP : WALK);
    }

    /** Temple/ruin interior footsteps. */
    public static void walkingTemple(boolean moving) {
        walkingFile(moving, WALK_TEMPLE);
    }

    /** Backwards-compatible overload: uses walk.wav (domain default). */
    public static void walking(boolean moving) {
        walkingFile(moving, WALK);
    }

    public static void stopWalking() {
        try {
            if (walkSound != null && walkSound.isPlaying()) walkSound.stop();
        } catch (Exception e) {
            walkSound = null;
        }
    }

    /**
     * 8-bit "talking" blip for one typed letter of a dialogue line. Same speaker = same voice:
     * Raden is low, Dyah is high, and every other character gets a voice from their name.
     * Each voice has two slightly different blips (a / b), picked at random, so it does not sound robotic.
     */
    public static void talk(String speaker) {
        int voice;
        if (speaker.contains("Raden")) voice = 0;        // deep
        else if (speaker.contains("Dyah")) voice = 2;    // higher
        else voice = (Math.abs(speaker.hashCode()) % 2 == 0) ? 1 : 3;
        play("talk" + voice + (Greenfoot.getRandomNumber(2) == 0 ? "a" : "b") + ".wav");
    }

    public static void stopMusic() {
        stopWalking();
        try {
            if (music != null) music.stop();
        } catch (Exception e) {
            // ignore
        }
        music = null;
        musicName = null;
    }
}
