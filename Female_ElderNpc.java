/** Mbok Rukmini, a female elder who gives gameplay tips. */
public class Female_ElderNpc extends Npc {

    public Female_ElderNpc() {
        super("Mbok Rukmini", "npc/Female_Elder.png");
    }

    @Override
    protected String[] getLines() {
        return new String[]{
            "Di dalam candi, kayu penghalang hanya bisa ditebas Raden (SPACE).",
            "Peti berat juga hanya bisa didorong Raden.",
            "Sasaran di seberang air? Biarkan Dyah memanahnya: tekan Q, hadap ke sasaran, lalu SPACE.",
            "Tekan Q kapan saja untuk berganti pahlawan. Tersesat atau peti macet? Tekan R untuk mengulang candi."
        };
    }
}
