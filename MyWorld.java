import greenfoot.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MyWorld - the OVERWORLD: the big maps that you walk around.
 * (Your original MyWorld, rebuilt around a camera and extended to FIVE maps, see MapArea.)
 *
 * How it works:
 *  - Each map picture (1536x1024) is much bigger than the 800x500 window.
 *  - We keep a camera position (camX, camY) and every frame draw the part of the map
 *    the camera sees onto the world background.
 *  - Characters/gates are MapActors that know their position on the MAP; we place them
 *    on screen relative to the camera.
 *  - Walking is limited by the map's MASK picture (images/mask_*.png): a small black/white
 *    picture where ONE pixel stands for a 4x4 pixel square of the map. White = walkable,
 *    black = blocked (buildings, trees, rocks, fences). You can edit it in any paint program
 *    to fix places where the hero gets stuck!
 *  - Walking into the edge of a map, where a trail leaves the picture, loads the neighbouring
 *    map (see buildExits). Ruins and the Portuguese fort have a glowing gate: press E / ENTER.
 */
public class MyWorld extends World {

    public static final int MAP_W = 1536;
    public static final int MAP_H = 1024;
    private static final int EDGE = 10;                 // how close to the map border counts as "leaving the map"

    /** A trail that leaves the map at one edge and arrives on another map. */
    private static class Exit {
        final char edge;                // 'N', 'S', 'W' or 'E'
        final int from, to;             // the stretch of that edge (x for N/S, y for W/E) where leaving works
        final MapArea target;           // the map we arrive on
        final double spawnX, spawnY;    // where we arrive (map pixels, a little inside the target map)
        final String label;             // shown on screen when the hero is close to it

        Exit(char edge, int from, int to, MapArea target, double spawnX, double spawnY, String label) {
            this.edge = edge;
            this.from = from;
            this.to = to;
            this.target = target;
            this.spawnX = spawnX;
            this.spawnY = spawnY;
            this.label = label;
        }
    }

    private final MapArea area;
    private final ArrayList<Exit> exits = new ArrayList<Exit>();
    private GreenfootImage mapImage;
    private GreenfootImage walkMask;
    private double camX, camY;
    private int lastDrawnX = -9999, lastDrawnY = -9999;

    private Player player;
    private DialogueBox dialogue = null;               // null = nobody is talking
    private Label objectiveLabel, promptLabel;
    private boolean deckKeyWasDown = true;                // true at first so a key held from the last screen is ignored

    /** Appears on the map (and the spot) the hero last left; the town at the start of a game. */
    public MyWorld() {
        this(GameState.getReturnArea(), GameState.getReturnX(), GameState.getReturnY());
    }

    public MyWorld(MapArea area, double startX, double startY) {
        // 'false' = NOT bounded: actors may be placed outside the window (they are just off-camera).
        super(GameState.WIDTH, GameState.HEIGHT, 1, false);
        this.area = area;

        mapImage = new GreenfootImage(area.imageFile);
        walkMask = new GreenfootImage(area.maskFile);

        // First in the list = drawn on top.
        setPaintOrder(DialogueBox.class, TouchControl.class, Label.class, GlyphHud.class, MiniMap.class,
                FloatingText.class, CollisionDebug.class, GuidanceArrow.class, Vignette.class, Player.class, Npc.class, DomainGate.class);

        buildExits();
        buildWorld(startX, startY);
        buildHud();

        // Start with the camera already centred on the hero (no sliding at the start).
        camX = clampCamX(player.getMapX() - GameState.WIDTH / 2.0);
        camY = clampCamY(player.getMapY() - GameState.HEIGHT / 2.0);
        drawMap();
        syncActors();
    }

    // ------------------------------------------------------------------ building the level
    /** Which trails lead where. The mask decides where the trail physically is; this says where it goes. */
    private void buildExits() {
        switch (area) {
            case TOWN:
                exits.add(new Exit('N', 700, 860, MapArea.PORT,      705, 985,  "Benteng Portugis"));
                exits.add(new Exit('S', 700, 840, MapArea.BOTTOM,    778, 45,   "Reruntuhan Selatan"));
                exits.add(new Exit('W', 600, 680, MapArea.TOP_LEFT,  1262, 985, "Reruntuhan Barat Laut"));
                exits.add(new Exit('E', 315, 395, MapArea.TOP_RIGHT, 1015, 985, "Reruntuhan Timur Laut"));
                break;
            case BOTTOM:
                exits.add(new Exit('N', 700, 860, MapArea.TOWN, 770, 975, "Pusat Kota Demak"));
                break;
            case TOP_RIGHT:
                exits.add(new Exit('S', 980, 1080, MapArea.TOWN, 1495, 350, "Pusat Kota Demak"));
                break;
            case TOP_LEFT:
                exits.add(new Exit('S', 1230, 1310, MapArea.TOWN, 40, 640, "Pusat Kota Demak"));
                break;
            default:   // PORT
                exits.add(new Exit('S', 650, 760, MapArea.TOWN, 780, 45, "Pusat Kota Demak"));
                break;
        }
    }

