import greenfoot.*;

/**
 * CardActor - the on-screen picture of a Card. Drawn entirely in code,
 * so adding new cards needs no new image files.
 *
 * Visual polish:
 *  - Smooth hover "pop": card grows to a larger canvas and shifts up when the mouse is over it.
 *  - Selection glow pulses.
 *  - playFlash() spawns a bright burst of colour at the card position when it's played.
 */
public class CardActor extends Actor {

    public static final int W = 100;
    public static final int H = 140;

    // hover / pop state
    private boolean hovered   = false;
    private boolean selected  = false;
    private boolean playable  = true;
    private int     hoverTick = 0;        // 0..HOVER_MAX, drives the pop-in/out lerp
    private static final int HOVER_MAX = 8;

    // play-flash state
    private int flashTick = 0;
    private static final int FLASH_MAX = 14;
    private Color flashColor = Color.WHITE;

    private Card card;

    public CardActor(Card card) {
        this.card = card;
        redraw();
    }

    public Card getCard() { return card; }

    // ---------------------------------------------------------------- state API
    public void setHovered(boolean h) {
        if (this.hovered != h) {
            this.hovered = h;
        }
    }

    public void setSelected(boolean s) {
        if (this.selected != s) {
            this.selected = s;
            redraw();
        }
    }

    public void setPlayable(boolean p) {
        if (this.playable != p) {
            this.playable = p;
            redraw();
        }
    }

    /** Call just before removing the card from the world to spawn the play-effect. */
    public void playFlash() {
        if (getWorld() == null) return;
        boolean raden = card.owner == Card.Owner.RADEN;
        boolean attack = card.type == Card.Type.ATTACK;
        Color c;
        if (!playable) c = new Color(200, 200, 200);
        else if (raden) c = attack ? new Color(255, 100, 80) : new Color(100, 160, 255);
        else            c = attack ? new Color(80, 220, 110)  : new Color(60, 210, 220);
        getWorld().addObject(new CardPlayParticle(c), getX(), getY());
    }

    public boolean hit(int mx, int my) {
        return Math.abs(mx - getX()) <= W / 2 + 8 && Math.abs(my - getY()) <= H / 2 + 8;
    }

    // ---------------------------------------------------------------- act
    public void act() {
        // Animate hover tick
        if (hovered && hoverTick < HOVER_MAX) {
            hoverTick++;
            redraw();
        } else if (!hovered && hoverTick > 0) {
            hoverTick--;
            redraw();
        }

        // Pulse selection glow
        if (selected) {
            redraw();
        }
    }

    // ---------------------------------------------------------------- drawing
    private void redraw() {
        // Pop scale: lerp from 1.0 -> 1.18 as hoverTick goes 0 -> HOVER_MAX
        double popFrac = (double) hoverTick / HOVER_MAX;
        int extraW = (int) (W * 0.18 * popFrac);
        int extraH = (int) (H * 0.18 * popFrac);
        int cw = W + extraW;
        int ch = H + extraH;

        GreenfootImage img = new GreenfootImage(cw, ch);

        boolean raden = card.owner == Card.Owner.RADEN;
        boolean attack = card.type == Card.Type.ATTACK;
        Color face;
        if (raden) face = attack ? new Color(135, 45, 40) : new Color(45, 80, 140);
        else       face = attack ? new Color(45, 110, 60) : new Color(40, 115, 120);
        if (!playable) face = new Color(75, 75, 80);

        // Border: gold when selected, brighter gold when hovered
        Color border;
        if (selected) {
            border = new Color(255, 230, 80);
        } else if (hoverTick > 0) {
            int bv = (int) (175 + 80 * popFrac);
            border = new Color(bv, (int)(165 + 50 * popFrac), 60);
        } else {
            border = new Color(215, 175, 75);
        }

        // Drop shadow when hovered
        if (hoverTick > 0) {
            int shadowAlpha = (int)(70 * popFrac);
            img.setColor(new Color(0, 0, 0, shadowAlpha));
            img.fillRect(5, 7, cw - 4, ch - 4);
        }

        img.setColor(border);
        img.fillRect(0, 0, cw, ch);
        img.setColor(face);
        img.fillRect(3, 3, cw - 6, ch - 6);

        // Scale card content onto this canvas
        GreenfootImage content = buildContent();
        img.drawImage(content, (cw - W) / 2, (ch - H) / 2);

        // Hover shimmer: faint white highlight at top
        if (hoverTick > 0) {
            int shimmerAlpha = (int)(40 * popFrac);
            img.setColor(new Color(255, 255, 255, shimmerAlpha));
            img.fillRect(3, 3, cw - 6, (ch - 6) / 3);
        }

        setImage(img);
    }

