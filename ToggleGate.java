import greenfoot.*;

/**
 * ToggleGate - a gate that can open and close multiple times (used by levers).
 * When closed it acts as an Obstacle; when open it is removed from the obstacle list
 * by becoming transparent and non-blocking (we keep the actor for visual feedback).
 */
public class ToggleGate extends Obstacle {

    private boolean open = false;
    private final int w, h;
    private final Color wallColor;
    private final String label;

    public ToggleGate(int w, int h, Color wallColor, String label) {
        this.w = w;
        this.h = h;
        this.wallColor = wallColor;
        this.label = label;
        redraw();
    }

    public boolean isOpen() { return open; }

    public void setOpen(boolean value) {
        if (open == value) return;
        open = value;
        Sfx.play(Sfx.GATE);
        redraw();
        World world = getWorld();
        if (world != null) {
            world.addObject(new FloatingText(open ? (label + " terbuka") : (label + " tertutup"),
                    16, open ? new Color(120, 255, 140) : new Color(255, 120, 100)),
                    getX(), getY() - 30);
        }
    }

    public void toggle() {
        setOpen(!open);
    }

    /** Open gates do not block movement. */
    public boolean blocksMovement() {
        return !open;
    }

    private void redraw() {
        String file = (Math.max(w, h) >= 95) ? "door_big.png" : "door_small.png";
        GreenfootImage g = new GreenfootImage(file);
        g.scale(w, h);
        if (open) {
            g.setTransparency(45);
        }
        setImage(g);
    }
}