    private void buildWorld(double startX, double startY) {
        switch (area) {
            case TOWN:
                // ---- villagers (positions are in MAP pixels = where their feet stand) ----
                addMapActor(new Male_ElderNpc(), 815, 395);
                addMapActor(new Female_ElderNpc(), 735, 400);
                addMapActor(new FarmerNpc(), 395, 625);
                addMapActor(new FishermanNpc(), 892, 589);
                break;
            case BOTTOM:
                addMapActor(new DomainGate("Candi Tirta Amerta", Element.AIR, GameState.STAGE_TIRTA_EXPLORE, 0), 770, 816);
                break;
            case TOP_RIGHT:
                addMapActor(new DomainGate("Menara Surya Kencana", Element.SURYA, GameState.STAGE_SURYA_EXPLORE, 0), 785, 690);
                break;
            case TOP_LEFT:
                addMapActor(new DomainGate("Gua Watu Lengkara", Element.BAYANGAN, GameState.STAGE_WATU_EXPLORE, 0), 505, 585);
                break;
            default:   // PORT: in front of the Portuguese fort gate
                addMapActor(new DomainGate("Pasukan Portugis", null, GameState.STAGE_FINAL_BATTLE, GameState.GLYPHS_FOR_PORT), 770, 792);
                break;
        }

        // ---- the hero (a spot that is not walkable, e.g. right after a fight, is moved to the nearest one) ----
        player = new Player();
        double[] start = nearestWalkable(startX, startY);
        addMapActor(player, start[0], start[1]);
        GameState.setReturnPoint(area, start[0], start[1]);

        // ---- screen effects ----
        addObject(new Vignette(GameState.WIDTH, GameState.HEIGHT), GameState.WIDTH / 2, GameState.HEIGHT / 2);
    }

    private void buildHud() {
        addObject(new GlyphHud(), 110, 30);
        addObject(new MiniMap(area), GameState.WIDTH - 98, 68);
        addObject(new Label(" TAB = Dek & Status ", 14, new Color(255, 230, 150), new Color(0, 0, 0, 150)), 110, 66);
        TouchHud.addMapControls(this);                     // on-screen walk pad + buttons (GameState.TOUCH_CONTROLS)
        addObject(new SettingsButton(), 28, 78);
        addObject(new Label(" " + area.title + " ", 18, new Color(255, 230, 150), new Color(0, 0, 0, 150)),
                GameState.WIDTH / 2, 18);
        objectiveLabel = new Label(" ", 17, Color.WHITE, new Color(0, 0, 0, 150));
        addObject(objectiveLabel, GameState.WIDTH / 2, GameState.HEIGHT - 16);
        promptLabel = new Label(" ", 20, new Color(255, 230, 120), new Color(0, 0, 0, 170));
        addObject(promptLabel, GameState.WIDTH / 2, GameState.HEIGHT - 48);

        // Developer overlay: C = show collision, V = edit it (see CollisionDebug).
        // Only added when GameState.DEV_TOOLS is true, so players never trigger it by accident.
        if (GameState.DEV_TOOLS) addObject(new CollisionDebug(), GameState.WIDTH / 2, GameState.HEIGHT / 2);
        addObject(new GuidanceArrow(), GameState.WIDTH / 2, GameState.HEIGHT / 2);
    }

    private void addMapActor(MapActor actor, double mapX, double mapY) {
        actor.setMapPosition(mapX, mapY);
        addObject(actor, 0, 0);                        // real screen position is set by syncActors()
    }

    // ------------------------------------------------------------------ every frame
    public void act() {
        Sfx.music(Sfx.MUSIC_CALM);

        // TAB (or M) opens the deck & status screen. "Edge detection": only the moment the
        // key goes down counts, so holding it does not reopen the screen over and over.
        boolean deckKey = Controls.isDown("tab") || Controls.isDown("m");
        boolean openDeck = deckKey && !deckKeyWasDown && !isDialogueOpen();
        deckKeyWasDown = deckKey;
        if (openDeck) {
            Greenfoot.setWorld(new DeckViewWorld(this));
            return;
        }

        updateCamera();
        drawMap();
        syncActors();
        updateHud();
        checkExits();
    }

