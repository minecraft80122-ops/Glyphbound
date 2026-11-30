import greenfoot.*;
import java.util.List;

/**
 * Explorer - the ONE visible hero inside temple puzzle levels.
 *
 * Raden and Dyah are one Actor with a flag (isRaden). Q flips the flag and swaps the
 * artwork. Different abilities:
 *   Raden: slash wooden barricades, push crates          (SPACE)
 *   Dyah : shoot arrows at far targets over water        (SPACE)
 *
 * Also handles: pick up / place ShapeTokens, pull Levers, board / leave Boat.
 */
public class Explorer extends Actor {

    private static final int SPEED = 3;
    private static final double ART_SCALE = 0.65;

    private boolean isRaden = true;
    private int facingX = 1, facingY = 0;
    private boolean facingRight = true;
    private int actionCooldown = 0;
    private int hintCooldown = 0;
    private boolean qWasDown = false;
    private boolean spaceWasDown = false;
    private boolean moving = false;

    private CharacterArt radenArt, dyahArt;
    private HeroAnimator animator;

    /** Currently carried shape (null if empty-handed). */
    private ShapeToken carriedShape = null;

    public Explorer() {
        radenArt = CharacterArt.get(true, ART_SCALE);
        dyahArt = CharacterArt.get(false, ART_SCALE);
        animator = new HeroAnimator(radenArt);
        setImage(animator.next(true));
    }

    public boolean isRaden() { return isRaden; }
    public ShapeToken getCarriedShape() { return carriedShape; }

    /** Is the spot where I stand right now free (not inside a wall / water / gate, not off the floor)? */
    public boolean isSpotFree() {
        return !isBlocked() && !isOutOfBounds();
    }

    public void act() {
        // If we are a passenger on a boat, the boat drives movement
        if (isPassenger()) {
            handleSwitch();
            handleAction(); // still allow SPACE to disembark
            updateAnimation();
            if (actionCooldown > 0) actionCooldown--;
            if (hintCooldown > 0) hintCooldown--;
            return;
        }

        handleSwitch();
        handleMovement();
        handleAction();
        updateAnimation();
        if (actionCooldown > 0) actionCooldown--;
        if (hintCooldown > 0) hintCooldown--;
    }

    private boolean isPassenger() {
        World w = getWorld();
        if (w == null) return false;
        for (Boat b : w.getObjects(Boat.class)) {
            if (b.isBoarded() && b.getPassenger() == this) return true;
        }
        return false;
    }

    private void updateAnimation() {
        Sfx.walkingTemple(moving && !isPassenger());    // temple/ruin footsteps
        animator.setState(moving ? HeroAnimator.State.WALK : HeroAnimator.State.IDLE);
        setImage(animator.next(facingRight));
    }

    // ------------------------------------------------------------------ switching
    private void handleSwitch() {
        boolean qDown = Controls.isDown("q");
        if (qDown && !qWasDown) {
            isRaden = !isRaden;
            animator.setArt(isRaden ? radenArt : dyahArt);
            ((ExplorationWorld) getWorld()).setHudCharacter(isRaden);
            getWorld().addObject(new FloatingText(isRaden ? "Raden" : "Dyah", 20, Color.WHITE),
                    getX(), getY() - 45);
        }
        qWasDown = qDown;
    }

    // ------------------------------------------------------------------ movement
    private void handleMovement() {
        int dx = 0, dy = 0;
        if (Controls.isDown("left") || Controls.isDown("a")) dx -= SPEED;
        if (Controls.isDown("right") || Controls.isDown("d")) dx += SPEED;
        if (Controls.isDown("up") || Controls.isDown("w")) dy -= SPEED;
        if (Controls.isDown("down") || Controls.isDown("s")) dy += SPEED;

        moving = (dx != 0 || dy != 0);
        if (!moving) return;

        facingX = Integer.signum(dx);
        facingY = Integer.signum(dy);
        if (dx != 0) facingRight = dx > 0;

        if (dx != 0) tryMove(dx, 0);
        if (dy != 0) tryMove(0, dy);
    }

    private void tryMove(int dx, int dy) {
        int oldX = getX();
        int oldY = getY();
        setLocation(oldX + dx, oldY + dy);

        if (isRaden) {
            List<Crate> crates = getIntersectingObjects(Crate.class);
            for (Crate c : crates) {
                c.tryPush(dx, dy);
            }
        }

        if (isBlocked() || isOutOfBounds()) {
            boolean heavy = isTouching(Barricade.class) || isTouching(Crate.class);
            boolean gate = isTouching(Gate.class) || isTouchingClosedToggleGate();
            setLocation(oldX, oldY);
            showHint(heavy, gate);
        }
    }

    /** True if I overlap anything solid. (Water blocks walking too: only the Boat can cross it.) */
    private boolean isBlocked() {
        return isTouching(Wall.class) || isTouching(Barricade.class) || isTouching(Crate.class)
                || isTouching(Gate.class) || isTouching(Water.class) || isTouchingClosedToggleGate();
    }

