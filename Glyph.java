import greenfoot.*;

/** Glyph - the floating glyph of a temple (blue / red / purple artwork). Touch it with the hero to collect it. */
public class Glyph extends Actor {

    private Element element;
    private int baseY;            // the height it hovers around
    private int tick = 0;
    private static final int SIZE = 66;      // width of the glyph picture in pixels

    public Glyph(Element element) {
        this.element = element;
        Color c = element.getColor();
        GreenfootImage art = element.glyphImage(SIZE);
        // A soft glow in the glyph's colour behind the artwork, so it stands out on any floor.
        int pad = 14;
        GreenfootImage g = new GreenfootImage(art.getWidth() + pad * 2, art.getHeight() + pad * 2);
        for (int i = 3; i >= 1; i--) {
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 28));
            g.fillOval(pad - i * 4, pad - i * 4, art.getWidth() + i * 8, art.getHeight() + i * 8);
        }
        g.drawImage(art, pad, pad);
        setImage(g);
    }

    @Override
    protected void addedToWorld(World world) {
        baseY = getY();
    }

    public void act() {
        tick++;
        setLocation(getX(), baseY + (int) (6 * Math.sin(tick * 0.08)));      // gentle up/down bobbing

        Explorer hero = (Explorer) getOneIntersectingObject(Explorer.class);
        if (hero != null) {
            ExplorationWorld world = (ExplorationWorld) getWorld();
            world.glyphCollected(element);
            world.removeObject(this);
        }
    }
}
