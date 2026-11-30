import greenfoot.*;

/**
 * HintPanel - always-visible hint bar at the top of exploration levels.
 * Press H to cycle / reveal the next hint.
 */
public class HintPanel extends Actor {

    private final String[] hints;
    private int index = 0;
    private boolean revealed = false;
    private boolean hWasDown = false;
    private final String title;

    public HintPanel(String title, String[] hints) {
        this.title = title;
        this.hints = hints;
        redraw();
    }

    public void act() {
        boolean hDown = Controls.isDown("h");
        if (hDown && !hWasDown) {
            if (!revealed) {
                revealed = true;
            } else {
                index = (index + 1) % hints.length;
            }
            redraw();
        }
        hWasDown = hDown;
    }

    private void redraw() {
        GreenfootImage g = new GreenfootImage(GameState.WIDTH, 36);
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, GameState.WIDTH, 36);

        String text;
        if (!revealed) {
            text = title + "   |   Tekan H untuk petunjuk";
        } else {
            text = "Petunjuk " + (index + 1) + "/" + hints.length + ": " + hints[index];
        }
        GreenfootImage t = new GreenfootImage(text, 16, Color.WHITE, new Color(0, 0, 0, 0));
        g.drawImage(t, 12, 9);
        setImage(g);
    }
}
