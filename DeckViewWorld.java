import greenfoot.*;
import java.util.*;

/**
 * DeckViewWorld - the "Dek & Status" screen. Open it on the map with TAB (or M).
 *
 * It shows:
 *   - the party's HP bar,
 *   - which of the three glyphs you have found,
 *   - every kind of card in your deck, with a "xN" badge when you own several copies.
 *
 * ENTER, TAB or M closes it and you are back exactly where you were.
 *
 * HOW "COMING BACK" WORKS: the constructor receives the world we came from (the map).
 * We keep that object in a field and later hand the very same object back to
 * Greenfoot.setWorld(...). Nothing is rebuilt, so the hero, NPCs and camera stay as they were.
 */
public class DeckViewWorld extends MenuWorld {

    private static final int PER_ROW = 7;           // cards per row (7 x 110 px fits the 800 px screen)
    private static final int SPACING = 110;
    private static final int ROW_Y_1 = 195;         // vertical centre of the first row of cards
    private static final int ROW_Y_2 = 350;         // ... and of the second row

    private final World back;                       // the world to return to
    private boolean closeKeyWasDown = true;         // true at first: the key that opened us is still held

    public DeckViewWorld(World back) {
        this.back = back;
        setBackground(makeBackground());
        showDeck();
    }

    // ---------------------------------------------------------------- building the screen

    /** Parchment panel with the title, the HP bar and the glyph slots drawn straight onto it. */
    private GreenfootImage makeBackground() {
        GreenfootImage bg = new GreenfootImage(GameState.WIDTH, GameState.HEIGHT);
        bg.setColor(new Color(35, 24, 18));
        bg.fillRect(0, 0, GameState.WIDTH, GameState.HEIGHT);
        bg.setColor(new Color(200, 160, 70));
        bg.drawRect(14, 14, GameState.WIDTH - 29, GameState.HEIGHT - 29);
        bg.drawRect(18, 18, GameState.WIDTH - 37, GameState.HEIGHT - 37);

        Gfx.text(bg, "DEK & STATUS", 32, new Color(255, 220, 120), GameState.WIDTH / 2, 28);

        // HP bar (left)
        Gfx.text(bg, "HP Pasukan", 16, new Color(200, 160, 70), 110, 72);
        Gfx.bar(bg, 40, 96, 140, 14, GameState.hp, GameState.maxHp, new Color(220, 60, 60));
        Gfx.text(bg, GameState.hp + " / " + GameState.maxHp, 14, Color.WHITE, 110, 114);

        // Glyph slots (right): a collected glyph is bright, a missing one is a faint ghost.
        Gfx.text(bg, "Glif (" + GameState.glyphCount() + "/3)", 16, new Color(200, 160, 70), 640, 72);
        Element[] all = Element.values();
        for (int i = 0; i < all.length; i++) {
            GreenfootImage icon = all[i].glyphImage(40);
            if (!GameState.hasGlyph(all[i])) icon.setTransparency(55);
            bg.drawImage(icon, 580 + i * 50 - icon.getWidth() / 2, 112 - icon.getHeight() / 2);
        }

        Gfx.text(bg, "Total kartu: " + GameState.deck.size(), 16, Color.WHITE, GameState.WIDTH / 2, 82);
        Gfx.text(bg, "ENTER / TAB = kembali", 18, Color.YELLOW, GameState.WIDTH / 2, 462);
        return bg;
    }

    /** Put one card on screen per KIND of card; copies are counted instead of drawn again. */
    private void showDeck() {
        // A TreeMap keeps the kinds sorted by key. The key starts with the owner (RADEN before DYAH).
        TreeMap<String, Card> kinds = new TreeMap<String, Card>();
        TreeMap<String, Integer> counts = new TreeMap<String, Integer>();
        for (Card c : GameState.deck) {
            String key = c.owner + " " + c.name;
            if (!kinds.containsKey(key)) {
                kinds.put(key, c);
                counts.put(key, 1);
            } else {
                counts.put(key, counts.get(key) + 1);
            }
        }

        int index = 0;
        for (String key : kinds.keySet()) {
            int row = index / PER_ROW;
            int col = index % PER_ROW;
            int rowsInThisRow = Math.min(PER_ROW, kinds.size() - row * PER_ROW);   // centre a short last row
            int x = GameState.WIDTH / 2 + (int) ((col - (rowsInThisRow - 1) / 2.0) * SPACING);
            int y = (row == 0) ? ROW_Y_1 : ROW_Y_2;

            addObject(new CardActor(kinds.get(key)), x, y);

            int n = counts.get(key);
            if (n > 1) {
                addObject(new Label(" x" + n + " ", 16, Color.BLACK, new Color(255, 220, 60)),
                          x + CardActor.W / 2 - 14, y - CardActor.H / 2 + 8);
            }
            index++;
        }
    }

    // ---------------------------------------------------------------- closing

    /** Runs every frame. MenuWorld handles ENTER; here we add TAB and M with "edge detection". */
    public void act() {
        super.act();                                // music + ENTER (calls onConfirm)
        boolean down = Controls.isDown("tab") || Controls.isDown("m");
        if (down && !closeKeyWasDown) {
            onConfirm();
        }
        closeKeyWasDown = down;
    }

    /** Go back to the map we came from (the same World object, not a new one). */
    protected void onConfirm() {
        Sfx.play(Sfx.CLICK);
        Greenfoot.setWorld(back);
    }
}
