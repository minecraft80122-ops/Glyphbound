import greenfoot.*;

/**
 * IntroWorld - the opening cutscene: 8 scenes, each one a NARRATION TEXT card followed
 * by its PICTURE.
 *
 *   text 1 (5 s) -> picture 1 (3 s) -> text 2 (5 s) -> picture 2 (3 s) -> ... -> picture 8 (3 s)
 *
 * Pictures are images/intro/intro1.png ... intro8.png. The narration is in SCENE_TEXT below
 * (edit the words there). Every change fades in. After the last picture the game continues to
 * 'nextStage' (the text prolog). ENTER skips the whole cutscene.
 *
 * Timing uses the real clock, so it stays 3 s / 5 s even if the Greenfoot speed slider moves.
 */
public class IntroWorld extends MenuWorld {

    private static final long PICTURE_MS = 3000;     // each picture: 3 seconds
    private static final long TEXT_MS = 5000;        // each text card: 5 seconds
    private static final long FADE_MS = 700;         // fade-in at the start of every picture / text

    /** The narration shown after each picture. One inner array = one scene. "" = blank line. */
    private static final String[][] SCENE_TEXT = {
        // Scene 1
        {
            "Di sebuah desa pesisir yang damai, hiduplah sebuah keluarga.",
            "Raden Kalifatullah dan adiknya, Dyah Sekar,",
            "tumbuh bahagia dalam pelukan kedua orang tua mereka.",
            "",
            "Namun kedamaian itu tak akan bertahan lama...",
            "Hingga pada suatu malam..."
        },
        // Scene 2
        {
            "Malam itu terasa begitu sunyi.",
            "Hanya deburan ombak dan cahaya obor yang menemani desa.",
            "",
            "Tak seorang pun menyadari bahaya yang mengintai",
            "di balik gelapnya lautan..."
        },
        // Scene 3
        {
            "Tiba-tiba, armada kapal Portugis muncul dari kegelapan.",
            "Pasukan bersenjata menyerbu pantai tanpa ampun,",
            "membakar rumah tempat Raden dan Dyah tumbuh besar.",
            "",
            "Dalam sekejap, desa yang damai berubah menjadi lautan api."
        },
        // Scene 4
        {
            "Dengan sisa tenaga terakhir, sang ayah dan ibu",
            "memanggil kedua anak mereka.",
            "",
            "\"Pergilah! Jangan biarkan mereka menemukan kalian.\"",
            "",
            "Mereka menitipkan Glif kuno, pusaka leluhur",
            "yang menyimpan kekuatan Nusantara."
        },
        // Scene 5
        {
            "Raden dan Dyah menangis di sisi kedua orang tua",
            "yang telah tiada.",
            "",
            "Namun duka tak memberi mereka waktu.",
            "Derap langkah para penjajah semakin dekat...",
            "Mereka harus pergi. Sekarang juga."
        },
        // Scene 6
        {
            "Dengan hati yang hancur dan Glif di genggaman,",
            "mereka berlari menembus lebatnya hutan.",
            "",
            "Di belakang mereka, desa yang mereka cintai",
            "perlahan menjadi abu."
        },
        // Scene 7
        {
            "Keesokan harinya, desa itu bukan lagi milik mereka.",
            "",
            "Bendera Portugis berkibar di atas puing-puing,",
            "dan tanah kelahiran Raden dan Dyah kini dijadikan",
            "markas sementara para penjajah."
        },
        // Scene 8
        {
            "Raden dan Dyah mencari perlindungan di desa terdekat.",
            "",
            "Dengan Glif yang masih hangat di tangan, mereka bertanya",
            "kepada para penduduk: apa rahasia di balik Glif ini?",
            "",
            "Perjalanan mereka untuk melindungi Nusantara pun dimulai."
        }
    };

    private final int sceneCount = SCENE_TEXT.length;
    private final GreenfootImage[] frames;           // frames[2k] = picture k, frames[2k+1] = text k
    private final long[] startAt;                    // when each frame begins (ms after the start)
    private final long totalMs;
    private final int nextStage;

    private long startTime = -1;                     // set on the first act(), so pressing Run starts the clock
    private int shownIndex = -1;
    private boolean fading = false;

