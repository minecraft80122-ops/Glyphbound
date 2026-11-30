import greenfoot.*;

/**
 * Level 2: Menara Surya Kencana (Sun Tower)
 * Genshin-style lever maze.
 * Raden must cut the wooden barricade at the entrance; Dyah must open the ARROW SEAL at the end.
 */
public class SuryaKenconoWorld extends ExplorationWorld implements LeverListener {

    private ToggleGate gateA, gateB, gateC, gateFinal;
    private Lever lever1, lever2, lever3;

    public SuryaKenconoWorld(int nextStage) {
        super(Element.SURYA, nextStage);
    }

    @Override
    protected void buildLevel() {
        Color wc = Scenery.wallColor(Element.SURYA);

        // 5 vertical stone walls aligned to puzzle_yellow.png (doorway y=172..282)
        addWallWithGap(132, 172, 282);
        addObject(new Barricade(36, 110), 132, 227);   // breakable door: Raden slashes twice (SPACE)

        gateA = new ToggleGate(36, 110, wc, "Gerbang A");
        addObject(gateA, 264, 227);
        addWallWithGap(264, 172, 282);

        gateB = new ToggleGate(36, 110, wc, "Gerbang B");
        addObject(gateB, 396, 227);
        addWallWithGap(396, 172, 282);

        gateFinal = new ToggleGate(36, 110, wc, "Gerbang Akhir");
        addObject(gateFinal, 528, 227);
        addWallWithGap(528, 172, 282);

        lever1 = new Lever(0);
        addObject(lever1, 198, 360);

        lever2 = new Lever(1);
        addObject(lever2, 330, 120);

        lever3 = new Lever(2);
        addObject(lever3, 462, 360);

        addCrate(198, 227);

        addArrowSeal(660, 172, 282, 594);              // Dyah's puzzle in chamber 4

        addGlyph(Element.SURYA, 725, 195);
        addPortal(Element.SURYA, 725, 290);

        applyLeverLogic();

        addSign("Tebas pintu retak (Raden), tarik tuas (SPACE) buka gerbang!", 300, 478);
        addSign("H = petunjuk", 660, 478);

        addObject(new HintPanel("Surya Kencana", new String[]{
            "Pintu batu retak di depan hanya bisa ditebas Raden (SPACE dua kali).",
            "Setiap tuas mengontrol gerbang: Tuas 1 buka A, Tuas 2 buka B, Tuas 3 mengunci A & Gerbang Akhir jika ON.",
            "Untuk membuka Gerbang Akhir: nyalakan Tuas 1 dan Tuas 2, biarkan Tuas 3 mati (kiri).",
            "Segel panah di ujung hanya bisa dibuka Dyah (Q, hadap ke atas ke sasaran, lalu SPACE)."
        }), GameState.WIDTH / 2, 18);
    }

    @Override
    public void onLeverToggled(Lever lever) {
        applyLeverLogic();
    }

    private void applyLeverLogic() {
        boolean l1 = lever1 != null && lever1.isOn();
        boolean l2 = lever2 != null && lever2.isOn();
        boolean l3 = lever3 != null && lever3.isOn();

        if (gateA != null) gateA.setOpen(l1 && !l3);
        if (gateB != null) gateB.setOpen(l2);
        if (gateC != null) gateC.setOpen(false);

        if (gateFinal != null) {
            boolean correct = l1 && l2 && !l3;
            gateFinal.setOpen(correct);
            if (correct) {
                addObject(new FloatingText("Kombinasi benar! Jalan terbuka!", 20, new Color(255, 220, 80)),
                        GameState.WIDTH / 2, 200);
            }
        }
    }
}
