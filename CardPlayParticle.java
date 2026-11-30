import greenfoot.*;

/**
 * CardPlayParticle - a quick coloured burst that appears when a card is played.
 * Expands outward and fades, then removes itself.
 */
public class CardPlayParticle extends Actor {

    private final Color color;
    private int radius = 10;
    private int alpha  = 220;
    private int screenW, screenH;

    public CardPlayParticle(Color color) {
        this.color = color;
    }

    @Override
    protected void addedToWorld(World w) {
        screenW = w.getWidth();
        screenH = w.getHeight();
        redraw();
    }

    public void act() {
        radius += 14;
        alpha  -= 22;
        if (alpha <= 0) {
            if (getWorld() != null) getWorld().removeObject(this);
            return;
        }
        redraw();
    }

    private void redraw() {
        int d = radius * 2;
        GreenfootImage img = new GreenfootImage(d + 4, d + 4);
        int a = Math.max(0, alpha);
        // outer ring
        img.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
        img.drawOval(2, 2, d, d);
        img.drawOval(3, 3, d - 2, d - 2);
        // faint fill
        img.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a / 4));
        img.fillOval(2, 2, d, d);
        // 6 bright sparks
        img.setColor(new Color(255, 255, 255, a));
        int cx2 = d / 2 + 2, cy2 = d / 2 + 2;
        for (int i = 0; i < 6; i++) {
            double ang = i * (Math.PI / 3.0);
            int px = cx2 + (int) Math.round(Math.cos(ang) * radius);
            int py = cy2 + (int) Math.round(Math.sin(ang) * radius);
            img.fillOval(px - 3, py - 3, 6, 6);
        }
        setImage(img);
    }
}
