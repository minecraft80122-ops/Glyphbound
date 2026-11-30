import greenfoot.*;

/** Crate - a heavy wooden box. Only RADEN can push it (see Explorer.tryMove). */
public class Crate extends Obstacle {

    public static final int SIZE = 50;

    public Crate() {
        GreenfootImage g = new GreenfootImage("crate_box.png");
        g.scale(SIZE, SIZE);
        setImage(g);
    }

    /**
     * Try to slide the crate by (dx, dy). Returns true if it moved.
     * The crate refuses if it would hit another obstacle or leave the floor area.
     */
    public boolean tryPush(int dx, int dy) {
        int oldX = getX();
        int oldY = getY();
        setLocation(oldX + dx, oldY + dy);                     // move first, then check

        int half = SIZE / 2;
        boolean outside = getX() - half < 36
                || getX() + half >= getWorld().getWidth() - 36
                || getY() - half < Scenery.DUNGEON_TOP
                || getY() + half >= getWorld().getHeight() - 36;

        if (outside || isTouching(Obstacle.class)) {           // blocked!
            setLocation(oldX, oldY);                           // undo the move
            return false;
        }
        return true;
    }
}
