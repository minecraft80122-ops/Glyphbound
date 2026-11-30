import greenfoot.*;
import java.io.*;
import java.util.HashMap;
import java.util.List;

/**
 * CollisionDebug - a developer overlay that SHOWS every collision shape and lets you EDIT it.
 *
 * It is added automatically to the overworld (MyWorld) and to the temple levels
 * (ExplorationWorld), so there is nothing to place by hand.
 *
 * The game has TWO collision systems, and this one class handles both:
 *
 *  1) OVERWORLD (MyWorld) - collision comes from a black/white MASK picture (images/mask_*.png),
 *     one mask pixel = one 4x4 "cell" of the map.
 *       red area     = blocked cells          blue strip  = map exits
 *       magenta ring = NPC blocking radius    cyan ring   = "press E" range
 *       dots         = the hero's 3 foot probes (green = walkable, red = blocked)
 *     EDIT MODE: paint cells with the mouse; the hero collides with your changes instantly.
 *                Press P to write the mask back to images/mask_*.png.
 *
 *  2) TEMPLES (ExplorationWorld) - collision comes from the bounding BOX of each Obstacle actor
 *     (Wall, Water, Gate, Barricade, Crate...) and of the Explorer's sprite.
 *     EDIT MODE: drag a box to move it, J/L = width, I/K = height.
 *                Press P to print the matching addWall(...) / addWater(...) lines to the
 *                Greenfoot console, then paste them into the level's buildLevel().
 *
 * Keys (all unused by the game itself):
 *   C  show / hide overlay        V  edit mode on / off        G  grid (every 32 px)
 *   Z / X  brush smaller / bigger (overworld)                  P  save mask / print code
 */
public class CollisionDebug extends Actor {

    // ---- key bindings: change a letter here if it ever clashes with the game ----
    private static final String KEY_SHOW = "c", KEY_EDIT = "v", KEY_GRID = "g";
    private static final String KEY_SMALLER = "z", KEY_BIGGER = "x", KEY_OUTPUT = "p";
    private static final String KEY_W_LESS = "j", KEY_W_MORE = "l", KEY_H_LESS = "i", KEY_H_MORE = "k";

    private static final int SNAP = 5;              // temple boxes move / resize in steps of 5 px
    private static final int MAX_BRUSH = 12;
    private static final int GRID = 32;

    // ---- colours ----
    private static final Color CLEAR = new Color(0, 0, 0, 0);
    private static final Color BLOCK_FILL = new Color(255, 40, 40, 85);
    private static final Color BLOCK_EDGE = new Color(255, 70, 70, 235);
    private static final Color WALK_DOT = new Color(60, 255, 90);
    private static final Color BAD_DOT = new Color(255, 60, 60);
    private static final Color TEXT = new Color(255, 255, 255);
    private static final Color PANEL_BG = new Color(0, 0, 0, 175);

    // Settings survive world changes (walking to another map, entering a temple).
    private static boolean sShow = false, sEdit = false, sGrid = false;
    private static int sBrush = 1;

    private final int W = GameState.WIDTH, H = GameState.HEIGHT;
    private GreenfootImage view;
    private boolean ready = false;
    private final HashMap<String, Boolean> keyWas = new HashMap<String, Boolean>();

    // mouse
    private int mouseX = -1, mouseY = -1;
    private boolean hasMouse = false, dragging = false;
    private Npc dragNpc = null;
    private int dragButton = 1;

    // status line ("Saved ...")
    private String status = "";
    private int statusTimer = 0;

    // overworld data
    private GreenfootImage mask;                    // THE SAME image object MyWorld uses for collision
    private boolean[][] blocked;                    // blocked[cellX][cellY], kept in sync with the mask
    private GreenfootImage layer;                   // full-map red overlay, drawn with the camera offset
    private int cell = 4, maskW, maskH;
    private int lastCx = -1, lastCy = -1;
    private boolean unsaved = false;

    // temple data
    private Obstacle sel = null;
    private GreenfootImage selOriginal = null;      // un-stretched copy so resizing never blurs
    private int selW, selH, grabDX, grabDY, resizeHold = 0;

    // ------------------------------------------------------------------ main loop
    public void act() {
        World w = getWorld();
        if (w == null) return;
        if (!ready) init(w);

        handleToggles();
        readMouse();

        view.clear();
        if (!sShow) return;

        if (w instanceof MyWorld) {
            drawOverworld((MyWorld) w);
        } else {
            drawTemple(w);
        }
        if (statusTimer > 0) statusTimer--;
    }

