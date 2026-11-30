import greenfoot.*;
import java.util.*;

/**
 * TouchHud - puts the on-screen touch controls into a world.
 *
 * A world only needs ONE line, for example TouchHud.addMapControls(this).
 * Where every button stands is decided here, in one place, so the layout is easy to tweak.
 * If GameState.TOUCH_CONTROLS is false nothing is added at all.
 */
public class TouchHud {

    /** The village map: walk pad + talk (E), switch hero (Q), deck screen (TAB). */
    public static void addMapControls(World w) {
        if (!GameState.TOUCH_CONTROLS) return;
        w.addObject(new DPad(), 85, 390);
        w.addObject(new TouchButton("BICARA", "e", 72, false), 735, 405);
        w.addObject(new TouchButton("GANTI", "q", 56, false), 648, 440);
        w.addObject(new TouchButton("DEK", "tab", 56, false), 735, 332);
    }

    /** The temples: walk pad + action (SPACE), switch hero (Q), hint (H), restart level (R). */
    public static void addTempleControls(World w) {
        if (!GameState.TOUCH_CONTROLS) return;
        w.addObject(new DPad(), 85, 390);
        w.addObject(new TouchButton("AKSI", "space", 72, false), 735, 405);
        w.addObject(new TouchButton("GANTI", "q", 56, false), 648, 440);
        w.addObject(new TouchButton("HINT", "h", 50, false), 735, 332);
        w.addObject(new TouchButton("ULANG", "r", 50, false), 662, 368);
    }

    /**
     * A row of number buttons 1..count for the battle puzzles (they are played with the number keys).
     * Returns the buttons so the battle world can remove them when the puzzle is over.
     */
    public static List<TouchControl> addNumberPad(World w, int count) {
        List<TouchControl> pad = new ArrayList<TouchControl>();
        if (!GameState.TOUCH_CONTROLS) return pad;
        int size = 44, gap = 6;
        int total = count * size + (count - 1) * gap;
        int x = GameState.WIDTH / 2 - total / 2 + size / 2;
        for (int i = 1; i <= count; i++) {
            TouchButton b = new TouchButton("" + i, "" + i, size, true);
            w.addObject(b, x, 190);
            pad.add(b);
            x += size + gap;
        }
        return pad;
    }
}
