import greenfoot.*;

/**
 * Element - an ENUM (enumeration).
 *
 * An enum is a special class that has a FIXED list of possible values.
 * Here the only possible values are AIR, SURYA and BAYANGAN, so Java will never
 * let us accidentally create a "fourth" element by typo (unlike using Strings).
 *
 * Each value also carries DATA (a display name and a colour), which we pass to
 * the enum's constructor. Enums can have fields, constructors and methods just
 * like normal classes.
 */
public enum Element {

    // Each line below calls the constructor further down.
    // The colour of each element matches its glyph picture (blue / red / purple).
    AIR("Glif Air", new Color(70, 160, 255), "glyph_air.png"),
    SURYA("Glif Surya", new Color(235, 85, 60), "glyph_surya.png"),
    BAYANGAN("Glif Bayangan", new Color(160, 90, 210), "glyph_bayangan.png");

    // 'final' = the value can never change after the constructor sets it.
    private final String displayName;
    private final Color color;
    private final String glyphFile;       // the glyph artwork (images folder)

    // Enum constructors are always private (implicitly); only the lines above can call it.
    Element(String displayName, Color color, String glyphFile) {
        this.displayName = displayName;   // 'this.' means "the field of THIS object"
        this.color = color;
        this.glyphFile = glyphFile;
    }

    /** A fresh copy of the glyph picture, scaled so that it is 'width' pixels wide (height keeps its proportion). */
    public GreenfootImage glyphImage(int width) {
        GreenfootImage img = new GreenfootImage(glyphFile);
        int height = Math.max(1, img.getHeight() * width / img.getWidth());
        img.scale(width, height);
        return img;
    }

    // Getters: the fields are private (ENCAPSULATION), so other classes read them via methods.
    public String getDisplayName() {
        return displayName;
    }

    public Color getColor() {
        return color;
    }
}
