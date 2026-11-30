import greenfoot.*;
import java.util.List;

/**
 * PressurePlate - activates while a Boat (or heavy object) rests on it.
 * Calls the world's onPlateChanged when state changes.
 */
public class PressurePlate extends Actor {

    private final int id;
    private boolean pressed = false;
    private boolean lastState = false;

    public PressurePlate(int id) {
        this.id = id;
        redraw();
    }

    public int getId() { return id; }
    public boolean isPressed() { return pressed; }

    public void act() {
        // Check for boat or crate on top
        List<Boat> boats = getIntersectingObjects(Boat.class);
        List<Crate> crates = getIntersectingObjects(Crate.class);
        pressed = !boats.isEmpty() || !crates.isEmpty();

        if (pressed != lastState) {
            lastState = pressed;
            redraw();
            World w = getWorld();
            if (w instanceof PlateListener) {
                ((PlateListener) w).onPlateChanged(this);
            }
            if (w != null) {
                w.addObject(new FloatingText(pressed ? "Pelat aktif!" : "Pelat nonaktif",
                        16, pressed ? new Color(120, 255, 160) : Color.LIGHT_GRAY),
                        getX(), getY() - 28);
            }
        }
    }

    private void redraw() {
        GreenfootImage g = new GreenfootImage(56, 20);
        g.setColor(pressed ? new Color(80, 200, 120) : new Color(70, 70, 90));
        g.fillRect(0, 0, 56, 20);
        g.setColor(pressed ? Color.WHITE : new Color(140, 140, 160));
        g.drawRect(0, 0, 55, 19);
        g.drawRect(3, 3, 49, 13);
        setImage(g);
    }
}
