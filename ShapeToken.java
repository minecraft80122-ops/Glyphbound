import greenfoot.*;

/**
 * ShapeToken - a pickable shape the player carries and places on a matching ShapePool.
 * Press SPACE near it to pick up / drop.
 */
public class ShapeToken extends Actor {

    private final ShapeType type;
    private boolean carried = false;
    private Explorer carrier = null;

    public ShapeToken(ShapeType type) {
        this.type = type;
        redraw(false);
    }

    public ShapeType getType() { return type; }
    public boolean isCarried() { return carried; }

    public void pickUp(Explorer e) {
        if (carried) return;
        carried = true;
        carrier = e;
        redraw(true);
    }

    public void drop() {
        carried = false;
        carrier = null;
        redraw(false);
    }

    public void act() {
        if (carried && carrier != null && carrier.getWorld() != null) {
            // Follow the player a bit above their head
            setLocation(carrier.getX(), carrier.getY() - 42);
        }
    }

    private void redraw(boolean held) {
        int size = held ? 28 : 36;
        GreenfootImage g = new GreenfootImage(size + 8, size + 8);
        Color fill = colorFor(type);
        Color border = held ? Color.WHITE : fill.darker();

        g.setColor(new Color(0, 0, 0, 80));
        g.fillOval(2, 2, size + 4, size + 4);

        g.setColor(fill);
        drawShape(g, type, 4, 4, size);
        g.setColor(border);
        drawShapeOutline(g, type, 4, 4, size);
        setImage(g);
    }

    static Color colorFor(ShapeType t) {
        switch (t) {
            case CIRCLE:   return new Color(70, 180, 255);
            case SQUARE:   return new Color(255, 160, 60);
            case TRIANGLE: return new Color(100, 220, 120);
            default:       return new Color(220, 100, 220);
        }
    }

    static void drawShape(GreenfootImage g, ShapeType t, int x, int y, int s) {
        switch (t) {
            case CIRCLE:
                g.fillOval(x, y, s, s);
                break;
            case SQUARE:
                g.fillRect(x, y, s, s);
                break;
            case TRIANGLE:
                g.fillPolygon(new int[]{x + s/2, x, x + s}, new int[]{y, y + s, y + s}, 3);
                break;
            case DIAMOND:
                g.fillPolygon(new int[]{x + s/2, x + s, x + s/2, x},
                              new int[]{y, y + s/2, y + s, y + s/2}, 4);
                break;
        }
    }

    static void drawShapeOutline(GreenfootImage g, ShapeType t, int x, int y, int s) {
        switch (t) {
            case CIRCLE:
                g.drawOval(x, y, s, s);
                break;
            case SQUARE:
                g.drawRect(x, y, s, s);
                break;
            case TRIANGLE:
                g.drawPolygon(new int[]{x + s/2, x, x + s}, new int[]{y, y + s, y + s}, 3);
                break;
            case DIAMOND:
                g.drawPolygon(new int[]{x + s/2, x + s, x + s/2, x},
                              new int[]{y, y + s/2, y + s, y + s/2}, 4);
                break;
        }
    }
}
