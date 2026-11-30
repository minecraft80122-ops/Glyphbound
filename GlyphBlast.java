import greenfoot.*;

/**
 * GlyphBlast - dramatic full-screen elemental flash, temporary background darken/vignette,
 * and expanding glowing rings + particles when a glyph is obtained or unleashed.
 */
public class GlyphBlast extends Actor {

    private Color color;
    private int diameter = 24;
    private int maxDiameter = 920;
    private int originX = -1;
    private int originY = -1;
    private int screenW = 800;
    private int screenH = 520;

    public GlyphBlast(Color color) {
        this.color = color;
    }

    @Override
    protected void addedToWorld(World w) {
        screenW = w.getWidth();
        screenH = w.getHeight();
        originX = getX();
        originY = getY();
        setLocation(screenW / 2, screenH / 2);
        redraw();
    }

    public void act() {
        diameter += 28;
        if (diameter > maxDiameter) {
            if (getWorld() != null) getWorld().removeObject(this);
            return;
        }
        redraw();
    }

    private void redraw() {
        GreenfootImage g = new GreenfootImage(screenW, screenH);
        double progress = Math.min(1.0, (double) diameter / maxDiameter);
        double fade = 1.0 - progress;

        // 1) Temporary background darken + vignette so the elemental blast reads clearly
        int darkAlpha = (int) (135 * Math.pow(fade, 1.3));
        if (darkAlpha > 0) {
            g.setColor(new Color(8, 10, 18, darkAlpha));
            g.fillRect(0, 0, screenW, screenH);
        }

        // 2) Strong elemental color flash / pulse (peaks early, fades smoothly)
        int flashAlpha = (int) (125 * Math.pow(fade, 2.0));
        if (flashAlpha > 0) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), flashAlpha));
            g.fillRect(0, 0, screenW, screenH);
        }

        int cx = (originX >= 0) ? originX : screenW / 2;
        int cy = (originY >= 0) ? originY : screenH / 2;
        int r = diameter / 2;

        // 3) Expanding elemental glow disc & concentric rings
        int discAlpha = Math.max(0, (int) (80 * fade));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), discAlpha));
        g.fillOval(cx - r, cy - r, diameter, diameter);

        int ringAlpha = Math.max(0, (int) (245 * (1.0 - progress * 0.8)));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), ringAlpha));
        g.drawOval(cx - r, cy - r, diameter, diameter);
        if (diameter > 12) {
            g.drawOval(cx - r + 3, cy - r + 3, diameter - 6, diameter - 6);
        }

        // Inner white-hot core ring
        int innerR = Math.max(2, r / 2);
        g.setColor(new Color(255, 255, 255, Math.max(0, (int) (210 * fade))));
        g.drawOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);

        // 4) 16 radiating energy particles
        int sparkAlpha = Math.max(0, (int) (255 * fade));
        for (int i = 0; i < 16; i++) {
            double ang = i * (Math.PI / 8.0) + progress * 1.4;
            double dist = r * (i % 2 == 0 ? 0.98 : 0.72);
            int px = cx + (int) Math.round(Math.cos(ang) * dist);
            int py = cy + (int) Math.round(Math.sin(ang) * dist);
            int size = (i % 2 == 0) ? 7 : 5;
            g.setColor(new Color(255, 255, 255, sparkAlpha));
            g.fillOval(px - size / 2, py - size / 2, size, size);
        }

        setImage(g);
    }
}
