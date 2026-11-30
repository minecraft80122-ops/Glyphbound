import greenfoot.*;

/**
 * SettingsButton - an on-screen gear button that opens SettingsWorld when clicked/tapped,
 * allowing access to the settings menu without a keyboard.
 */
public class SettingsButton extends TouchControl {

    private static final int SIZE = 36;

    public SettingsButton() {
        GreenfootImage img = new GreenfootImage("settings_btn.png");
        img.scale(SIZE, SIZE);
        setImage(img);
    }

    public void act() {
        if (Greenfoot.mousePressed(this)) {
            World current = getWorld();
            if (current != null) {
                Greenfoot.setWorld(new SettingsWorld(current));
            }
        }
    }
}
