/** Pak Jaka, a farmer with battle tips. */
public class FarmerNpc extends Npc {

    public FarmerNpc() {
        super("Pak Jaka", "npc/farmer.png");
    }

    @Override
    protected String[] getLines() {
        return new String[]{
            "Pertempuran memakai kartu! Tiap giliran kamu dapat 3 energi dan 5 kartu.",
            "Kartu Raden menandai musuh dengan lingkaran kuning. Kartu Dyah pada musuh bertanda jadi KOMBO x2!",
            "Setiap kartu mengisi bar Glif (kombo mengisi lebih banyak). Bila penuh, klik tombol Glif dan selesaikan teka-tekinya.",
            "Tenang saja: saat teka-teki Glif terbuka, musuh menunggu. Ada hitungan 3-2-1 dulu, dan waktu berhenti saat kamu hanya menonton.",
            "Bos punya perisai biru. Hanya kombo dan kekuatan Glif yang menghancurkannya dengan cepat."
        };
    }
}
