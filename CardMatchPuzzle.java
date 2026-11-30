import greenfoot.*;

/**
 * Glyph puzzle 1 (AIR): classic card pair-matching memory. Keys 1-6 flip cards.
 *
 * Fair pacing:
 *  - at the start of every round ALL cards are shown face-up for a moment (memorise them!),
 *  - the timer is FROZEN while cards are being previewed / a wrong pair is shown,
 *  - only 2 rounds are needed, and each round is 3 pairs.
 */
public class CardMatchPuzzle extends GlyphPuzzle {

    // ---- tuning knobs (frames; about 60 frames = 1 second) ----
    private static final int ROUNDS_NEEDED = 2;
    private static final int PEEK_FRAMES = 110;        // preview time at the start of a round
    private static final int MISMATCH_FRAMES = 55;     // how long a wrong pair stays visible
    private static final int ROUND_PAUSE = 40;         // pause after a finished round
    private static final int TIME_LIMIT = 1500;        // about 25 seconds of real "thinking" time

    private int[] values = new int[6];                 // 0,0,1,1,2,2 shuffled
    private boolean[] revealed = new boolean[6];
    private boolean[] matched = new boolean[6];
    private int firstPick = -1;
    private int secondPick = -1;
    private int hideTimer = 0;
    private int peekTimer = 0;
    private int roundPause = 0;
    private int roundsDone = 0;

    protected int touchKeys() {
        return 6;                                      // this puzzle uses the keys 1-6
    }

    public CardMatchPuzzle() {
        super(Element.AIR, "Cocokkan pasangan kartu! (tombol 1-6 atau klik)", TIME_LIMIT);
        startRound();
    }

    private void startRound() {
        values[0] = 0; values[1] = 0;
        values[2] = 1; values[3] = 1;
        values[4] = 2; values[5] = 2;
        for (int i = 0; i < 20; i++) {                 // shuffle by swapping random pairs
            int a = Greenfoot.getRandomNumber(6);
            int b = Greenfoot.getRandomNumber(6);
            int tmp = values[a];
            values[a] = values[b];
            values[b] = tmp;
        }
        for (int i = 0; i < 6; i++) {
            revealed[i] = true;                        // show everything for the preview
            matched[i] = false;
        }
        firstPick = -1;
        secondPick = -1;
        hideTimer = 0;
        peekTimer = PEEK_FRAMES;
    }

    @Override
    protected boolean timerRunning() {
        return peekTimer == 0 && hideTimer == 0 && roundPause == 0;
    }

    @Override
    protected void updatePuzzle(String key) {
        if (peekTimer > 0) {                           // memorise phase
            peekTimer--;
            if (peekTimer == 0) {
                for (int i = 0; i < 6; i++) revealed[i] = false;   // flip everything face-down
            }
            return;
        }
        if (roundPause > 0) {                          // short pause so you can see the finished board
            roundPause--;
            if (roundPause == 0) startRound();
            return;
        }
        if (hideTimer > 0) {                           // a wrong pair is visible
            hideTimer--;
            if (hideTimer == 0) {
                if (firstPick >= 0) revealed[firstPick] = false;
                if (secondPick >= 0) revealed[secondPick] = false;
                firstPick = -1;
                secondPick = -1;
            }
            return;
        }

        if (key == null) return;
        int pick = -1;
        if (key.length() == 1 && key.charAt(0) >= '1' && key.charAt(0) <= '6') {
            pick = key.charAt(0) - '1';
        }
        if (pick < 0 || matched[pick] || revealed[pick]) return;

        revealed[pick] = true;
        if (firstPick < 0) {
            firstPick = pick;
            Sfx.play(Sfx.CLICK);
            return;
        }
        secondPick = pick;
        if (values[firstPick] == values[secondPick]) {
            matched[firstPick] = true;                 // a pair!
            matched[secondPick] = true;
            firstPick = -1;
            secondPick = -1;
            Sfx.play(Sfx.CORRECT);
            boolean all = true;
            for (boolean m : matched) if (!m) all = false;
            if (all) {
                roundsDone++;
                if (roundsDone >= ROUNDS_NEEDED) {
                    finish(true);
                } else {
                    roundPause = ROUND_PAUSE;
                }
            }
        } else {
            hideTimer = MISMATCH_FRAMES;               // show the wrong pair for a moment
            penalty(20);
        }
    }

    @Override
    protected void drawContent(GreenfootImage img) {
        String[] symbols = {"A", "B", "C"};
        Color[] colors = {
            new Color(70, 160, 255),
            new Color(255, 180, 60),
            new Color(120, 220, 140)
        };
        for (int i = 0; i < 6; i++) {
            int col = i % 3;
            int row = i / 3;
            int cx = 75 + col * 100;   // wider panel: spread cards out more
            int cy = 50 + row * 52;

            if (matched[i] || revealed[i]) {
                img.setColor(colors[values[i]]);
                img.fillRect(cx - 32, cy - 18, 64, 36);
                drawText(img, symbols[values[i]], 20, Color.WHITE, cx, cy - 10);
            } else {
                img.setColor(new Color(50, 55, 80));
                img.fillRect(cx - 32, cy - 18, 64, 36);
                img.setColor(new Color(120, 130, 160));
                img.drawRect(cx - 32, cy - 18, 63, 35);
                drawText(img, "" + (i + 1), 18, new Color(180, 190, 210), cx, cy - 10);
            }
        }
        drawText(img, "Putaran " + Math.min(roundsDone + 1, ROUNDS_NEEDED) + " / " + ROUNDS_NEEDED,
                 14, Color.WHITE, 370, 50);
        drawText(img, peekTimer > 0 ? "Hafalkan!" : "", 16, element.getColor(), 370, 72);
    }

    /** Map a world-space click onto card index 0-5; returns "1"-"6" or null. */
    @Override
    protected String keyForClick(int wx, int wy) {
        // Puzzle panel is centred at getX(),getY() in the world
        int panelLeft = getX() - W / 2;
        int panelTop  = getY() - H / 2;
        int rx = wx - panelLeft;
        int ry = wy - panelTop;
        for (int i = 0; i < 6; i++) {
            int col = i % 3;
            int row = i / 3;
            int cx = 75 + col * 100;
            int cy = 50 + row * 52;
            if (rx >= cx - 32 && rx <= cx + 32 && ry >= cy - 18 && ry <= cy + 18) {
                return "" + (i + 1);
            }
        }
        return null;
    }
}
