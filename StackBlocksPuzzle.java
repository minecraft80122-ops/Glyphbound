import greenfoot.*;

/**
 * Glyph puzzle 3 (BAYANGAN): Stack blocks (the "Tower of Hanoi" with 3 blocks).
 * Move the whole stack to column 3, keeping the largest block at the bottom.
 * Keys: 1/2/3 = choose the SOURCE column, then 1/2/3 again = the DESTINATION column.
 * Only the top block of a column can be moved, and only onto a larger block or an empty column.
 *
 * The fastest solution is 7 moves. Any legal position can still be solved, so you can
 * never get "stuck" - the timer is generous and wrong moves only cost a little time.
 */
public class StackBlocksPuzzle extends GlyphPuzzle {

    private static final int TIME_LIMIT = 1500;     // about 25 seconds

    // Each column is a stack of sizes 1 (smallest) .. 3 (largest). 0 = empty slot.
    private int[][] columns = new int[3][3];
    private int selectedCol = -1;   // -1 = nothing selected yet
    private int moves = 0;

    public StackBlocksPuzzle() {
        super(Element.BAYANGAN, "Pindahkan susunan ke tiang 3! (1-3 atau klik)", TIME_LIMIT);
        columns[0][0] = 3;          // start: all blocks on column 1, largest at the bottom
        columns[0][1] = 2;
        columns[0][2] = 1;
    }

    protected int touchKeys() {
        return 3;                                      // this puzzle uses the keys 1-3 (the three columns)
    }

    private int topIndex(int col) {
        for (int r = 2; r >= 0; r--) {
            if (columns[col][r] != 0) return r;
        }
        return -1; // empty
    }

    private int topSize(int col) {
        int ti = topIndex(col);
        return ti < 0 ? 0 : columns[col][ti];
    }

    @Override
    protected void updatePuzzle(String key) {
        if (key == null) return;
        int col = -1;
        if (key.equals("1")) col = 0;
        else if (key.equals("2")) col = 1;
        else if (key.equals("3")) col = 2;
        if (col < 0) return;

        if (selectedCol < 0) {                                // step 1: choose the source
            if (topIndex(col) >= 0) {
                selectedCol = col;
                Sfx.play(Sfx.CLICK);
            }
            return;
        }

        if (selectedCol == col) {                             // same column again = cancel
            selectedCol = -1;
            return;
        }
        int fromTop = topIndex(selectedCol);
        int size = columns[selectedCol][fromTop];
        int destTopSize = topSize(col);

        if (destTopSize == 0 || destTopSize > size) {         // legal: empty column or bigger block below
            columns[selectedCol][fromTop] = 0;
            columns[col][topIndex(col) + 1] = size;           // topIndex is -1 for an empty column -> slot 0
            moves++;
            selectedCol = -1;
            Sfx.play(Sfx.CARD);
            if (columns[2][0] == 3 && columns[2][1] == 2 && columns[2][2] == 1) {
                finish(true);                                 // win: 3,2,1 stacked on column 3
            }
        } else {                                              // illegal: big block onto a small one
            penalty(20);
            selectedCol = -1;
        }
    }

    @Override
    protected void drawContent(GreenfootImage img) {
        Color[] blockColors = {
            new Color(0, 0, 0), // unused
            new Color(190, 140, 255), // size 1 small
            new Color(150, 95, 230),  // size 2
            new Color(110, 60, 190)   // size 3 large
        };
        int[] widths = {0, 28, 40, 52};

        for (int c = 0; c < 3; c++) {
            int baseX = 55 + c * 90;
            img.setColor(new Color(80, 70, 100));              // pole
            img.fillRect(baseX - 3, 30, 6, 55);
            img.setColor(new Color(60, 50, 80));               // base
            img.fillRect(baseX - 30, 82, 60, 6);

            for (int r = 0; r < 3; r++) {                      // blocks from bottom to top
                int size = columns[c][r];
                if (size == 0) continue;
                int w = widths[size];
                int y = 68 - r * 16;
                img.setColor(blockColors[size]);
                img.fillRect(baseX - w / 2, y, w, 14);
                img.setColor(Color.WHITE);
                img.drawRect(baseX - w / 2, y, w - 1, 13);
            }

            boolean sel = (c == selectedCol);
            drawText(img, "" + (c + 1), 14, sel ? Color.YELLOW : Color.WHITE, baseX, 88);
            if (sel) {
                img.setColor(new Color(255, 255, 100, 110));
                img.drawRect(baseX - 34, 28, 68, 56);
            }
        }
        // Mark the goal column so the player never has to guess where the stack must end up.
        drawText(img, "TUJUAN", 11, new Color(255, 220, 90), 55 + 2 * 90, 26);
        drawText(img, "Langkah: " + moves, 13, Color.WHITE, 280, 44);
        drawText(img, selectedCol < 0 ? "pilih asal" : "pilih tujuan", 12, new Color(200, 200, 210), 280, 62);
    }

    /** Map a click on a column area to key "1", "2", or "3". */
    @Override
    protected String keyForClick(int wx, int wy) {
        int panelLeft = getX() - W / 2;
        int panelTop  = getY() - H / 2;
        int rx = wx - panelLeft;
        int ry = wy - panelTop;
        // Each column centre is at x = 55 + c*90, hit area is ±40 wide and rows 25..90
        for (int c = 0; c < 3; c++) {
            int cx = 55 + c * 90;
            if (rx >= cx - 40 && rx <= cx + 40 && ry >= 25 && ry <= 90) {
                return "" + (c + 1);
            }
        }
        return null;
    }
}
