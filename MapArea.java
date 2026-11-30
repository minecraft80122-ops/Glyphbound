/**
 * MapArea - an ENUM listing every walkable map picture of the overworld.
 *
 * Each map is a 1536x1024 picture plus a small black/white "mask" picture that says where the
 * hero may walk (white = walkable, black = blocked: buildings, trees, rocks, fences, water).
 * The mask is 384x256 pixels, so ONE mask pixel covers a 4x4 square of the map.
 *
 * How the maps connect (walk into the edge of the screen to travel):
 *
 *                    PORT (Benteng Portugis)
 *                              |  north
 *   TOP_LEFT  --- west ---   TOWN   --- east ---  TOP_RIGHT
 *   (Glif Bayangan)            |  south           (Glif Surya)
 *                            BOTTOM
 *                         (Glif Air)
 *
 * The connections themselves are written in MyWorld.buildExits().
 * Want to repaint a map or fix a place where the hero gets stuck? Edit the mask file
 * (images/mask_*.png) in any paint program - the map picture itself is never touched.
 */
public enum MapArea {

    //        picture            mask                  name shown on screen
    TOWN     ("map_town.png",     "mask_town.png",     "Pusat Kota Demak"),
    BOTTOM   ("map_bottom.png",   "mask_bottom.png",   "Reruntuhan Selatan"),
    TOP_RIGHT("map_topright.png", "mask_topright.png", "Reruntuhan Timur Laut"),
    TOP_LEFT ("map_topleft.png",  "mask_topleft.png",  "Reruntuhan Barat Laut"),
    PORT     ("map_port.png",     "mask_port.png",     "Benteng Portugis");

    public final String imageFile;
    public final String maskFile;
    public final String title;

    MapArea(String imageFile, String maskFile, String title) {
        this.imageFile = imageFile;
        this.maskFile = maskFile;
        this.title = title;
    }
}
