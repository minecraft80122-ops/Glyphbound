/**
 * ShapeType - the four shapes used in the Tirta Amerta pool puzzle.
 */
public enum ShapeType {
    CIRCLE("Lingkaran", 0),
    SQUARE("Persegi", 1),
    TRIANGLE("Segitiga", 2),
    DIAMOND("Belah Ketupat", 3);

    private final String label;
    private final int id;

    ShapeType(String label, int id) {
        this.label = label;
        this.id = id;
    }

    public String getLabel() { return label; }
    public int getId() { return id; }

    public static ShapeType fromId(int id) {
        for (ShapeType s : values()) {
            if (s.id == id) return s;
        }
        return CIRCLE;
    }
}
