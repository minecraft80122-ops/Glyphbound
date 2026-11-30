/** Ki Ageng, the village male elder. His words change with how many glyphs you own. */
public class Male_ElderNpc extends Npc {

    public Male_ElderNpc() {
        super("Ki Ageng", "npc/male_Elder.png");
    }

    @Override
    protected String[] getLines() {
        int glyphs = GameState.glyphCount();
        if (glyphs == 0) {
            return new String[]{
                "Raden, Dyah... syukurlah kalian sampai ke sini dengan selamat.",
                "Portugis telah menyerbu desa kalian dan menewaskan ayah serta ibu kalian, bersama seluruh warga lainnya. Kalian sungguh beruntung masih dapat meloloskan diri.",
                "Orang tua kalian meninggalkan sesuatu untuk kalian, bukan?",
                "Benda itu hanya dapat digunakan oleh darah keturunan keluarga kalian. Tiga reruntuhan menyimpan Glif itu: Candi Tirta Amerta di jalan selatan, Menara Surya Kencana di jalan timur laut, dan Gua Watu Lengkara di jalan barat laut. Jalan menuju Benteng Portugis ada di utara.",
                "Dengan kekuatan ketiga Glif itu, kalian akan sanggup mengalahkan para penjajah Portugis dan membalaskan dendam kalian.",
                "Ini, bawalah peta ini. Peta ini akan menuntun kalian ke ketiga candi itu. Saya yakin, jika itu kalian, kalian pasti sanggup melakukannya.",
                "Semoga keberuntungan selalu berpihak pada kalian. Hanya sejauh inilah saya dapat membantu."
            };
        } else if (glyphs < 3) {
            return new String[]{
                "Kalian sudah membawa " + glyphs + " dari 3 Glif. Bagus sekali!",
                "Jangan lengah. Candi yang tersisa lebih berbahaya."
            };
        } else {
            return new String[]{
                "Tiga Glif sudah bersatu! Demak berutang budi pada kalian.",
                "Pergilah ke Benteng Portugis di utara dan patahkan segelnya!"
            };
        }
    }
}