    public IntroWorld(int nextStage) {
        this.nextStage = nextStage;
        frames = new GreenfootImage[sceneCount * 2];
        startAt = new long[sceneCount * 2];

        long t = 0;
        for (int i = 0; i < sceneCount; i++) {
            frames[i * 2] = makeTextFrame(SCENE_TEXT[i]);
            startAt[i * 2] = t;
            t += TEXT_MS;

            frames[i * 2 + 1] = makePictureFrame("intro/intro" + (i + 1) + ".png");
            startAt[i * 2 + 1] = t;
            t += PICTURE_MS;
        }
        totalMs = t;
        setBackground(blackScreen());
    }

    // ---------------------------------------------------------------- building the frames

    /** Centre a picture on a black 800x500 screen and add the small skip hint. */
    private GreenfootImage makePictureFrame(String file) {
        GreenfootImage screen = blackScreen();
        GreenfootImage pic = new GreenfootImage(file);
        int x = (GameState.WIDTH - pic.getWidth()) / 2;
        int y = (GameState.HEIGHT - pic.getHeight()) / 2;
        screen.drawImage(pic, x, y);

        Color hint = new Color(200, 200, 200);
        if (pic.getWidth() < GameState.WIDTH) {
            // narrow picture: the hint goes in the black bar on the right
            int cx = (x + pic.getWidth() + GameState.WIDTH) / 2;
            Gfx.text(screen, "ENTER", 14, hint, cx, 462);
            Gfx.text(screen, "lewati", 14, hint, cx, 478);
        } else {
            // wide picture: the hint goes in the black bar at the bottom
            Gfx.text(screen, "ENTER = lewati", 14, hint, GameState.WIDTH / 2, y + pic.getHeight() + 4);
        }
        return screen;
    }

    /** A dark parchment card with a golden border and the narration centred on it. */
    private GreenfootImage makeTextFrame(String[] lines) {
        GreenfootImage card = new GreenfootImage(GameState.WIDTH, GameState.HEIGHT);
        card.setColor(new Color(35, 24, 18));
        card.fillRect(0, 0, GameState.WIDTH, GameState.HEIGHT);
        card.setColor(new Color(200, 160, 70));
        card.drawRect(14, 14, GameState.WIDTH - 29, GameState.HEIGHT - 29);
        card.drawRect(18, 18, GameState.WIDTH - 37, GameState.HEIGHT - 37);

        int lineHeight = 36;
        int top = (GameState.HEIGHT - lines.length * lineHeight) / 2 - 6;
        for (int i = 0; i < lines.length; i++) {
            Gfx.text(card, lines[i], 22, Color.WHITE, GameState.WIDTH / 2, top + i * lineHeight);
        }
        Gfx.text(card, "ENTER = lewati", 14, new Color(160, 140, 100), GameState.WIDTH / 2, GameState.HEIGHT - 44);
        return card;
    }

    private GreenfootImage blackScreen() {
        GreenfootImage img = new GreenfootImage(GameState.WIDTH, GameState.HEIGHT);
        img.setColor(Color.BLACK);
        img.fillRect(0, 0, GameState.WIDTH, GameState.HEIGHT);
        return img;
    }

    // ---------------------------------------------------------------- running the cutscene

    public void act() {
        if (startTime < 0) startTime = System.currentTimeMillis();

        long elapsed = System.currentTimeMillis() - startTime;
        if (elapsed >= totalMs) {                    // every picture and text has had its time
            finish();
            return;
        }

        // which frame are we in right now?
        int index = 0;
        while (index + 1 < frames.length && elapsed >= startAt[index + 1]) index++;

        long inFrame = elapsed - startAt[index];
        if (inFrame < FADE_MS) {
            // fade the new frame in over the previous one (or over black at the very start)
            GreenfootImage base = (index == 0) ? blackScreen() : new GreenfootImage(frames[index - 1]);
            GreenfootImage top = new GreenfootImage(frames[index]);
            top.setTransparency((int) (255 * inFrame / FADE_MS));
            base.drawImage(top, 0, 0);
            setBackground(base);
            fading = true;
        } else if (index != shownIndex || fading) {
            setBackground(frames[index]);            // fade finished: show the clean frame once
            fading = false;
        }
        shownIndex = index;

        super.act();                                 // ENTER handling (skip)
    }

    /** ENTER = skip the cutscene. */
    protected void onConfirm() {
        finish();
    }

    private void finish() {
        Greenfoot.setWorld(GameState.buildStage(nextStage));
    }
}
