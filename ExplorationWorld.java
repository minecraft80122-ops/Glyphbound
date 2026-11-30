import greenfoot.*;

/**
 * ExplorationWorld - ABSTRACT parent of the three exploration levels.
 *
 * It contains everything the levels have in common (background, HUD, helper
 * methods to place walls/water/crates, the glyph flag). Each child level only
 * has to say WHAT to place and WHERE by implementing buildLevel().
 *
 * This is the "don't repeat yourself" (DRY) principle in action: instead of
 * copy-pasting 100 lines into 3 files, we write them once here.
 */
public abstract class ExplorationWorld extends World {

    private Element area;                // which temple are we in?
    private int nextStage;               // stage to load when the portal is entered
    private boolean glyphCollected = false;
    private Label hudCharacter;          // top-left text showing the active hero
    private boolean rWasDown = true;     // true at the start: a held R from the last restart must not fire again

    public ExplorationWorld(Element area, int nextStage) {
        super(GameState.WIDTH, GameState.HEIGHT, 1);
        this.area = area;
        this.nextStage = nextStage;

        // Background picture + a dark strip at the top so the HUD text is readable.
        setBackground(Scenery.create(area, GameState.WIDTH, GameState.HEIGHT));
        getBackground().setColor(new Color(0, 0, 0, 150));
        getBackground().fillRect(0, 0, GameState.WIDTH, 36);

        // Actors listed first are drawn ON TOP of those listed later.
        setPaintOrder(FloatingText.class, HintPanel.class, TouchControl.class, Label.class, CollisionDebug.class, SlashEffect.class, Arrow.class,
                Explorer.class, ShapeToken.class, Boat.class, Glyph.class, Portal.class, Obstacle.class);

        addObject(new Explorer(), 60, 300);              // the hero starts at the left

        // NOTE: calling an abstract method from a constructor works (the child's
        // version runs), but the child's own fields aren't ready yet. So the
        // children below deliberately don't use any fields of their own.
        buildLevel();
        CollisionDebug.loadTempleOverrides(this);

        // Developer overlay: C = show collision boxes, V = edit them (see CollisionDebug).
        // Only added when GameState.DEV_TOOLS is true, so players never trigger it by accident.
        if (GameState.DEV_TOOLS) addObject(new CollisionDebug(), GameState.WIDTH / 2, GameState.HEIGHT / 2);

        // Title is shown by HintPanel in each level; keep only active character + controls.
        hudCharacter = new Label("Aktif: RADEN", 16, new Color(255, 120, 120));
        addObject(hudCharacter, 70, 50);
        addObject(new Label("WASD gerak  SPACE aksi  Q ganti  H petunjuk  R ulang", 13, Color.WHITE), 560, 50);
        TouchHud.addTempleControls(this);                  // on-screen walk pad + buttons (GameState.TOUCH_CONTROLS)
        addObject(new SettingsButton(), 28, 78);
    }

    /** Runs every frame. Press R to restart the level if a crate gets stuck. */
    public void act() {
        Sfx.music(Sfx.MUSIC_CALM);
        boolean rDown = Controls.isDown("r");
        if (rDown && !rWasDown) {                              // only on a fresh PRESS, not while held
            // The exploration stage number is always exactly one less than its battle stage.
            Greenfoot.setWorld(GameState.buildStage(nextStage - 1));
        }
        rWasDown = rDown;
    }

    /** Each level fills the world with its own puzzle layout. */
    protected abstract void buildLevel();

    // ---------------------------------------------------------------- HUD & state
    public void setHudCharacter(boolean isRaden) {
        if (isRaden) {
            hudCharacter.setText("Aktif: RADEN");
        } else {
            hudCharacter.setText("Aktif: DYAH");
        }
    }

    /** Called by Glyph when the hero touches it. */
    public void glyphCollected(Element e) {
        glyphCollected = true;
        GameState.addGlyph(e);
        Sfx.play(Sfx.PICKUP);
        Sfx.play(Sfx.GLYPH_READY);
        addObject(new FloatingText(e.getDisplayName() + " didapat! Masuki gerbang cahaya", 22, e.getColor()),
                GameState.WIDTH / 2, 200);
        addObject(new GlyphBlast(e.getColor()), GameState.WIDTH / 2, 300);
        addObject(new GlyphBlast(Color.WHITE), GameState.WIDTH / 2, 240);
    }

    public boolean isGlyphCollected() {
        return glyphCollected;
    }

    public int getNextStage() {
        return nextStage;
    }

    protected Element getArea() {
        return area;
    }

    // ---------------------------------------------------------------- level-building helpers
    // 'protected' = visible to this class and its children, hidden from everyone else.

    protected void addWall(int cx, int cy, int w, int h) {
        addObject(new Wall(w, h, Scenery.wallColor(area)), cx, cy);
    }

    /**
     * A vertical wall at column x spanning the whole floor, except for a gap
     * between y=gapTop and y=gapBottom (we build it from a top and a bottom block).
     */
    protected void addWallWithGap(int x, int gapTop, int gapBottom) {
        int topH = gapTop - Scenery.DUNGEON_TOP;
        addWall(x, Scenery.DUNGEON_TOP + topH / 2, 30, topH);
        int bottomH = getHeight() - gapBottom;
        addWall(x, gapBottom + bottomH / 2, 30, bottomH);
    }

    protected void addWater(int cx, int cy, int w, int h) {
        addObject(new Water(w, h), cx, cy);
    }

    protected void addCrate(int x, int y) {
        addObject(new Crate(), x, y);
    }

    protected void addBarricade(int x, int y) {
        addObject(new Barricade(30, 140), x, y);          // exactly fills a 140px gap
    }

    /**
     * An "ARROW SEAL" - a puzzle that ONLY Dyah can solve.
     *
     * It builds, at column x: a wall with a 140px doorway, a Gate that fills the doorway, and
     * (in the narrow corridor just LEFT of the wall) a Target on the back wall behind a strip of
     * water. Nobody can walk to the Target (water blocks walking), but arrows fly over water,
     * so Dyah can shoot it from below. Hit it and the Gate opens for good.
     *
     * The corridor is 50px wide: it must sit between two walls, exactly 'x - 40' (centre).
     */
    protected void addArrowSeal(int x) {
        addArrowSeal(x, 160, 320, x - 44);
    }

    protected void addArrowSeal(int x, int gapTop, int gapBottom, int targetX) {
        addWallWithGap(x, gapTop, gapBottom);
        Gate gate = addGate(x, (gapTop + gapBottom) / 2, 38, gapBottom - gapTop);
        addWater(targetX, 128, 48, 32);                      // blocks walking to the target
        addTarget(targetX, 82, gate);                        // on the back wall, above the water
    }

    /** Creates a gate AND returns it, so a Target can be linked to it. */
    protected Gate addGate(int x, int y) {
        return addGate(x, y, 38, 140);
    }

    protected Gate addGate(int x, int y, int w, int h) {
        Gate gate = new Gate(w, h, Scenery.wallColor(area));
        addObject(gate, x, y);
        return gate;
    }

    protected void addTarget(int x, int y, Gate gate) {
        addObject(new Target(gate), x, y);
    }

    protected void addGlyph(Element e, int x, int y) {
        addObject(new Glyph(e), x, y);
    }

    protected void addPortal(Element e, int x, int y) {
        addObject(new Portal(e), x, y);
    }

    /** A small hint text on the floor (acts like a signpost). */
    protected void addSign(String text, int x, int y) {
        addObject(new Label(text, 15, Color.WHITE), x, y);
    }
}
