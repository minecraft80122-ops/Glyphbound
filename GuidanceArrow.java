import greenfoot.*;
import java.util.List;

/**
 * GuidanceArrow - an on-screen directional arrow + matching-colour indicator
 * overlapping the overworld map to guide the player to the next glyph (in order)
 * and finally to the Portuguese fort.
 */
public class GuidanceArrow extends Actor {

    private int tick = 0;

    public GuidanceArrow() {
        setImage(new GreenfootImage(48, 48));
    }

    public void act() {
        MyWorld world = (MyWorld) getWorld();
        if (world == null) return;
        Player p = world.getPlayer();
        if (p == null) return;

        tick++;

        // Determine next goal in order: AIR -> SURYA -> BAYANGAN -> PORT
        MapArea targetArea;
        Color color;
        if (!GameState.hasGlyph(Element.AIR)) {
            targetArea = MapArea.BOTTOM;
            color = Element.AIR.getColor();
        } else if (!GameState.hasGlyph(Element.SURYA)) {
            targetArea = MapArea.TOP_RIGHT;
            color = Element.SURYA.getColor();
        } else if (!GameState.hasGlyph(Element.BAYANGAN)) {
            targetArea = MapArea.TOP_LEFT;
            color = Element.BAYANGAN.getColor();
        } else {
            targetArea = MapArea.PORT;
            color = new Color(230, 90, 70);
        }

        double tx = p.getMapX();
        double ty = p.getMapY();

        if (world.getArea() == targetArea) {
            List<DomainGate> gates = world.getObjects(DomainGate.class);
            if (!gates.isEmpty()) {
                tx = gates.get(0).getMapX();
                ty = gates.get(0).getMapY();
            }
        } else if (world.getArea() == MapArea.TOWN) {
            double[] exitPos = world.getExitCenter(targetArea);
            if (exitPos != null) {
                tx = exitPos[0];
                ty = exitPos[1];
            }
        } else {
            double[] exitPos = world.getExitCenter(MapArea.TOWN);
            if (exitPos != null) {
                tx = exitPos[0];
                ty = exitPos[1];
            }
        }

        double dx = tx - p.getMapX();
        double dy = ty - p.getMapY();
        double angle = Math.atan2(dy, dx);
        double dist = Math.hypot(dx, dy);

        // Position in a ring around the player on screen, pulsing slightly
        double radius = Math.min(62.0, Math.max(36.0, dist * 0.4)) + Math.sin(tick * 0.14) * 4.0;
        int sx = (int) Math.round(p.getX() + Math.cos(angle) * radius);
        int sy = (int) Math.round(p.getY() + Math.sin(angle) * radius);
        sx = Math.max(32, Math.min(GameState.WIDTH - 32, sx));
        sy = Math.max(54, Math.min(GameState.HEIGHT - 68, sy));
        setLocation(sx, sy);

        drawArrow(color, angle);
    }

    private void drawArrow(Color c, double angle) {
        GreenfootImage g = new GreenfootImage(44, 44);
        int cx = 22, cy = 22;

        // Rotate arrow tip toward angle
        double cos = Math.cos(angle), sin = Math.sin(angle);
        double perpX = -sin, perpY = cos;

        int[] xs = {
            (int) Math.round(cx + cos * 15),
            (int) Math.round(cx - cos * 8 + perpX * 10),
            (int) Math.round(cx - cos * 3),
            (int) Math.round(cx - cos * 8 - perpX * 10)
        };
        int[] ys = {
            (int) Math.round(cy + sin * 15),
            (int) Math.round(cy - sin * 8 + perpY * 10),
            (int) Math.round(cy - sin * 3),
            (int) Math.round(cy - sin * 8 - perpY * 10)
        };

        // Soft outer glow matching the glyph color
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 85));
        g.fillOval(4, 4, 36, 36);

        // Dark outline for contrast over any map terrain
        g.setColor(new Color(15, 15, 25, 220));
        g.drawPolygon(xs, ys, 4);

        // Coloured arrow body
        g.setColor(c);
        g.fillPolygon(xs, ys, 4);

        // Small bright indicator dot in the centre
        g.setColor(Color.WHITE);
        g.fillOval(cx - 3, cy - 3, 6, 6);

        setImage(g);
    }
}
