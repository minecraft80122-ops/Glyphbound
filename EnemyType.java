import greenfoot.*;

/**
 * EnemyType - an ENUM holding the stats of every kind of enemy (data only).
 *
 * Attack pattern letters (repeats forever, the next move is shown above the enemy):
 *   A = attack     H = heavy attack (double damage)     D = defend (gain block)
 *
 * Bosses also have a SHIELD: normal hits only chip it (25%), but KOMBO hits and
 * glyph powers hit it at full strength. When it breaks, the boss is stunned for a turn.
 * (These numbers were tuned with a quick simulation: change them to make the game easier/harder.)
 */
public enum EnemyType {

    //          name              hp  atk def pattern  shield boss
    // NOTE: Prajurit/Penembak attack was lowered by 1 (7->6, 6->5) when the glyph meter was slowed down.
    PRAJURIT   ("Prajurit",       24, 6,  5,  "AAD",   0,     false),
    PENEMBAK   ("Penembak",       16, 5,  0,  "AAH",   0,     false),
    POCONG     ("Pocong",         24, 6,  5,  "AAD",   0,     false),
    KUNTILANAK ("Kuntilanak",     16, 5,  0,  "AAH",   0,     false),
    WAYANG     ("Wayang",         20, 6,  3,  "AAH",   0,     false),
    BUTO_IJO   ("Buto Ijo",       50, 14, 8, "AAHD",  28,    true),
    GENDERUWO  ("Genderuwo",      50, 10, 5,  "AHAD",  24,    true),
    RANGDA     ("Rangda",         50, 12, 8, "AAHD",  32,    true),
    NAGA_TIRTA ("Naga Tirta",     100, 14, 8, "AAHD",  28,    true),
    GARUDA     ("Garuda Surya",   50, 10, 5,  "AHAD",  24,    true),
    MACAN      ("Macan Bayangan", 50, 12, 8, "AAHD",  32,    true),
    KAPTEN     ("Kapten Armada",  50, 13, 8, "AHAD",  34,    true);   // FINAL BOSS (Portuguese Fort)

    public final String displayName;
    public final int maxHp;
    public final int attack;
    public final int defense;
    public final String pattern;
    public final int shield;
    public final boolean boss;

    private EnemyType(String displayName, int maxHp, int attack, int defense, String pattern,
                      int shield, boolean boss) {
        this.displayName = displayName;
        this.maxHp = maxHp;
        this.attack = attack;
        this.defense = defense;
        this.pattern = pattern;
        this.shield = shield;
        this.boss = boss;
    }
}
