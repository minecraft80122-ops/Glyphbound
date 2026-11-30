import greenfoot.*;

/** GlyphHud - three glyph slots (blue / red / purple) that light up as you collect the glyphs. */
public class GlyphHud extends Actor {

    private int lastCount = -1;

    public GlyphHud() {
        refresh();
    }

    public void act() {
        if (GameState.glyphCount() != lastCount) {         // only redraw when something changed
            refresh();
        }
    }

    private void refresh() {
        lastCount = GameState.glyphCount();
        GreenfootImage g = new GreenfootImage(190, 46);
        g.setColor(new Color(10, 10, 20, 190));
        g.fillRect(0, 0, 190, 46);
        g.setColor(new Color(220, 180, 80));
        g.drawRect(0, 0, 189, 45);
        g.drawImage(new GreenfootImage("Glif", 16, Color.WHITE, new Color(0, 0, 0, 0)), 10, 13);

        Element[] all = Element.values();                  // [AIR, SURYA, BAYANGAN]
        for (int i = 0; i < all.length; i++) {
            int cx = 78 + i * 38;
            GreenfootImage icon = all[i].glyphImage(34);
            if (!GameState.hasGlyph(all[i])) {
                icon.setTransparency(55);                  // not found yet: a faint ghost of the glyph
            }
            g.drawImage(icon, cx - icon.getWidth() / 2, 23 - icon.getHeight() / 2);
        }
        setImage(g);
    }
}
