import greenfoot.*;

/**
 * MenuWorld - an ABSTRACT base class for all "press ENTER to continue" screens.
 *
 * ABSTRACT class = a half-finished class. You cannot write "new MenuWorld()".
 * It exists only to be EXTENDED. It contains shared code (the ENTER handling)
 * and declares an abstract method onConfirm() that every child MUST implement.
 * This is INHERITANCE + the "template method" idea: parent controls the flow,
 * children fill in the blanks.
 */
public abstract class MenuWorld extends World {

    // Without this, an ENTER press that was still held down from the previous
    // screen would instantly skip the new screen.
    private boolean enterReleased = false;
    private int framesOpen = 0;                 // how long this screen has been showing (used to ignore a leftover tap)

    public MenuWorld() {
        // 'super(...)' calls the constructor of the parent class (World).
        super(GameState.WIDTH, GameState.HEIGHT, 1);
    }

    /** Runs every frame (Greenfoot calls act() automatically). */
    public void act() {
        framesOpen++;
        String track = musicTrack();
        if (track != null) Sfx.music(track);
        if (!Controls.isDown("enter")) {
            enterReleased = true;               // the key has been let go at least once
        } else if (enterReleased) {
            onConfirm();                        // children decide what happens
            return;
        }
        if (tapped()) onConfirm();              // touch: tapping the screen = ENTER
    }

    /**
     * True when a finger / mouse button went DOWN on the screen this frame (only when touch controls are on).
     * We use the moment of pressing (not releasing), so letting go of the button that opened this
     * screen can never count as a tap. Presses during the first moments are ignored as well.
     */
    protected boolean tapped() {
        if (!GameState.TOUCH_CONTROLS || framesOpen <= 20 || !Greenfoot.mousePressed(null)) return false;
        for (SettingsButton btn : getObjects(SettingsButton.class)) {
            if (Greenfoot.mousePressed(btn)) return false;
        }
        return true;
    }

    /** Child worlds that override act() call this once per frame to keep the tap timer running. */
    protected void countFrame() {
        framesOpen++;
    }

    /** Which music plays on this screen. A child can override this (null = no music). */
    protected String musicTrack() {
        return Sfx.MUSIC_CALM;
    }

    /** Called when the player presses ENTER. Each child class defines it. */
    protected abstract void onConfirm();

    /** Helper: put a horizontally-centred line of text on screen at height y. */
    protected void addText(String text, int size, Color color, int y) {
        addObject(new Label(text, size, color), getWidth() / 2, y);
    }
}
