import greenfoot.*;

/**
 * ShapePool - a receptacle that accepts one specific ShapeType.
 * When the matching ShapeToken is placed, it lights up and stays filled.
 */
public class ShapePool extends Actor {

    private final ShapeType required;
    private boolean filled = false;
    private ShapeToken placed = null;

    public ShapePool(ShapeType required) {
        this.required = required;
        redraw();
    }

    public ShapeType getRequired() { return required; }
    public boolean isFilled() { return filled; }

    /** Try to place the given token. Returns true if accepted. */
    public boolean tryPlace(ShapeToken token) {
        if (filled || token == null) return false;
        if (token.getType() != required) return false;

        filled = true;
        placed = token;
        token.drop();
        // Snap token into the pool visually
        token.setLocation(getX(), getY());
        // Keep token in world but mark as placed (no longer pickable)
        redraw();
        World w = getWorld();
        if (w != null) {
            w.addObject(new FloatingText("Cocok! " + required.getLabel(), 18, ShapeToken.colorFor(required)),
                    getX(), getY() - 40);
        }
        return true;
    }

    private void redraw() {
        int s = 52;
        GreenfootImage g = new GreenfootImage(s + 10, s + 10);
        Color base = filled ? ShapeToken.colorFor(required) : new Color(40, 50, 70);
        g.setColor(new Color(0, 0, 0, 100));
        g.fillOval(0, 0, s + 10, s + 10);
        g.setColor(base);
        g.fillOval(4, 4, s, s);
        g.setColor(filled ? Color.WHITE : new Color(120, 140, 160));
        g.drawOval(4, 4, s, s);
        g.drawOval(8, 8, s - 8, s - 8);

        // Draw the required shape silhouette inside
        g.setColor(filled ? Color.WHITE : new Color(80, 100, 120));
        ShapeToken.drawShape(g, required, 17, 17, 26);
        setImage(g);
    }
}
