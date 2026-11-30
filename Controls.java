import greenfoot.*;
import java.util.*;

/**
 * Controls - ONE place that answers "is this key down?" for the whole game.
 *
 * The game used to ask Greenfoot directly: Greenfoot.isKeyDown("e").
 * Now it asks Controls.isDown("e"). The answer is YES if the real keyboard key is down
 * OR if an on-screen touch button that stands for that key is being held (see DPad and TouchButton).
 * So the keyboard and the touch buttons both work, and the rest of the game does not care which.
 *
 * Two kinds of input are handled:
 *   - "held" keys   (walking, E, Q, SPACE ...)      -> isDown(key)
 *   - "typed" keys  (the number keys in the puzzles) -> readKey(), a replacement for Greenfoot.getKey()
 *
 * WHY keys EXPIRE: a touch button keeps renewing its key every frame while a finger is on it.
 * If the world changes while a finger is down, the button disappears and stops renewing,
 * so the key simply times out after a fraction of a second (no "stuck key" bug).
 */
public class Controls {

    private static final long HOLD_MS = 120;                       // a held virtual key stays down this long after its last refresh
    private static final Map<String, Long> heldUntil = new HashMap<String, Long>();
    private static final LinkedList<String> typed = new LinkedList<String>();

    /** True while the real key is down or a touch button is holding it. */
    public static boolean isDown(String key) {
        if (Greenfoot.isKeyDown(key)) return true;
        Long until = heldUntil.get(key);
        return until != null && until > System.currentTimeMillis();
    }

    /** Called every frame by a touch button that is being pressed. */
    public static void hold(String key) {
        heldUntil.put(key, System.currentTimeMillis() + HOLD_MS);
    }

    /** A touch button "types" a key once (used for the puzzle number pad). */
    public static void type(String key) {
        typed.add(key);
    }

    /** Replacement for Greenfoot.getKey(): a real key press first, otherwise a touch-typed key, otherwise null. */
    public static String readKey() {
        String real = Greenfoot.getKey();
        if (real != null) return real;
        return typed.isEmpty() ? null : typed.removeFirst();
    }
}
