import greenfoot.*;

/**
 * TouchControl - the common PARENT of every on-screen touch control (DPad, TouchButton).
 *
 * It has no code of its own. Its job is to be one shared "type" so a world can say
 * setPaintOrder(TouchControl.class, ...) and keep ALL touch buttons drawn above the game.
 * (INHERITANCE: DPad and TouchButton both ARE a TouchControl.)
 */
public abstract class TouchControl extends Actor {
}