    private boolean isTouchingClosedToggleGate() {
        for (ToggleGate tg : getIntersectingObjects(ToggleGate.class)) {
            if (tg.blocksMovement()) return true;
        }
        return false;
    }

    private boolean isOutOfBounds() {
        return getX() < 38 || getX() > getWorld().getWidth() - 38
                || getY() < Scenery.DUNGEON_TOP + 12 || getY() > getWorld().getHeight() - 38;
    }

    private void showHint(boolean heavy, boolean gate) {
        if (hintCooldown > 0) return;
        String msg = null;
        if (heavy && !isRaden) msg = "Terlalu berat! Tekan Q untuk Raden";
        else if (gate) msg = "Gerbang terkunci - cari cara membukanya!";
        if (msg != null) {
            getWorld().addObject(new FloatingText(msg, 18, Color.WHITE), getX(), getY() - 45);
            hintCooldown = 90;
        }
    }

    // ------------------------------------------------------------------ actions (SPACE)
    private void handleAction() {
        boolean spaceDown = Controls.isDown("space");
        if (!spaceDown || spaceWasDown || actionCooldown > 0) {
            spaceWasDown = spaceDown;
            return;
        }
        spaceWasDown = spaceDown;

        // Priority: boat board/disembark > shape place/pick > lever > combat actions
        if (tryBoat()) return;
        if (tryShapeInteract()) return;
        if (tryLever()) return;

        // Original combat-style actions
        if (isRaden) slash(); else shoot();
    }

    private boolean tryBoat() {
        // Disembark if already on a boat
        for (Boat b : getWorld().getObjects(Boat.class)) {
            if (b.isBoarded() && b.getPassenger() == this) {
                b.disembark();
                actionCooldown = 20;
                return true;
            }
        }
        // Board nearby boat
        List<Boat> near = getObjectsInRange(50, Boat.class);
        if (!near.isEmpty()) {
            near.get(0).board(this);
            actionCooldown = 20;
            return true;
        }
        return false;
    }

    private boolean tryShapeInteract() {
        // If carrying a shape, try to place it on a nearby pool
        if (carriedShape != null) {
            List<ShapePool> pools = getObjectsInRange(55, ShapePool.class);
            for (ShapePool pool : pools) {
                if (pool.tryPlace(carriedShape)) {
                    Sfx.play(Sfx.PICKUP);
                    carriedShape = null;
                    actionCooldown = 15;
                    // Notify world that a pool may have been completed
                    World w = getWorld();
                    if (w instanceof ShapePuzzleWorld) {
                        ((ShapePuzzleWorld) w).checkShapePuzzleComplete();
                    }
                    return true;
                }
            }
            // Drop on the ground if no pool accepted it
            carriedShape.drop();
            carriedShape.setLocation(getX() + facingX * 30, getY() + facingY * 20);
            carriedShape = null;
            actionCooldown = 15;
            getWorld().addObject(new FloatingText("Dijatuhkan", 14, Color.LIGHT_GRAY), getX(), getY() - 40);
            return true;
        }

        // Pick up a nearby free shape
        List<ShapeToken> tokens = getObjectsInRange(45, ShapeToken.class);
        for (ShapeToken t : tokens) {
            if (!t.isCarried()) {
                // Don't pick up tokens that are already sitting in a filled pool
                boolean inFilledPool = false;
                for (ShapePool p : getWorld().getObjects(ShapePool.class)) {
                    if (p.isFilled() && Math.abs(p.getX() - t.getX()) < 10 && Math.abs(p.getY() - t.getY()) < 10) {
                        inFilledPool = true;
                        break;
                    }
                }
                if (inFilledPool) continue;

                t.pickUp(this);
                Sfx.play(Sfx.PICKUP);
                carriedShape = t;
                actionCooldown = 15;
                getWorld().addObject(new FloatingText("Mengambil " + t.getType().getLabel(), 16, ShapeToken.colorFor(t.getType())),
                        getX(), getY() - 45);
                return true;
            }
        }
        return false;
    }

    private boolean tryLever() {
        List<Lever> levers = getObjectsInRange(45, Lever.class);
        if (!levers.isEmpty()) {
            levers.get(0).toggle();
            actionCooldown = 20;
            return true;
        }
        return false;
    }

    private void slash() {
        Sfx.play(Sfx.SLASH);
        actionCooldown = 25;
        animator.startAttack();
        int angle = (int) Math.toDegrees(Math.atan2(facingY, facingX));
        getWorld().addObject(new SlashEffect(angle, Color.WHITE),
                getX() + facingX * 36, getY() + facingY * 36);
        List<Barricade> nearby = getObjectsInRange(95, Barricade.class);
        for (Barricade b : nearby) {
            b.slash();
        }
    }

    private void shoot() {
        Sfx.play(Sfx.ARROW);
        actionCooldown = 30;
        animator.startAttack();
        getWorld().addObject(new Arrow(facingX, facingY, 12),
                getX() + facingX * 28, getY() + facingY * 28);
    }
}
