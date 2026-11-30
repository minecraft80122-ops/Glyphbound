/** Pak Sutar, a fisherman with a bit of lore. */
public class FishermanNpc extends Npc {

    public FishermanNpc() {
        super("Pak Sutar", "npc/fisherman.png");
    }

    @Override
    protected String[] getLines() {
        if (GameState.glyphCount() >= 3) {
            return new String[]{"Lihat! Segel di benteng Portugis mulai bergetar. Kalian bisa melawan mereka sekarang, jalannya ada di utara!"};
        }
        return new String[]{
            "Kapal-kapal Portugis itu tidak pernah pergi dari dermaga di benteng utara.",
            "Pasukan mereka terlalu kuat. Kata orang, hanya kekuatan tiga Glif yang bisa mengalahkannya.",
            "Kembalilah dengan ketiganya, Raden."
        };
    }
}
