import greenfoot.*;

/**
 * The title screen. The whole screen (logo, controls box and "Tekan ENTER untuk Mulai")
 * is one finished picture: images/title.png. Pressing ENTER starts the intro cutscene.
 */
public class TitleWorld extends MenuWorld {

    public TitleWorld() {
        GameState.reset();
        setBackground(new GreenfootImage("title.png"));
        addObject(new SettingsButton(), 32, 32);
    }

    protected void onConfirm() {
        Greenfoot.setWorld(GameState.buildStage(GameState.STAGE_INTRO));
    }
}
