import greenfoot.*;

/**
 * Boat - sailboat the player can board in the Watu Lengkara water domain.
 * Press SPACE near it to board / disembark.
 * While boarded, movement is controlled by the boat and restricted mostly to water.
 */
public class Boat extends Actor {

    private boolean boarded = false;
    private Explorer passenger = null;
    private static final int SPEED = 2;

    public Boat() {
        redraw();
    }

    public boolean isBoarded() { return boarded; }
    public Explorer getPassenger() { return passenger; }

    public void board(Explorer e) {
        if (boarded) return;
        boarded = true;
        passenger = e;
        // Hide the explorer visually under the boat
        e.setLocation(getX(), getY());
        redraw();
        World w = getWorld();
        if (w != null) {
            w.addObject(new FloatingText("Naik perahu! WASD untuk berlayar, SPACE turun", 16, Color.CYAN),
                    getX(), getY() - 50);
        }
    }

    /**
     * Step off the boat onto DRY land. We try a few spots around the boat (right, left, up, down,
     * then further away) and use the first one where the explorer does not overlap water or a wall.
     * (Before, the explorer was always dropped 40px to the right - often straight into the water,
     * where they got stuck forever.) If there is no dry land nearby, the explorer stays aboard.
     */
    public void disembark() {
        if (!boarded || passenger == null) return;

        int[][] offsets = {{46, 0}, {-46, 0}, {0, -46}, {0, 46}, {46, -46}, {-46, -46}, {46, 46}, {-46, 46},
                           {80, 0}, {-80, 0}, {0, -80}, {0, 80}};
        boolean found = false;
        for (int[] o : offsets) {
            passenger.setLocation(getX() + o[0], getY() + o[1]);
            if (passenger.isSpotFree()) {
                found = true;
                break;
            }
        }
        if (!found) {
            passenger.setLocation(getX(), getY());             // stay aboard
            World w = getWorld();
            if (w != null) {
                w.addObject(new FloatingText("Tidak ada daratan di dekat sini!", 16, Color.ORANGE),
                        getX(), getY() - 40);
            }
            return;
        }
        boarded = false;
        passenger = null;
        redraw();
        World w = getWorld();
        if (w != null) {
            w.addObject(new FloatingText("Turun dari perahu", 16, Color.WHITE), getX(), getY() - 40);
        }
    }

    public void act() {
        if (!boarded || passenger == null) return;

        // Keep passenger glued to the boat
        passenger.setLocation(getX(), getY());

        int dx = 0, dy = 0;
        if (Controls.isDown("left") || Controls.isDown("a")) dx -= SPEED;
        if (Controls.isDown("right") || Controls.isDown("d")) dx += SPEED;
        if (Controls.isDown("up") || Controls.isDown("w")) dy -= SPEED;
        if (Controls.isDown("down") || Controls.isDown("s")) dy += SPEED;

        if (dx == 0 && dy == 0) return;

        int oldX = getX();
        int oldY = getY();
        setLocation(oldX + dx, oldY + dy);

        // Simple bounds + wall collision for the boat
        if (getX() < 36 || getX() > getWorld().getWidth() - 36
                || getY() < Scenery.DUNGEON_TOP + 16 || getY() > getWorld().getHeight() - 36
                || isTouching(Wall.class) || isTouching(Gate.class) || isTouching(ToggleGate.class)) {
            // Allow open ToggleGates
            boolean blocked = isTouching(Wall.class) || isTouching(Gate.class);
            if (isTouching(ToggleGate.class)) {
                for (ToggleGate tg : getIntersectingObjects(ToggleGate.class)) {
                    if (tg.blocksMovement()) blocked = true;
                }
            }
            if (blocked || getX() < 36 || getX() > getWorld().getWidth() - 36
                    || getY() < Scenery.DUNGEON_TOP + 16 || getY() > getWorld().getHeight() - 36) {
                setLocation(oldX, oldY);
            }
        }
        passenger.setLocation(getX(), getY());
    }

    private void redraw() {
        GreenfootImage g = new GreenfootImage("boat_purple.png");
        if (boarded) {
            g.setColor(new Color(80, 220, 255, 180));
            g.drawOval(1, 1, g.getWidth() - 3, g.getHeight() - 3);
        }
        setImage(g);
    }
}
