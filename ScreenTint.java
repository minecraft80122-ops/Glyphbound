import greenfoot.*;

/**
 * ScreenTint - a full-screen translucent color overlay that fades out over time.
 * Used to sell the "power moment" when a glyph fires.
 * Add it to the world, it removes itself automatically when faded.
 */
public class ScreenTint extends Actor {

    private final Color color;
    private int alpha;
    private final int fadeStep;

    /**
     * @param color     The elemental tint color.
     * @param alpha     Starting opacity (0-200 is a good range).
     * @param fadeStep  How much alpha to subtract per frame (larger = faster fade).
     */
    public ScreenTint(Color color, int alpha, int fadeStep) {
        this.color = color;
        this.alpha  = alpha;
        this.fadeStep = fadeStep;
    }

    @Override
    protected void addedToWorld(World w) {
        setLocation(w.getWidth() / 2, w.getHeight() / 2);
        redraw(w);
    }

    public void act() {
        alpha -= fadeStep;
        if (alpha <= 0) {
            if (getWorld() != null) getWorld().removeObject(this);
            return;
        }
        redraw(getWorld());
    }

    private void redraw(World w) {
        GreenfootImage img = new GreenfootImage(w.getWidth(), w.getHeight());
        img.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
                               Math.min(255, alpha)));
        img.fillRect(0, 0, w.getWidth(), w.getHeight());
        setImage(img);
    }
}
