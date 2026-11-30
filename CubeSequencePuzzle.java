import greenfoot.*;

/**
 * Glyph puzzle 2 (SURYA): 9 cubes in a 3x3 grid light up one after another.
 * Repeat the same order with the keys 1-9 (the numbers are printed on the cubes).
 *
 * Fair pacing:
 *  - the sequence is only 4 long and each cube stays lit for almost a second,
 *  - the timer is FROZEN while the cubes are showing (you are not punished for watching),
 *  - a mistake replays the SAME sequence, so you can learn it.
 */
public class CubeSequencePuzzle extends GlyphPuzzle {

    // ---- tuning knobs (frames; about 60 frames = 1 second) ----
    private static final int SEQ_LEN = 4;        // how many cubes to remember
    private static final int STEP = 60;          // one cube = 60 frames (lit + a short dark gap)
    private static final int LIT = 44;           // how long it stays bright inside its step
    private static final int TIME_LIMIT = 900;   // time to ENTER the sequence (demo time is free)

    private int[] sequence;
    private boolean showing = true;
    private int showFrame = 0;
    private int playerIndex = 0;
    private int litCube = -1;
    private int litTimer = 0;

    public CubeSequencePuzzle() {
        super(Element.SURYA, "Ingat urutan kubus! Tekan angka 1-9 atau klik", TIME_LIMIT);
        sequence = new int[SEQ_LEN];
        for (int i = 0; i < SEQ_LEN; i++) {
            int cube;
            do {
                cube = Greenfoot.getRandomNumber(9);
            } while (i > 0 && cube == sequence[i - 1]);       // never the same cube twice in a row
            sequence[i] = cube;
        }
    }

    @Override
    protected boolean timerRunning() {
        return !showing;                                      // frozen during the demonstration
    }

    @Override
    protected void updatePuzzle(String key) {
        if (litTimer > 0) {
            litTimer--;
            if (litTimer == 0) litCube = -1;
        }

        if (showing) {
            showFrame++;
            int step = showFrame / STEP;
            int within = showFrame % STEP;
            if (step >= sequence.length) {
                showing = false;                              // demonstration over: your turn
                litCube = -1;
            } else {
                litCube = (within < LIT) ? sequence[step] : -1;
            }
            return;                                           // ignore keys while demonstrating
        }

        if (key == null) return;
        int pressed = -1;
        if (key.length() == 1 && key.charAt(0) >= '1' && key.charAt(0) <= '9') {
            pressed = key.charAt(0) - '1';
        }
        if (pressed < 0) return;

        litCube = pressed;
        litTimer = 14;

        if (pressed == sequence[playerIndex]) {
            playerIndex++;
            if (playerIndex >= sequence.length) {
                finish(true);
            } else {
                Sfx.play(Sfx.CLICK);
            }
        } else {
            penalty(40);
            showing = true;                                   // replay the demonstration
            showFrame = -30;                                  // (a short pause before it starts)
            playerIndex = 0;
            litCube = -1;
        }
    }

    @Override
    protected void drawContent(GreenfootImage img) {
        for (int i = 0; i < 9; i++) {
            int col = i % 3;
            int row = i / 3;
            int cx = 70 + col * 50;
            int cy = 38 + row * 24;

            boolean lit = (i == litCube);
            Color c = element.getColor();
            img.setColor(lit ? c : new Color(c.getRed() / 5, c.getGreen() / 5, c.getBlue() / 5));
            img.fillRect(cx - 16, cy - 10, 32, 20);
            img.setColor(lit ? Color.WHITE : new Color(100, 100, 120));
            img.drawRect(cx - 16, cy - 10, 31, 19);
            drawText(img, "" + (i + 1), 12, lit ? Color.WHITE : new Color(140, 140, 160), cx, cy - 6);
        }
        drawText(img, showing ? "Perhatikan..." : "Giliranmu", 14, Color.WHITE, 262, 44);
        drawText(img, showing ? "" : playerIndex + " / " + SEQ_LEN, 18, element.getColor(), 262, 64);
    }

    /** Map a click on a cube cell to key "1"-"9". */
    @Override
    protected String keyForClick(int wx, int wy) {
        if (showing) return null;    // ignore clicks during the demo phase
        int panelLeft = getX() - W / 2;
        int panelTop  = getY() - H / 2;
        int rx = wx - panelLeft;
        int ry = wy - panelTop;
        for (int i = 0; i < 9; i++) {
            int col = i % 3;
            int row = i / 3;
            int cx = 70 + col * 50;
            int cy = 38 + row * 24;
            if (rx >= cx - 16 && rx <= cx + 16 && ry >= cy - 10 && ry <= cy + 10) {
                return "" + (i + 1);
            }
        }
        return null;
    }
}
