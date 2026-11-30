import greenfoot.*;

/** Wall - a stone block. Nothing special: it just blocks walking and arrows. */
public class Wall extends Obstacle {

    public Wall(int w, int h, Color base) {
        // Invisible collision box: the dungeon map artwork already draws the stone walls.
        GreenfootImage g = new GreenfootImage(w, h);
        setImage(g);
    }
}