    private void updateCamera() {
        double targetX = clampCamX(player.getMapX() - GameState.WIDTH / 2.0);
        double targetY = clampCamY(player.getMapY() - GameState.HEIGHT / 2.0);
        camX += (targetX - camX) * 0.15;               // move 15% of the way each frame = smooth follow
        camY += (targetY - camY) * 0.15;
    }

    private double clampCamX(double x) {
        return Math.max(0, Math.min(MAP_W - GameState.WIDTH, x));
    }

    private double clampCamY(double y) {
        return Math.max(0, Math.min(MAP_H - GameState.HEIGHT, y));
    }

    /** Paint the visible part of the map onto the world background. */
    private void drawMap() {
        int cx = (int) Math.round(camX);
        int cy = (int) Math.round(camY);
        if (cx == lastDrawnX && cy == lastDrawnY) return;      // camera didn't move: nothing to redraw
        getBackground().drawImage(mapImage, -cx, -cy);
        lastDrawnX = cx;
        lastDrawnY = cy;
    }

    /** Put every MapActor at (mapX - camX, mapY - camY) on the screen. */
    private void syncActors() {
        int cx = (int) Math.round(camX);
        int cy = (int) Math.round(camY);
        List<MapActor> actors = getObjects(MapActor.class);
        for (MapActor a : actors) {
            a.syncToCamera(cx, cy);
        }
    }

    private void updateHud() {
        // Objective text depends on progress, in glyph collection order.
        int glyphs = GameState.glyphCount();
        if (!GameState.hasGlyph(Element.AIR)) {
            objectiveLabel.setText(" Tujuan (1/3): Ambil Glif Air di Selatan (Reruntuhan Selatan) [" + glyphs + "/3] ");
        } else if (!GameState.hasGlyph(Element.SURYA)) {
            objectiveLabel.setText(" Tujuan (2/3): Ambil Glif Surya di Timur (Reruntuhan Timur Laut) [" + glyphs + "/3] ");
        } else if (!GameState.hasGlyph(Element.BAYANGAN)) {
            objectiveLabel.setText(" Tujuan (3/3): Ambil Glif Bayangan di Barat (Reruntuhan Barat Laut) [" + glyphs + "/3] ");
        } else {
            objectiveLabel.setText(" Tujuan: Kalahkan penjajah di Benteng Portugis (Utara)! ");
        }

        // Prompt for the closest thing you can interact with, or the trail you are standing next to.
        String text = " ";
        if (!isDialogueOpen()) {
            Interactable near = findInteractable(player.getMapX(), player.getMapY());
            Exit trail = nearExit(player.getMapX(), player.getMapY());
            if (near != null) {
                text = " " + near.getPrompt() + " ";
            } else if (trail != null) {
                text = " Jalan menuju " + trail.label + " ";
            }
        }
        promptLabel.setText(text);
    }

    // ------------------------------------------------------------------ leaving the map
    /** Walking into a border where a trail leaves the map loads the neighbouring map. */
    private void checkExits() {
        if (isDialogueOpen()) return;
        Exit e = exitTouched(player.getMapX(), player.getMapY(), EDGE);
        if (e != null) {
            if (e.target == MapArea.PORT && GameState.glyphCount() < GameState.GLYPHS_FOR_PORT) {
                player.setMapPosition(player.getMapX(), EDGE + 16);
                openDialogue("Benteng Portugis", new String[]{
                    "Kamu belum cukup kuat untuk melawan para penjajah Portugis.",
                    "Kumpulkan ketiga glif dan kembali("
                        + GameState.glyphCount() + "/" + GameState.GLYPHS_FOR_PORT + ")."
                });
                return;
            }
            GameState.setReturnPoint(e.target, e.spawnX, e.spawnY);
            Greenfoot.setWorld(new MyWorld(e.target, e.spawnX, e.spawnY));
        }
    }

    /** The exit whose border strip (within 'range' px of the edge) contains the point, or null. */
    private Exit exitTouched(double x, double y, int range) {
        for (Exit e : exits) {
            switch (e.edge) {
                case 'N': if (y <= range && x >= e.from && x <= e.to) return e; break;
                case 'S': if (y >= MAP_H - range && x >= e.from && x <= e.to) return e; break;
                case 'W': if (x <= range && y >= e.from && y <= e.to) return e; break;
                default:  if (x >= MAP_W - range && y >= e.from && y <= e.to) return e; break;
            }
        }
        return null;
    }

    private Exit nearExit(double x, double y) {
        return exitTouched(x, y, 70);
    }