    private void init(World w) {
        view = new GreenfootImage(W, H);
        setImage(view);
        ready = true;
        if (w instanceof MyWorld) {
            mask = ((MyWorld) w).getWalkMask();
            maskW = mask.getWidth();
            maskH = mask.getHeight();
            cell = Math.max(1, MyWorld.MAP_W / maskW);
            blocked = new boolean[maskW][maskH];
            for (int x = 0; x < maskW; x++) {
                for (int y = 0; y < maskH; y++) {
                    blocked[x][y] = mask.getColorAt(x, y).getRed() <= 128;     // same rule as MyWorld.isWalkable
                }
            }
            layer = new GreenfootImage(maskW * cell, maskH * cell);
            for (int x = 0; x < maskW; x++) {
                for (int y = 0; y < maskH; y++) {
                    paintCell(x, y);
                }
            }
        }
    }

    // ------------------------------------------------------------------ input helpers
    private boolean pressed(String key) {
        boolean now = Greenfoot.isKeyDown(key);
        Boolean was = keyWas.get(key);
        keyWas.put(key, now);
        return now && (was == null || !was);
    }

    private void handleToggles() {
        if (pressed(KEY_SHOW)) sShow = !sShow;
        if (pressed(KEY_EDIT)) {
            sEdit = !sEdit;
            if (sEdit) sShow = true;
            dragging = false;
            sel = null;
        }
        if (pressed(KEY_GRID)) sGrid = !sGrid;
        if (pressed(KEY_SMALLER)) sBrush = Math.max(1, sBrush - 1);
        if (pressed(KEY_BIGGER)) sBrush = Math.min(MAX_BRUSH, sBrush + 1);
        if (pressed(KEY_OUTPUT) && sShow && getWorld() instanceof MyWorld) {
            saveMask((MyWorld) getWorld());
        }
        if (pressed("m") && sShow && !(getWorld() instanceof MyWorld)) {
            printTempleCode(getWorld());
        }
    }

    private void readMouse() {
        MouseInfo mi = Greenfoot.getMouseInfo();
        if (mi != null) {
            mouseX = mi.getX();
            mouseY = mi.getY();
            hasMouse = true;
        }
    }

    private void say(String text) {
        status = text;
        statusTimer = 300;
    }

    // ================================================================== OVERWORLD
    private void drawOverworld(MyWorld w) {
        int camX = w.getCamX(), camY = w.getCamY();

        view.drawImage(layer, -camX, -camY);
        if (sGrid) drawGrid(camX, camY);

        // map exits (the strips that load the neighbouring map)
        for (int[] z : w.getExitZones()) {
            view.setColor(new Color(60, 140, 255, 90));
            view.fillRect(z[0] - camX, z[1] - camY, z[2], z[3]);
            view.setColor(new Color(110, 180, 255, 255));
            view.drawRect(z[0] - camX, z[1] - camY, z[2] - 1, z[3] - 1);
        }

        // NPC blocking circles + "press E" ranges
        for (MapActor a : w.getObjects(MapActor.class)) {
            int sx = (int) Math.round(a.getMapX()) - camX, sy = (int) Math.round(a.getMapY()) - camY;
            if (a instanceof Npc) {
                view.setColor(new Color(255, 80, 255, 230));
                view.drawOval(sx - 16, sy - 16, 32, 32);
            }
            if (a instanceof Interactable) {
                view.setColor(new Color(80, 230, 255, 110));
                view.drawOval(sx - 60, sy - 60, 120, 120);
            }
        }

        // the hero's feet: 3 probes, exactly the ones Player.canStandAt uses
        Player p = w.getPlayer();
        double px = p.getMapX(), py = p.getMapY();
        boolean canStand = true;
        for (int dx = -6; dx <= 6; dx += 6) {
            boolean ok = w.isWalkable(px + dx, py);
            canStand &= ok;
            view.setColor(ok ? WALK_DOT : BAD_DOT);
            view.fillRect((int) Math.round(px + dx) - camX - 2, (int) Math.round(py) - camY - 2, 5, 5);
        }
        view.setColor(canStand ? WALK_DOT : BAD_DOT);
        view.drawLine((int) Math.round(px) - 6 - camX, (int) Math.round(py) - camY,
                (int) Math.round(px) + 6 - camX, (int) Math.round(py) - camY);

        // mouse hover cell / brush outline
        int mcx = -1, mcy = -1;
        if (hasMouse) {
            mcx = (mouseX + camX) / cell;
            mcy = (mouseY + camY) / cell;
            int r = sEdit ? sBrush - 1 : 0;
            view.setColor(sEdit ? new Color(255, 255, 0, 255) : new Color(255, 255, 255, 200));
            view.drawRect((mcx - r) * cell - camX, (mcy - r) * cell - camY,
                    (2 * r + 1) * cell - 1, (2 * r + 1) * cell - 1);
        }

        if (sEdit) editOverworld(camX, camY);

        // info panel
        String[] lines = new String[6];
        lines[0] = "COLLISION DEBUG   C show  V edit  G grid   [" + w.getArea() + "]";
        lines[1] = sEdit ? "EDIT  LMB = block   RMB = erase   Z/X brush " + sBrush + "   P = save mask"
                         + (unsaved ? "   *UNSAVED*" : "") : "(press V to edit the mask)";
        if (hasMouse && inRange(mcx, mcy)) {
            lines[2] = "Cell (" + mcx + "," + mcy + ")  map px (" + (mouseX + camX) + "," + (mouseY + camY) + ")  "
                    + (blocked[mcx][mcy] ? "BLOCKED" : "walkable");
        } else {
            lines[2] = "Cell: -";
        }
        lines[3] = "Hero feet (" + (int) px + "," + (int) py + ")  can stand: " + (canStand ? "YES" : "NO");
        lines[4] = "red = blocked   blue = exit   magenta = NPC   cyan = E range";
        lines[5] = statusTimer > 0 ? status : "";
        drawPanel(lines);
    }

