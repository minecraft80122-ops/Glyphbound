import greenfoot.*;

/**
 * Lever - pullable switch for the Surya Kencono maze.
 * Press SPACE near it to toggle. Notifies its parent world via onLeverToggled().
 */
public class Lever extends Actor {

    private final int id;
    private boolean on = false;
    private boolean locked = false;
    private boolean spaceWasDown = false;

    public Lever(int id) {
        this.id = id;
        redraw();
    }

    public int getId() { return id; }
    public boolean isOn() { return on; }
    public boolean isLocked() { return locked; }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public void setOn(boolean value) {
        on = value;
        redraw();
    }

    public void toggle() {
        if (!on && locked) {
            Sfx.play(Sfx.WRONG);
            World w = getWorld();
            if (w != null) {
                w.addObject(new FloatingText("Semua pelat tekanan harus aktif dulu!", 16, Color.ORANGE),
                        getX(), getY() - 35);
            }
            return;
        }
        on = !on;
        Sfx.play(Sfx.LEVER);
        redraw();
        World w = getWorld();
        if (w instanceof LeverListener) {
            ((LeverListener) w).onLeverToggled(this);
        }
        if (w != null) {
            w.addObject(new FloatingText(on ? "Tuas ON" : "Tuas OFF", 16, on ? new Color(255, 220, 80) : Color.LIGHT_GRAY),
                    getX(), getY() - 35);
        }
    }

    private void redraw() {
        GreenfootImage g = new GreenfootImage(on ? "lever_on.png" : "lever_off.png");
        setImage(g);
    }
}
