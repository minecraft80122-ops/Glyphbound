import greenfoot.*;

/**
 * TouchButton - a round on-screen button that stands for one keyboard key.
 *
 *   new TouchButton("BICARA", "e", 72, false)   -> while pressed, the game sees the E key held down
 *   new TouchButton("3", "3", 44, true)         -> one tap "types" the key 3 (puzzle number pad)
 *
 * Like the DPad, it works through Controls, so no other class needs to know it exists.
 */
public class TouchButton extends TouchControl {

    private static final int MIN_HOLD_FRAMES = 4;  // a very quick tap still counts as a press for a few frames

    private final String label;
    private final String key;
    private final int size;
    private final boolean typeOnce;                // true = type the key once per tap, false = hold the key while pressed

    private boolean pressed = false;
    private boolean shownPressed = true;           // forces the first redraw
    private int holdFrames = 0;
    private long lastActTime = 0;                  // when act() last ran (to notice that the world was away)

    public TouchButton(String label, String key, int size, boolean typeOnce) {
        this.label = label;
        this.key = key;
        this.size = size;
        this.typeOnce = typeOnce;
        redraw();
    }

    public void act() {
        // If this world was not running for a moment (for example the deck screen was open),
        // the finger-up event was missed, so forget the old press.
        long now = System.currentTimeMillis();
        if (pressed && now - lastActTime > 300) pressed = false;
        lastActTime = now;

        if (Greenfoot.mousePressed(this)) {
            pressed = true;
            holdFrames = MIN_HOLD_FRAMES;
            if (typeOnce) Controls.type(key);
        }
        if (pressed) {
            if (!typeOnce) Controls.hold(key);
            if (holdFrames > 0) {
                holdFrames--;
            } else if (Greenfoot.mouseClicked(null) || Greenfoot.mouseDragEnded(null)) {
                pressed = false;                   // finger lifted
            }
        }
        if (pressed != shownPressed) redraw();
    }

    private void redraw() {
        shownPressed = pressed;
        GreenfootImage img = new GreenfootImage(size, size);
        img.setColor(pressed ? new Color(255, 215, 90, 190) : new Color(0, 0, 0, 105));
        img.fillOval(1, 1, size - 2, size - 2);
        img.setColor(new Color(255, 255, 255, pressed ? 255 : 150));
        img.drawOval(1, 1, size - 3, size - 3);
        img.drawOval(2, 2, size - 5, size - 5);

        // short labels (like "E" or "3") are drawn big, longer words smaller so they fit in the circle
        int fontSize = (label.length() <= 2) ? size * 45 / 100 : Math.max(11, size * 21 / 100);
        GreenfootImage text = new GreenfootImage(label, fontSize, pressed ? Color.BLACK : Color.WHITE, new Color(0, 0, 0, 0));
        img.drawImage(text, (size - text.getWidth()) / 2, (size - text.getHeight()) / 2);
        setImage(img);
    }
}
