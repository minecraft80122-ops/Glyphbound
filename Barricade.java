import greenfoot.*;

/** Barricade - wooden planks that only RADEN can cut down (2 slashes). */
public class Barricade extends Obstacle {

    private int hp = 2;
    private int w, h;

    public Barricade(int w, int h) {
        this.w = w;
        this.h = h;
        draw();
    }

    /** Called by Raden's sword. */
    public void slash() {
        hp--;
        Sfx.play(Sfx.SLASH);
        World world = getWorld();
        if (hp <= 0) {
            world.addObject(new FloatingText("Krak!", 20, Color.WHITE), getX(), getY() - 20);
            world.removeObject(this);          // the barricade disappears
        } else {
            draw();                            // redraw with a crack
        }
    }

    private void draw() {
        GreenfootImage g = new GreenfootImage(hp >= 2 ? "door_breakable_intact.png" : "door_breakable_cracked.png");
        g.scale(w, h);
        setImage(g);
    }
}
