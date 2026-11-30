import greenfoot.*;
import java.util.ArrayList;
import java.util.List;

/**
 * GameState - data shared by the WHOLE game (all static, so no "new GameState()").
 *
 * Game flow:
 *   Title -> Intro cutscene (8 scenes: text 5s + picture 3s) -> OVERWORLD (MyWorld) --enter a domain gate-->
 *        temple puzzle level -> boss battle -> short story page -> back to OVERWORLD
 *   The overworld is made of 5 maps (see MapArea). After all 3 glyphs are collected the Portuguese fort opens.
 *
 * buildStage() is a FACTORY METHOD: give it a stage number, get the right World object.
 */
public class GameState {

    /**
     * Developer tools switch. true = the C / V collision-box overlay (CollisionDebug) works
     * in the map and temples (kept ON on purpose by the team). false = hide it from players.
     */
    public static final boolean DEV_TOOLS = true;

    /**
     * Touch controls switch. true = on-screen buttons (walk pad, action buttons, puzzle number pad)
     * and "tap the screen to continue" on story screens. The keyboard keeps working either way.
     * Set it to false if you only want keyboard + mouse on a PC.
     */
    public static final boolean TOUCH_CONTROLS = false;

    public static final int WIDTH = 800;
    public static final int HEIGHT = 500;

    // ---- stage numbers ----
    public static final int STAGE_TITLE = 0;
    public static final int STAGE_INTRO = 1;
    public static final int STAGE_TIRTA_EXPLORE = 2;    // Northern Domain
    public static final int STAGE_TIRTA_BATTLE = 3;
    public static final int STAGE_STORY_1 = 4;
    public static final int STAGE_SURYA_EXPLORE = 5;    // Eastern Domain
    public static final int STAGE_SURYA_BATTLE = 6;
    public static final int STAGE_STORY_2 = 7;
    public static final int STAGE_WATU_EXPLORE = 8;     // Western Domain
    public static final int STAGE_WATU_BATTLE = 9;
    public static final int STAGE_ENDING = 10;
    public static final int STAGE_OVERWORLD = 11;
    public static final int STAGE_STORY_3 = 12;
    public static final int STAGE_FINAL_BATTLE = 13;    // Portuguese fort boss (north map)

    // ---- card battle data: the party's health and the deck (survive between fights) ----
    // Party HP. Raised from 60 to 72 when the glyph meter was slowed down (see CATATAN_PERUBAHAN.md):
    // the glyph used to heal/shield you every ~2 turns, so without it the party needs a bit more buffer.
    public static int maxHp = 72;
    public static int hp = 72;
    public static ArrayList<Card> deck = new ArrayList<Card>();

    /** Start a new game: full health and the starting deck. */
    public static void resetCards() {
        maxHp = 72;
        hp = 72;
        deck.clear();
        for (int i = 0; i < 3; i++) deck.add(Card.tebas());
        for (int i = 0; i < 3; i++) deck.add(Card.tangkis());
        for (int i = 0; i < 3; i++) deck.add(Card.panah());
        deck.add(Card.hantamBerat());
        deck.add(Card.hujanPanah());
        deck.add(Card.jamu());
    }

    /** Lets a BattleWorld be started directly (right-click > new BattleWorld(...)) for testing. */
    public static void ensureDeck() {
        if (deck.isEmpty()) resetCards();
    }

    // ---- collected glyphs ----
    private static List<Element> glyphs = new ArrayList<Element>();

    // ---- where the hero reappears on the overworld: WHICH map and where on it (in MAP pixels) ----
    private static MapArea returnArea = MapArea.TOWN;
    private static double returnX = 771;
    private static double returnY = 440;

    /** The Portuguese fort (final fight) only opens when this many glyphs are collected. */
    public static final int GLYPHS_FOR_PORT = 3;

    public static void reset() {
        resetCards();
        glyphs.clear();
        returnArea = MapArea.TOWN;
        returnX = 771;
        returnY = 440;
    }

    public static void addGlyph(Element e) {
        if (!glyphs.contains(e)) glyphs.add(e);
    }

    public static boolean hasGlyph(Element e) {
        return glyphs.contains(e);
    }

    public static int glyphCount() {
        return glyphs.size();
    }

    public static void setReturnPoint(MapArea area, double x, double y) {
        returnArea = area;
        returnX = x;
        returnY = y;
    }

    public static MapArea getReturnArea() { return returnArea; }

    public static double getReturnX() { return returnX; }

    public static double getReturnY() { return returnY; }

    public static World buildStage(int stage) {
        switch (stage) {
            case STAGE_INTRO:
                // The opening cutscene (text + picture for 8 scenes), then straight to the map.
                return new IntroWorld(STAGE_OVERWORLD);

            case STAGE_OVERWORLD:
                return new MyWorld();          // appears on the map (and spot) we last left

            case STAGE_TIRTA_EXPLORE:
                return new TirtaAmertaWorld(STAGE_TIRTA_BATTLE);
            case STAGE_TIRTA_BATTLE:
                return new BattleWorld(STAGE_TIRTA_BATTLE, Element.AIR, STAGE_STORY_1);
            case STAGE_STORY_1:
                return new StoryWorld("GLIF AIR DIDAPAT", new String[]{
                    "Buto Ijo telah ditaklukkan,",
                    "dan Glif Air bersinar di tangan Raden.",
                    "",
                    "Kembalilah ke Pusat Kota dan carilah",
                    "candi lain yang menyimpan Glif berikutnya."
                }, STAGE_OVERWORLD);

            case STAGE_SURYA_EXPLORE:
                return new SuryaKenconoWorld(STAGE_SURYA_BATTLE);
            case STAGE_SURYA_BATTLE:
                return new BattleWorld(STAGE_SURYA_BATTLE, Element.SURYA, STAGE_STORY_2);
            case STAGE_STORY_2:
                return new StoryWorld("GLIF SURYA DIDAPAT", new String[]{
                    "Genderuwo jatuh, dan Menara Surya Kencana kembali terang.",
                    "",
                    "Cahaya Glif menghangatkan tangan Dyah.",
                    "Kembalilah ke peta dan teruskan perjalanan."
                }, STAGE_OVERWORLD);

            case STAGE_WATU_EXPLORE:
                return new WatuLengkaraWorld(STAGE_WATU_BATTLE);
            case STAGE_WATU_BATTLE:
                return new BattleWorld(STAGE_WATU_BATTLE, Element.BAYANGAN, STAGE_STORY_3);
            case STAGE_STORY_3:
                return new StoryWorld("GLIF BAYANGAN DIDAPAT", new String[]{
                    "Rangda lenyap menjadi kabut,",
                    "meninggalkan Glif yang berdenyut gelap.",
                    "",
                    "Tiga Glif sudah lengkap?",
                    "Segel di Benteng Portugis (jalan utara) menunggu."
                }, STAGE_OVERWORLD);

            case STAGE_FINAL_BATTLE:
                // The Portuguese fort: the last fight. Area is only used for the palette; the
                // 'true' switches on the final-battle rules (see BattleWorld).
                return new BattleWorld(STAGE_FINAL_BATTLE, Element.AIR, STAGE_ENDING, true);

            case STAGE_ENDING:
                // The finale: two story pictures, then the credits (see EndingWorld).
                return new EndingWorld();

            default:
                return new TitleWorld();
        }
    }
}