    /** Build the base 100×140 card artwork. */
    private GreenfootImage buildContent() {
        GreenfootImage img = new GreenfootImage(W, H);

        boolean raden = card.owner == Card.Owner.RADEN;
        boolean attack = card.type == Card.Type.ATTACK;
        Color face;
        if (raden) face = attack ? new Color(135, 45, 40) : new Color(45, 80, 140);
        else       face = attack ? new Color(45, 110, 60) : new Color(40, 115, 120);
        if (!playable) face = new Color(75, 75, 80);

        img.setColor(face);
        img.fillRect(0, 0, W, H);

        // cost orb
        img.setColor(new Color(240, 150, 30));
        img.fillOval(5, 5, 26, 26);
        img.setColor(Color.BLACK);
        img.drawOval(5, 5, 26, 26);
        Gfx.text(img, "" + card.cost, 16, Color.BLACK, 18, 8);

        // owner label + name
        Gfx.text(img, raden ? "RADEN" : "DYAH", 11, new Color(255, 255, 255, 190), 66, 12);
        Gfx.fitText(img, card.name, 14, Color.WHITE, W / 2, 34, W - 8);

        drawIcon(img);

        // description (up to 3 lines)
        for (int i = 0; i < card.lines.length; i++) {
            Gfx.fitText(img, card.lines[i], 11, new Color(240, 240, 240), W / 2, 98 + i * 12, W - 10);
        }
        return img;
    }

    private void drawIcon(GreenfootImage img) {
        img.setColor(new Color(0, 0, 0, 80));
        img.fillRect(8, 54, 84, 40);
        int cx = 50, cy = 74;
        boolean raden = card.owner == Card.Owner.RADEN;

        if (card.damage > 0 && raden && card.allEnemies) {            // crossed swords
            img.setColor(new Color(225, 225, 235));
            for (int i = -1; i <= 1; i++) {
                img.drawLine(cx - 16 + i, cy + 14, cx + 16 + i, cy - 14);
                img.drawLine(cx - 16 + i, cy - 14, cx + 16 + i, cy + 14);
            }
        } else if (card.damage > 0 && raden) {                       // sword
            img.setColor(new Color(225, 225, 235));
            for (int i = -1; i <= 1; i++) img.drawLine(cx - 14 + i, cy + 12, cx + 14 + i, cy - 14);
            img.setColor(new Color(210, 170, 60));
            for (int i = -1; i <= 1; i++) img.drawLine(cx - 15, cy + 2 + i, cx - 3, cy + 14 + i);
        } else if (card.damage > 0) {                                 // arrow(s)
            int rows = card.allEnemies ? 3 : 1;
            for (int r = 0; r < rows; r++) {
                int y = cy + (r - rows / 2) * 9;
                img.setColor(new Color(160, 110, 50));
                img.drawLine(cx - 20, y, cx + 14, y);
                img.setColor(new Color(230, 230, 235));
                img.fillPolygon(new int[]{cx + 12, cx + 22, cx + 12}, new int[]{y - 4, y, y + 4}, 3);
            }
        } else if (card.block > 0) {                                  // shield
            img.setColor(new Color(150, 200, 255));
            img.fillPolygon(new int[]{cx - 14, cx + 14, cx + 14, cx, cx - 14},
                            new int[]{cy - 15, cy - 15, cy + 3, cy + 17, cy + 3}, 5);
        } else if (card.heal > 0) {                                   // plus
            img.setColor(new Color(90, 220, 110));
            img.fillRect(cx - 4, cy - 15, 8, 30);
            img.fillRect(cx - 15, cy - 4, 30, 8);
        } else if (card.draw > 0) {                                   // two cards
            img.setColor(new Color(235, 235, 235));
            img.fillRect(cx - 16, cy - 14, 20, 28);
            img.setColor(new Color(200, 200, 215));
            img.fillRect(cx - 4, cy - 10, 20, 28);
        }

        if (card.mark) {                                              // small crosshair = "marks the enemy"
            img.setColor(new Color(255, 230, 60));
            img.drawOval(cx + 22, cy - 18, 16, 16);
            img.drawLine(cx + 30, cy - 22, cx + 30, cy);
            img.drawLine(cx + 18, cy - 10, cx + 42, cy - 10);
        }
    }
}