    private boolean inRange(int cx, int cy) {
        return cx >= 0 && cy >= 0 && cx < maskW && cy < maskH;
    }

    private void drawGrid(int camX, int camY) {
        view.setColor(new Color(255, 255, 255, 40));
        for (int x = (-camX % GRID + GRID) % GRID; x < W; x += GRID) view.drawLine(x, 0, x, H);
        for (int y = (-camY % GRID + GRID) % GRID; y < H; y += GRID) view.drawLine(0, y, W, y);
    }

    /** Mouse painting: LMB blocks, RMB (or ctrl-click) erases. Dragging an NPC moves it. */
    private void editOverworld(int camX, int camY) {
        boolean press = Greenfoot.mousePressed(null);
        if (press) {
            MouseInfo mi = Greenfoot.getMouseInfo();
            dragButton = (mi != null) ? mi.getButton() : 1;
            dragNpc = null;
            if (dragButton == 1 && hasMouse) {
                for (Npc n : getWorld().getObjects(Npc.class)) {
                    double dx = (mouseX + camX) - n.getMapX();
                    double dy = (mouseY + camY) - n.getMapY();
                    if (dx * dx + dy * dy <= 24 * 24) {
                        dragNpc = n;
                        break;
                    }
                }
            }
            dragging = true;
            lastCx = -1;
            lastCy = -1;
        }
        if (dragging && hasMouse && (press || Greenfoot.mouseDragged(null))) {
            if (dragNpc != null) {
                dragNpc.setMapPosition(mouseX + camX, mouseY + camY);
                say(dragNpc.getClass().getSimpleName() + " at (" + (mouseX + camX) + ", " + (mouseY + camY) + ")");
            } else {
                int cx = (mouseX + camX) / cell, cy = (mouseY + camY) / cell;
                int fromX = (lastCx < 0) ? cx : lastCx, fromY = (lastCy < 0) ? cy : lastCy;
                paintLine(fromX, fromY, cx, cy, dragButton != 3);
                lastCx = cx;
                lastCy = cy;
            }
        }
        if (Greenfoot.mouseDragEnded(null) || Greenfoot.mouseClicked(null)) {
            if (dragNpc != null) {
                System.out.println(dragNpc.getClass().getSimpleName() + " -> ("
                        + (int) dragNpc.getMapX() + ", " + (int) dragNpc.getMapY() + ")");
            }
            dragging = false;
            dragNpc = null;
        }
    }

