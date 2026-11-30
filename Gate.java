import greenfoot.*;

/** Gate - a sealed stone door. It opens when its linked Target is hit by an arrow. */
public class Gate extends Obstacle {

    public Gate(int w, int h, Color wallColor) {
        GreenfootImage g = new GreenfootImage("door_big.png");
        g.scale(w, h);
        setImage(g);
    }

    /** Open the gate: show a message and remove myself. */
    public void open() {
        World world = getWorld();
        Sfx.play(Sfx.GATE);
        world.addObject(new FloatingText("Gerbang terbuka!", 22, new Color(255, 230, 120)), getX(), getY() - 30);
        world.removeObject(this);
    }
}
