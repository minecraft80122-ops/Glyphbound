import greenfoot.*;

/**
 * Level 1: Candi Tirta Amerta (Water Temple)
 *
 * Puzzle: 4 shapes scattered around the temple.
 * 4 pools, each requiring one specific shape.
 * Place all 4 correctly to open the shape gate. Behind it waits an ARROW SEAL: only DYAH
 * can open it (switch with Q, face the target above the water, press SPACE).
 *
 * Controls reminder: SPACE = pick up / place shape (or attack if empty-handed)
 * H = show hints
 */
public class TirtaAmertaWorld extends ExplorationWorld implements ShapePuzzleWorld {

    private Gate finalGate;
    private boolean puzzleDone = false;

    public TirtaAmertaWorld(int nextStage) {
        super(Element.AIR, nextStage);
    }

    @Override
    protected void buildLevel() {
        // --- Layout walls aligned to puzzle_blue.png ---
        addWallWithGap(162, 150, 325);
        addWallWithGap(400, 150, 325);

        finalGate = addGate(618, 238, 38, 175);
        addWallWithGap(618, 150, 325);

        // --- 4 Shape Pools ---
        addObject(new ShapePool(ShapeType.CIRCLE),   275, 200);
        addObject(new ShapePool(ShapeType.SQUARE),   335, 290);
        addObject(new ShapePool(ShapeType.TRIANGLE), 465, 200);
        addObject(new ShapePool(ShapeType.DIAMOND),  525, 290);

        // --- 4 Shape Tokens scattered ---
        addObject(new ShapeToken(ShapeType.CIRCLE),   95,  160);
        addObject(new ShapeToken(ShapeType.SQUARE),   95,  360);
        addObject(new ShapeToken(ShapeType.TRIANGLE), 240, 410);
        addObject(new ShapeToken(ShapeType.DIAMOND),  510, 410);

        addArrowSeal(695, 150, 325, 656);                     // Dyah's puzzle, after the shape gate

        addGlyph(Element.AIR, 738, 200);
        addPortal(Element.AIR, 738, 300);

        addSign("Ambil bentuk (SPACE) lalu letakkan di kolam yang cocok", 300, 478);
        addSign("Segel panah: Dyah (Q)", 640, 478);

        addObject(new HintPanel("Tirta Amerta", new String[]{
            "Ada 4 bentuk dan 4 kolam. Cocokkan warna & bentuknya.",
            "Lingkaran biru, Persegi oranye, Segitiga hijau, Belah ketupat ungu.",
            "Setelah keempat kolam terisi, gerbang besar akan terbuka.",
            "Bawa satu bentuk pada satu waktu. SPACE di dekat kolam untuk menaruh.",
            "Gerbang terakhir bersegel panah! Tekan Q jadi Dyah, hadap ke sasaran di atas air, lalu SPACE."
        }), GameState.WIDTH / 2, 18);
    }

    @Override
    public void checkShapePuzzleComplete() {
        if (puzzleDone) return;

        int filled = 0;
        for (ShapePool p : getObjects(ShapePool.class)) {
            if (p.isFilled()) filled++;
        }

        if (filled >= 4) {
            puzzleDone = true;
            if (finalGate != null) {
                finalGate.open();
            }
            addObject(new FloatingText("Semua kolam terisi! Gerbang terbuka!", 22, new Color(100, 220, 255)),
                    GameState.WIDTH / 2, 200);
            addObject(new GlyphBlast(Element.AIR.getColor()), GameState.WIDTH / 2, 280);
        }
    }
}