    /** Bresenham line between two cells so a fast drag leaves no gaps. */
    private void paintLine(int x0, int y0, int x1, int y1, boolean block) {
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            paintBrush(x0, y0, block);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx) { err += dx; y0 += sy; }
        }
    }

    private void paintBrush(int cx, int cy, boolean block) {
        int r = sBrush - 1;
        for (int y = cy - r; y <= cy + r; y++) {
            for (int x = cx - r; x <= cx + r; x++) {
                setCell(x, y, block);
            }
        }
    }

    /** Change one cell in the REAL mask (so collision changes at once) and in the red overlay. */
    private void setCell(int cx, int cy, boolean block) {
        if (!inRange(cx, cy) || blocked[cx][cy] == block) return;
        blocked[cx][cy] = block;
        mask.setColorAt(cx, cy, block ? Color.BLACK : Color.WHITE);
        for (int y = cy - 1; y <= cy + 1; y++) {                // neighbours too: their edge lines change
            for (int x = cx - 1; x <= cx + 1; x++) {
                paintCell(x, y);
            }
        }
        unsaved = true;
    }

    /** Draw one mask cell into the overlay: translucent fill, solid line where it touches walkable ground. */
    private void paintCell(int cx, int cy) {
        if (!inRange(cx, cy)) return;
        boolean b = blocked[cx][cy];
        for (int py = 0; py < cell; py++) {
            for (int px = 0; px < cell; px++) {
                Color c = CLEAR;
                if (b) {
                    boolean edge = (px == 0 && open(cx - 1, cy)) || (px == cell - 1 && open(cx + 1, cy))
                            || (py == 0 && open(cx, cy - 1)) || (py == cell - 1 && open(cx, cy + 1));
                    c = edge ? BLOCK_EDGE : BLOCK_FILL;
                }
                layer.setColorAt(cx * cell + px, cy * cell + py, c);
            }
        }
    }

    private boolean open(int cx, int cy) {
        return inRange(cx, cy) && !blocked[cx][cy];
    }

    /** Write the edited mask back to images/mask_*.png (the first save keeps a .bak copy of the original). */
    private void saveMask(MyWorld w) {
        try {
            java.io.File f = new java.io.File("images/" + w.getArea().maskFile);
            if (!f.exists()) throw new java.io.IOException("cannot find " + f.getAbsolutePath());
            java.io.File bak = new java.io.File(f.getPath() + ".bak");
            if (!bak.exists()) java.nio.file.Files.copy(f.toPath(), bak.toPath());

            java.awt.image.BufferedImage out =
                    new java.awt.image.BufferedImage(maskW, maskH, java.awt.image.BufferedImage.TYPE_BYTE_GRAY);
            for (int x = 0; x < maskW; x++) {
                for (int y = 0; y < maskH; y++) {
                    out.setRGB(x, y, blocked[x][y] ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            javax.imageio.ImageIO.write(out, "png", f);
            unsaved = false;
            say("Saved " + f.getPath());
            System.out.println("[CollisionDebug] saved " + f.getAbsolutePath());
        } catch (Exception e) {
            say("Save FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ================================================================== TEMPLES
    private void drawTemple(World w) {
        if (sel != null && sel.getWorld() == null) sel = null;           // it was removed (gate opened...)

        if (sGrid) drawGrid(0, 0);

        // where the hero's CENTRE may go (Explorer.isOutOfBounds)
        view.setColor(new Color(255, 230, 60, 200));
        view.drawRect(38, Scenery.DUNGEON_TOP + 12, W - 76, H - 38 - (Scenery.DUNGEON_TOP + 12));

        List<Obstacle> obstacles = w.getObjects(Obstacle.class);
        for (Obstacle o : obstacles) {
            drawBox(o, o == sel);
        }

        // the hero's own box: Greenfoot collides with the whole sprite rectangle
        for (Explorer e : w.getObjects(Explorer.class)) {
            GreenfootImage im = e.getImage();
            view.setColor(new Color(80, 240, 255, 255));
            view.drawRect(e.getX() - im.getWidth() / 2, e.getY() - im.getHeight() / 2,
                    im.getWidth() - 1, im.getHeight() - 1);
            view.drawLine(e.getX() - 4, e.getY(), e.getX() + 4, e.getY());
            view.drawLine(e.getX(), e.getY() - 4, e.getX(), e.getY() + 4);
        }

        Obstacle hover = hasMouse ? pick(w, mouseX, mouseY) : null;
        if (sEdit) editTemple(w, hover);

        String[] lines = new String[6];
        lines[0] = "COLLISION DEBUG   C show  V edit  G grid";
        lines[1] = sEdit ? "EDIT  drag a box to move (snap " + SNAP + ")   J/L width   I/K height   M = save collisions"
                         : "(press V to edit boxes)";
        Obstacle info = (sel != null) ? sel : hover;
        lines[2] = (info == null) ? "Box: -" : (sel != null ? "SELECTED " : "Hover ") + describe(info);
        lines[3] = "";
        for (Explorer e : w.getObjects(Explorer.class)) {
            lines[3] = "Hero box " + e.getImage().getWidth() + "x" + e.getImage().getHeight()
                    + " at (" + e.getX() + "," + e.getY() + ")";
        }
        lines[4] = "red wall  blue water  orange gate  yellow barricade  brown crate  purple target";
        lines[5] = statusTimer > 0 ? status : "";
        drawPanel(lines);
    }

    private void drawBox(Obstacle o, boolean selected) {
        GreenfootImage im = o.getImage();
        int bw = im.getWidth(), bh = im.getHeight();
        int x = o.getX() - bw / 2, y = o.getY() - bh / 2;

        boolean solid = isSolid(o);
        Color c = colorFor(o);
        if (solid) {
            view.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 70));
            view.fillRect(x, y, bw, bh);
        }
        view.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), solid ? 255 : 150));
        view.drawRect(x, y, bw - 1, bh - 1);

        if (selected) {
            view.setColor(Color.WHITE);
            view.drawRect(x - 2, y - 2, bw + 3, bh + 3);
            view.fillRect(x - 3, y - 3, 6, 6);
            view.fillRect(x + bw - 3, y - 3, 6, 6);
            view.fillRect(x - 3, y + bh - 3, 6, 6);
            view.fillRect(x + bw - 3, y + bh - 3, 6, 6);
        }
    }

    /** Same list as Explorer.isBlocked(): things that stop the hero from walking. */
    private boolean isSolid(Obstacle o) {
        if (o instanceof ToggleGate) return ((ToggleGate) o).blocksMovement();
        return o instanceof Wall || o instanceof Water || o instanceof Gate
                || o instanceof Barricade || o instanceof Crate;
    }

    private Color colorFor(Obstacle o) {
        if (o instanceof Wall) return new Color(255, 70, 70);
        if (o instanceof Water) return new Color(70, 150, 255);
        if (o instanceof Gate || o instanceof ToggleGate) return new Color(255, 150, 40);
        if (o instanceof Barricade) return new Color(235, 205, 60);
        if (o instanceof Crate) return new Color(190, 120, 60);
        if (o instanceof Target) return new Color(200, 100, 240);
        return new Color(220, 220, 220);
    }

    /** The smallest box under the point (so a small crate wins over a big wall behind it). */
    private Obstacle pick(World w, int x, int y) {
        Obstacle best = null;
        int bestArea = Integer.MAX_VALUE;
        for (Obstacle o : w.getObjects(Obstacle.class)) {
            GreenfootImage im = o.getImage();
            int bw = im.getWidth(), bh = im.getHeight();
            int left = o.getX() - bw / 2, top = o.getY() - bh / 2;
            if (x >= left && x < left + bw && y >= top && y < top + bh && bw * bh < bestArea) {
                best = o;
                bestArea = bw * bh;
            }
        }
        return best;
    }

    private void editTemple(World w, Obstacle hover) {
        boolean press = Greenfoot.mousePressed(null);
        if (press && hasMouse) {
            sel = hover;
            dragging = (sel != null);
            if (sel != null) {
                grabDX = sel.getX() - mouseX;
                grabDY = sel.getY() - mouseY;
                selOriginal = new GreenfootImage(sel.getImage());
                selW = sel.getImage().getWidth();
                selH = sel.getImage().getHeight();
            }
        }
        if (dragging && sel != null && hasMouse && Greenfoot.mouseDragged(null)) {
            sel.setLocation(snap(mouseX + grabDX), snap(mouseY + grabDY));
        }
        if (Greenfoot.mouseDragEnded(null) || Greenfoot.mouseClicked(null)) {
            dragging = false;
        }

        // resize with the keyboard: tap = one step, hold = repeat
        if (sel != null) {
            int dw = 0, dh = 0;
            if (Greenfoot.isKeyDown(KEY_W_LESS)) dw -= SNAP;
            if (Greenfoot.isKeyDown(KEY_W_MORE)) dw += SNAP;
            if (Greenfoot.isKeyDown(KEY_H_LESS)) dh -= SNAP;
            if (Greenfoot.isKeyDown(KEY_H_MORE)) dh += SNAP;
            if (dw != 0 || dh != 0) {
                resizeHold++;
                if (resizeHold == 1 || (resizeHold > 15 && resizeHold % 3 == 0)) {
                    selW = Math.max(SNAP * 2, selW + dw);
                    selH = Math.max(SNAP * 2, selH + dh);
                    GreenfootImage g = new GreenfootImage(selOriginal);
                    g.scale(selW, selH);                       // stretched look is fine: it is only a preview
                    sel.setImage(g);
                }
            } else {
                resizeHold = 0;
            }
        }
    }

    private int snap(int v) {
        return Math.round(v / (float) SNAP) * SNAP;
    }

    private String describe(Obstacle o) {
        GreenfootImage im = o.getImage();
        return o.getClass().getSimpleName() + " centre (" + o.getX() + "," + o.getY() + ")  size "
                + im.getWidth() + "x" + im.getHeight();
    }

    /** Save obstacle positions/sizes to a file AND print ready-to-paste level code. */
    private void printTempleCode(World w) {
        String fileName = "collisions_" + w.getClass().getSimpleName() + ".txt";
        List<Obstacle> obs = w.getObjects(Obstacle.class);
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            for (int i = 0; i < obs.size(); i++) {
                Obstacle o = obs.get(i);
                GreenfootImage im = o.getImage();
                out.println(i + "," + o.getClass().getSimpleName() + ","
                        + o.getX() + "," + o.getY() + "," + im.getWidth() + "," + im.getHeight());
            }
        } catch (IOException ex) {
            System.out.println("Failed to save " + fileName + ": " + ex.getMessage());
        }

        System.out.println("---- obstacles in " + w.getClass().getSimpleName()
                + " (saved to " + fileName + ") ----");
        for (Obstacle o : obs) {
            System.out.println("        " + codeFor(o));
        }
        System.out.println("---- note: addWallWithGap / addArrowSeal create several boxes; "
                + "edit those calls by hand ----");
        say("Saved to " + fileName + " (+ printed to console)");
    }

    /** Load any saved collision edits for a puzzle/temple world. */
    public static void loadTempleOverrides(World w) {
        File f = new File("collisions_" + w.getClass().getSimpleName() + ".txt");
        if (!f.exists()) return;
        List<Obstacle> obs = w.getObjects(Obstacle.class);
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.trim().split(",");
                if (parts.length != 6) continue;
                int idx = Integer.parseInt(parts[0]);
                String cls = parts[1];
                int x = Integer.parseInt(parts[2]);
                int y = Integer.parseInt(parts[3]);
                int bw = Integer.parseInt(parts[4]);
                int bh = Integer.parseInt(parts[5]);
                if (idx < 0 || idx >= obs.size()) continue;
                Obstacle o = obs.get(idx);
                if (!o.getClass().getSimpleName().equals(cls)) continue;
                o.setLocation(x, y);
                GreenfootImage im = o.getImage();
                if (im.getWidth() != bw || im.getHeight() != bh) {
                    GreenfootImage scaled = new GreenfootImage(im);
                    scaled.scale(bw, bh);
                    o.setImage(scaled);
                }
            }
        } catch (Exception ex) {
            System.out.println("Failed to load " + f.getName() + ": " + ex.getMessage());
        }
    }

    private String codeFor(Obstacle o) {
        int x = o.getX(), y = o.getY();
        int bw = o.getImage().getWidth(), bh = o.getImage().getHeight();
        if (o instanceof Wall) return "addWall(" + x + ", " + y + ", " + bw + ", " + bh + ");";
        if (o instanceof Water) return "addWater(" + x + ", " + y + ", " + bw + ", " + bh + ");";
        if (o instanceof Crate) return "addCrate(" + x + ", " + y + ");";
        if (o instanceof Barricade) return "addObject(new Barricade(" + bw + ", " + bh + "), " + x + ", " + y + ");";
        if (o instanceof ToggleGate) return "// ToggleGate " + bw + "x" + bh + " at (" + x + ", " + y + ")";
        if (o instanceof Gate) {
            return "addObject(new Gate(" + bw + ", " + bh + ", Scenery.wallColor(getArea())), " + x + ", " + y + ");";
        }
        return "// " + o.getClass().getSimpleName() + " at (" + x + ", " + y + ") size " + bw + "x" + bh;
    }

    // ================================================================== shared drawing
    private void drawPanel(String[] lines) {
        int y = 72;
        for (String s : lines) {
            if (s == null || s.length() == 0) continue;
            view.drawImage(new GreenfootImage(" " + s + " ", 13, TEXT, PANEL_BG), 4, y);
            y += 17;
        }
    }
}