    // ------------------------------------------------------------------ collision
    /** Is the map point (x, y) walkable according to the mask picture of this map? */
    public boolean isWalkable(double x, double y) {
        int mx = (int) (x * walkMask.getWidth() / MAP_W);      // the mask is smaller than the map
        int my = (int) (y * walkMask.getHeight() / MAP_H);
        if (x < 0 || y < 0 || mx >= walkMask.getWidth() || my >= walkMask.getHeight()) {
            return false;                              // outside the map
        }
        return walkMask.getColorAt(mx, my).getRed() > 128;      // white-ish = walkable
    }

    /** True if a hero (feet ~12px wide) can stand at this map point. */
    private boolean canStand(double x, double y) {
        return isWalkable(x - 6, y) && isWalkable(x + 6, y) && isWalkable(x, y);
    }

    /** The closest standable point to (x, y), searching in growing squares. Used for the hero's start. */
    private double[] nearestWalkable(double x, double y) {
        if (canStand(x, y)) return new double[]{x, y};
        for (int r = 4; r < 300; r += 4) {
            double bestD = Double.MAX_VALUE;
            double[] best = null;
            for (int dx = -r; dx <= r; dx += 4) {
                for (int dy = -r; dy <= r; dy += 4) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != r) continue;       // only the ring of this radius
                    if (canStand(x + dx, y + dy) && dx * dx + dy * dy < bestD) {
                        bestD = dx * dx + dy * dy;
                        best = new double[]{x + dx, y + dy};
                    }
                }
            }
            if (best != null) return best;
        }
        return new double[]{x, y};
    }

    /** Villagers are solid: the player can't walk through them. */
    public boolean isBlockedByNpc(double x, double y) {
        List<Npc> npcs = getObjects(Npc.class);
        for (Npc n : npcs) {
            if (n.distanceTo(x, y) < 16) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ interaction & dialogue
    /** Find the closest Interactable within 60 map pixels of (x, y), or null if none. */
    public Interactable findInteractable(double x, double y) {
        Interactable best = null;
        double bestDist = 60;
        List<MapActor> actors = getObjects(MapActor.class);
        for (MapActor a : actors) {
            if (a instanceof Interactable) {                    // is this actor an Interactable?
                double d = a.distanceTo(x, y);
                if (d < bestDist) {
                    bestDist = d;
                    best = (Interactable) a;                    // cast: treat it as an Interactable
                }
            }
        }
        return best;
    }

    public void openDialogue(String speaker, String[] lines) {
        if (dialogue != null) return;
        dialogue = new DialogueBox(speaker, lines);
        addObject(dialogue, GameState.WIDTH / 2, GameState.HEIGHT - 80);
    }

    public void closeDialogue() {
        if (dialogue != null) {
            removeObject(dialogue);
            dialogue = null;
        }
    }

    public boolean isDialogueOpen() {
        return dialogue != null;
    }

    public Player getPlayer() {
        return player;
    }

    // ---- read-only access for the CollisionDebug overlay ----
    /** The live collision mask (editing it changes collision immediately). */
    public GreenfootImage getWalkMask() {
        return walkMask;
    }

    public int getCamX() {
        return (int) Math.round(camX);
    }

    public int getCamY() {
        return (int) Math.round(camY);
    }

    /** Every map-exit strip as {x, y, width, height} in MAP pixels. */
    public List<int[]> getExitZones() {
        List<int[]> zones = new ArrayList<int[]>();
        for (Exit e : exits) {
            switch (e.edge) {
                case 'N': zones.add(new int[]{e.from, 0, e.to - e.from, EDGE}); break;
                case 'S': zones.add(new int[]{e.from, MAP_H - EDGE, e.to - e.from, EDGE}); break;
                case 'W': zones.add(new int[]{0, e.from, EDGE, e.to - e.from}); break;
                default:  zones.add(new int[]{MAP_W - EDGE, e.from, EDGE, e.to - e.from}); break;
            }
        }
        return zones;
    }

    public MapArea getArea() {
        return area;
    }

    /** Centre (mapX, mapY) of the exit leading to 'target', or null if none on this map. */
    public double[] getExitCenter(MapArea target) {
        for (Exit e : exits) {
            if (e.target == target) {
                double mid = (e.from + e.to) / 2.0;
                switch (e.edge) {
                    case 'N': return new double[]{mid, 10};
                    case 'S': return new double[]{mid, MAP_H - 10};
                    case 'W': return new double[]{10, mid};
                    default:  return new double[]{MAP_W - 10, mid};
                }
            }
        }
        return null;
    }
}
