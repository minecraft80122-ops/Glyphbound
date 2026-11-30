import greenfoot.*;

/**
 * DPad - a round on-screen direction pad. Press and slide your finger (or mouse) on it to walk.
 *
 * It is an 8-way pad: the angle between the centre of the pad and the touch decides the
 * direction, so up-right, down-left ... all work with ONE finger.
 * It does not move anything itself. It only "holds" the arrow keys through Controls,
 * and Player / Explorer / Boat read those keys exactly as before.
 *
 * Touch screens turn a finger into a mouse (press, drag, release), so we use the mouse methods:
 *   Greenfoot.mousePressed(this)   finger went down on the pad
 *   Greenfoot.mouseDragged(this)   finger is sliding (we re-read the position)
 *   Greenfoot.mouseClicked(null) / mouseDragEnded(null)   finger went up (anywhere)
 */
public class DPad extends TouchControl {

    private static final int SIZE = 124;
    private static final int DEAD_ZONE = 14;       // touches closer to the centre than this do nothing
    private static final int MIN_HOLD_FRAMES = 4;  // a very quick tap still moves a few steps

    private boolean pressed = false;
    private int holdFrames = 0;
    private int dx = 0, dy = 0;                    // chosen direction: -1, 0 or 1 on each axis
    private int shownDx = 99, shownDy = 99;        // what the picture currently shows (99 = nothing drawn yet)
    private long lastActTime = 0;                  // when act() last ran (to notice that the world was away)

    public DPad() {
        redraw();
    }

    public void act() {
        // If this world was not running for a moment (deck screen, battle ...), the finger-up
        // event was missed. Forget the old press so the hero does not keep walking by itself.
        long now = System.currentTimeMillis();
        if (pressed && now - lastActTime > 300) {
            pressed = false;
            dx = 0;
            dy = 0;
        }
        lastActTime = now;

        if (Greenfoot.mousePressed(this)) {
            pressed = true;
            holdFrames = MIN_HOLD_FRAMES;
            aim();
        } else if (pressed && Greenfoot.mouseDragged(this)) {
            aim();
        }

        if (pressed) {
            if (dx < 0) Controls.hold("left");
            if (dx > 0) Controls.hold("right");
            if (dy < 0) Controls.hold("up");
            if (dy > 0) Controls.hold("down");

            if (holdFrames > 0) {
                holdFrames--;
            } else if (Greenfoot.mouseClicked(null) || Greenfoot.mouseDragEnded(null)) {
                pressed = false;                   // finger lifted
                dx = 0;
                dy = 0;
            }
        }
        if (dx != shownDx || dy != shownDy) redraw();
    }

    /** Turn the touch position (relative to the pad centre) into a direction. */
    private void aim() {
        MouseInfo m = Greenfoot.getMouseInfo();
        if (m == null) return;
        double rx = m.getX() - getX();
        double ry = m.getY() - getY();
        double len = Math.sqrt(rx * rx + ry * ry);
        if (len < DEAD_ZONE) {
            dx = 0;
            dy = 0;
            return;
        }
        double ux = rx / len, uy = ry / len;       // unit direction; 0.38 = cos(67.5 degrees) = 8 equal sectors
        dx = ux > 0.38 ? 1 : (ux < -0.38 ? -1 : 0);
        dy = uy > 0.38 ? 1 : (uy < -0.38 ? -1 : 0);
    }

    private void redraw() {
        shownDx = dx;
        shownDy = dy;
        GreenfootImage img = new GreenfootImage(SIZE, SIZE);
        int c = SIZE / 2;

        img.setColor(new Color(0, 0, 0, 95));
        img.fillOval(2, 2, SIZE - 4, SIZE - 4);
        img.setColor(new Color(255, 255, 255, 120));
        img.drawOval(2, 2, SIZE - 5, SIZE - 5);
        img.drawOval(3, 3, SIZE - 7, SIZE - 7);

        arrow(img, c, 14, 0, -1, dy < 0);          // up
        arrow(img, c, SIZE - 14, 0, 1, dy > 0);    // down
        arrow(img, 14, c, -1, 0, dx < 0);          // left
        arrow(img, SIZE - 14, c, 1, 0, dx > 0);    // right
        setImage(img);
    }

    /** One small triangle pointing in direction (ax, ay); brighter while that direction is active. */
    private void arrow(GreenfootImage img, int x, int y, int ax, int ay, boolean active) {
        img.setColor(active ? new Color(255, 230, 120, 255) : new Color(255, 255, 255, 170));
        int s = 9;
        int[] xs, ys;
        if (ax == 0) {                             // up or down
            xs = new int[]{x - s, x + s, x};
            ys = new int[]{y - ay * s / 2, y - ay * s / 2, y + ay * s};
        } else {                                   // left or right
            xs = new int[]{x - ax * s / 2, x - ax * s / 2, x + ax * s};
            ys = new int[]{y - s, y + s, y};
        }
        img.fillPolygon(xs, ys, 3);
    }
}
