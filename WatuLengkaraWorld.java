import greenfoot.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Level 3: Gua Watu Lengkara - Push all crates onto pressure plates, then pull the lever.
 */
public class WatuLengkaraWorld extends ExplorationWorld implements PlateListener, LeverListener {

    private ToggleGate finalGate;
    private Lever lockLever;
    private List<PressurePlate> plates;
    private boolean allPlatesWerePressed = false;

    public WatuLengkaraWorld(int nextStage) {
        super(Element.BAYANGAN, nextStage);
    }

    @Override
    protected void buildLevel() {
        Color wc = Scenery.wallColor(Element.BAYANGAN);
        plates = new ArrayList<PressurePlate>();

        // Right vertical walls aligned to puzzle_purple.png with doorway y=195..345
        addWall(700, 120, 30, 150);
        addWall(700, 402, 30, 114);

        // Big door (#7) guarding the glyph chamber
        finalGate = new ToggleGate(38, 140, wc, "Gerbang Akhir");
        addObject(finalGate, 700, 270);

        // Pressure plates scattered around the chamber
        int[][] plateSpots = {
            {220, 130},
            {480, 140},
            {260, 390},
            {520, 360}
        };
        for (int i = 0; i < plateSpots.length; i++) {
            PressurePlate plate = new PressurePlate(i);
            plates.add(plate);
            addObject(plate, plateSpots[i][0], plateSpots[i][1]);
        }

        // Pushable crates placed with clearance on all sides
        int[][] crateSpots = {
            {160, 210},
            {350, 120},
            {180, 340},
            {410, 280}
        };
        for (int[] spot : crateSpots) {
            addCrate(spot[0], spot[1]);
        }

        // Lever near the right wall (locked until every pressure plate is active)
        lockLever = new Lever(0);
        lockLever.setLocked(true);
        addObject(lockLever, 635, 160);

        addGlyph(Element.BAYANGAN, 742, 225);
        addPortal(Element.BAYANGAN, 742, 315);

        addSign("Dorong semua peti ke pelat tekanan (Raden), lalu tarik tuas untuk buka gerbang!", 330, 478);
        addSign("H = petunjuk", 710, 478);

        addObject(new HintPanel("Watu Lengkara", new String[]{
            "1. Gunakan Raden (Q) untuk mendorong keempat peti ke atas semua pelat tekanan.",
            "2. Tuas di dekat dinding kanan baru bisa diaktifkan setelah semua pelat tekanan aktif.",
            "3. Setelah semua pelat aktif, tarik tuas (SPACE) untuk membuka Gerbang Akhir.",
            "4. Masuk ke ruang glif, ambil Glif Bayangan, dan masuki portal!"
        }), GameState.WIDTH / 2, 18);
    }

    @Override
    public void onPlateChanged(PressurePlate plate) {
        updateGates();
    }

    @Override
    public void onLeverToggled(Lever lever) {
        updateGates();
    }

    private boolean allPlatesPressed() {
        if (plates == null || plates.isEmpty()) return false;
        for (PressurePlate p : plates) {
            if (!p.isPressed()) return false;
        }
        return true;
    }

    private void updateGates() {
        boolean allPressed = allPlatesPressed();

        if (lockLever != null) {
            lockLever.setLocked(!allPressed);
        }

        if (allPressed && !allPlatesWerePressed) {
            addObject(new FloatingText("Semua pelat aktif! Tarik tuas untuk membuka gerbang!", 18, new Color(180, 120, 255)),
                    GameState.WIDTH / 2, 110);
        }
        allPlatesWerePressed = allPressed;

        if (finalGate != null && lockLever != null) {
            finalGate.setOpen(allPressed && lockLever.isOn());
        }
    }
}
