import greenfoot.*;

/**
 * GlyphPuzzle - ABSTRACT parent of the quick puzzles you solve in the middle of a fight.
 *
 * The parent handles what ALL puzzles share: the panel, the title, the countdown timer bar,
 * reading the keyboard, the "get ready" countdown, the success / fail banner, and telling
 * the BattleWorld when it is over. Each child puzzle only implements two methods:
 *     updatePuzzle(key)   - the RULES (what happens when a key is pressed)
 *     drawContent(img)    - the LOOK of the middle of the panel
 *
 * The enemies do NOT act while a puzzle is open (BattleWorld is in the PUZZLE state), so you
 * can think calmly. The only pressure is the timer bar.
 *
 * PACING (this is what makes the puzzle feel fair instead of "too fast"):
 *   1. READY phase   - a 3-2-1 countdown first, timer frozen, keys ignored.
 *   2. PLAY phase    - the timer bar drains. A child can FREEZE the timer while it is
 *                      showing something the player must only watch (see timerRunning()).
 *   3. RESULT phase  - "BERHASIL!" / "GAGAL!" stays on screen for a moment before the
 *                      fight continues, so the player sees what happened.
 */
public abstract class GlyphPuzzle extends Actor {

    protected static final int W = 460;
    protected static final int H = 165;

    private static final int READY_FRAMES = 90;      // 3-2-1 countdown (30 frames per number)
    private static final int RESULT_FRAMES = 55;     // how long the result banner stays

    protected final Element element;
    protected int timeLeft;                          // frames remaining (only drains while timerRunning())
    private final int timeLimit;
    private int age = 0;                             // frames since the puzzle appeared
    private int flash = 0;                           // frames left of the red "mistake" flash
    private boolean finished = false;
    private boolean success = false;
    private int resultTimer = 0;
    private GreenfootImage titleImage;

    public GlyphPuzzle(Element element, String title, int timeLimit) {
        this.element = element;
        this.timeLimit = timeLimit;
        this.timeLeft = timeLimit;
        titleImage = new GreenfootImage(title, 15, Color.WHITE, new Color(0, 0, 0, 0));
        // PITFALL (important Java lesson): we must NOT call paintPanel() here!
        // paintPanel() calls the child's drawContent(), but while THIS constructor runs
        // the child's own fields (like 'sequence') do not exist yet -> NullPointerException.
        // Instead, the first act() call paints the panel, when everything is ready.
    }

    public void act() {
        age++;

        // ---- RESULT phase ----
        if (finished) {
            resultTimer--;
            paintPanel();
            if (resultTimer <= 0) {
                ((BattleWorld) getWorld()).puzzleFinished(success);   // the world removes us
            }
            return;
        }

        String key = Controls.readKey();             // always read it, so old presses don't pile up

        // ---- READY phase ----
        if (age <= READY_FRAMES) {
            paintPanel();
            return;
        }

        // ---- Mouse click -> simulate key press if click lands on a card cell ----
        if (Greenfoot.mousePressed(null)) {
            MouseInfo m = Greenfoot.getMouseInfo();
            if (m != null) {
                String clickKey = keyForClick(m.getX(), m.getY());
                if (clickKey != null) key = clickKey;
            }
        }

        // ---- PLAY phase ----
        updatePuzzle(key);                           // child's rules (may call finish())
        if (finished) {
            paintPanel();
            return;
        }
        if (timerRunning()) timeLeft--;
        if (flash > 0) flash--;
        if (timeLeft <= 0) {
            finish(false);                           // out of time
        }
        paintPanel();
    }

    /** Child puzzles call this when solved (true) or failed (false). */
    protected void finish(boolean success) {
        if (finished) return;
        finished = true;
        this.success = success;
        resultTimer = RESULT_FRAMES;
        Sfx.play(success ? Sfx.CORRECT : Sfx.WRONG);
    }

    /** Subtract time as a penalty for mistakes (and flash the panel red). */
    protected void penalty(int frames) {
        timeLeft -= frames;
        flash = 14;
        Sfx.play(Sfx.WRONG);
    }

    /**
     * Should the timer bar drain right now? Default: yes.
     * A child overrides this to return false while it is only DEMONSTRATING something
     * (e.g. the cubes lighting up), so the player is never punished for just watching.
     */
    protected boolean timerRunning() {
        return true;
    }

    // ---- child classes implement these two ----
    protected abstract void updatePuzzle(String key);

    /**
     * Override in child puzzles to map a click position (world coords) to a key string.
     * Default: null (no click mapping). Called only during the PLAY phase.
     */
    protected String keyForClick(int wx, int wy) {
        return null;
    }

    /** How many number buttons (1..n) the on-screen number pad shows for this puzzle. */
    protected int touchKeys() {
        return 9;
    }

    protected abstract void drawContent(GreenfootImage img);

    // ---- drawing shared by every puzzle ----
    private void paintPanel() {
        GreenfootImage img = new GreenfootImage(W, H);
        img.setColor(new Color(15, 15, 25, 235));
        img.fillRect(0, 0, W, H);
        img.setColor(flash > 0 ? new Color(230, 70, 70) : element.getColor());
        img.drawRect(0, 0, W - 1, H - 1);
        img.drawRect(1, 1, W - 3, H - 3);
        img.drawImage(titleImage, (W - titleImage.getWidth()) / 2, 6);   // centred title

        drawContent(img);                                                 // child's part

        // Time bar at the bottom.
        double fraction = Math.max(0, (double) timeLeft / timeLimit);
        img.setColor(new Color(60, 60, 60));
        img.fillRect(10, H - 14, W - 20, 6);
        img.setColor(fraction > 0.3 ? element.getColor() : new Color(230, 70, 70));
        img.fillRect(10, H - 14, (int) ((W - 20) * fraction), 6);

        // Overlays for the READY and RESULT phases.
        if (finished) {
            img.setColor(new Color(0, 0, 0, 150));
            img.fillRect(2, 24, W - 4, H - 40);
            drawText(img, success ? "BERHASIL!" : "GAGAL!", 38,
                    success ? new Color(140, 255, 160) : new Color(255, 100, 100), W / 2, 36);
        } else if (age <= READY_FRAMES) {
            int number = 3 - (age - 1) / 30;                              // 3, 2, 1
            img.setColor(new Color(0, 0, 0, 150));
            img.fillRect(2, 24, W - 4, H - 40);
            drawText(img, "Bersiap...", 16, Color.WHITE, W / 2, 34);
            drawText(img, "" + number, 36, element.getColor(), W / 2, 54);
        }
        setImage(img);
    }

    /** Helper for children: write centred text at (cx, y) on the panel. */
    protected void drawText(GreenfootImage img, String text, int size, Color color, int cx, int y) {
        GreenfootImage t = new GreenfootImage(text, size, color, new Color(0, 0, 0, 0));
        img.drawImage(t, cx - t.getWidth() / 2, y);
    }
}
