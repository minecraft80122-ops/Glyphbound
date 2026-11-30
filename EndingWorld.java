import greenfoot.*;

/**
 * EndingWorld - the final screens of the game, shown after the Portuguese Captain is defeated.
 *
 *   page 1: picture end1.jpg + a line of story text under it
 *   page 2: picture end2.jpg + a line of story text under it
 *   page 3: the credits card (game title, thanks, the team)
 *
 * ENTER moves to the next page. After the last page the game returns to the title screen.
 * Every page fades in over the previous one (same trick as IntroWorld).
 *
 * This class EXTENDS MenuWorld, so it inherits the world size (800x500) and the music
 * handling. We override act() because we need our own "ENTER was just pressed" check:
 * the parent's version is made for screens that leave immediately after one press.
 */
public class EndingWorld extends MenuWorld {

    private static final long FADE_MS = 700;           // fade-in time of every page

    // ---- the story captions shown under the two pictures (edit the words here) ----
    private static final String[][] CAPTIONS = {
        {
            "Tiga Glif bersatu: Air, Surya, dan Bayangan.",
            "Segel Benteng Portugis pecah dan Sang Kapten tumbang."
        },
        {
            "Kapal-kapal Portugis mundur ke lautan.",
            "Raden dan Dyah dikenang sebagai pelindung Nusantara."
        }
    };

    private static final String[] PICTURES = { "end/end1.jpg", "end/end2.jpg" };

    // ---- the team (shown on the credits card) ----
    private static final String[] TEAM = {
        "412025015  Enrico Abner Setiawan",
        "412025029  Justin Augusto Liusri",
        "412025036  Christian Gunawan Kusnandar"
    };

    private final GreenfootImage[] pages;               // every page is pre-drawn once (fast to show)
    private int pageIndex = 0;
    private long pageStart = -1;                        // clock reading when the current page began
    private boolean enterWasDown = true;                // true at first, so the ENTER that brought us here is ignored
    private boolean fading = true;

    public EndingWorld() {
        // Build all pages now. Picture pages first, then the credits card.
        pages = new GreenfootImage[PICTURES.length + 1];
        for (int i = 0; i < PICTURES.length; i++) {
            pages[i] = makePicturePage(PICTURES[i], CAPTIONS[i]);
        }
        pages[PICTURES.length] = makeCreditsPage();
        setBackground(blackScreen());
    }

    // ---------------------------------------------------------------- building the pages

    /** The picture scaled to 800x450 on top, and a black band with the caption lines underneath. */
    private GreenfootImage makePicturePage(String file, String[] caption) {
        GreenfootImage screen = blackScreen();

        GreenfootImage pic = new GreenfootImage(file);
        pic.scale(GameState.WIDTH, 450);                // the source is 1024x576 (16:9), so this keeps the shape
        screen.drawImage(pic, 0, 0);

        // two caption lines inside the black band (y 450..500)
        for (int i = 0; i < caption.length; i++) {
            Gfx.text(screen, caption[i], 16, Color.WHITE, GameState.WIDTH / 2, 454 + i * 20);
        }
        Gfx.text(screen, "ENTER", 12, new Color(200, 160, 70), GameState.WIDTH - 36, 482);
        return screen;
    }

    /** Dark parchment card with a golden border, same look as StoryWorld. */
    private GreenfootImage makeCreditsPage() {
        GreenfootImage card = new GreenfootImage(GameState.WIDTH, GameState.HEIGHT);
        card.setColor(new Color(35, 24, 18));
        card.fillRect(0, 0, GameState.WIDTH, GameState.HEIGHT);
        card.setColor(new Color(200, 160, 70));
        card.drawRect(14, 14, GameState.WIDTH - 29, GameState.HEIGHT - 29);
        card.drawRect(18, 18, GameState.WIDTH - 37, GameState.HEIGHT - 37);

        int cx = GameState.WIDTH / 2;
        Gfx.text(card, "TAMAT", 24, new Color(200, 160, 70), cx, 60);
        Gfx.text(card, "GLYPHBOUND", 54, new Color(255, 220, 120), cx, 95);
        Gfx.text(card, "Legenda Demak", 22, Color.WHITE, cx, 160);

        Gfx.text(card, "Terima kasih sudah bermain!", 22, Color.WHITE, cx, 215);

        Gfx.text(card, "Dibuat oleh", 18, new Color(200, 160, 70), cx, 275);
        for (int i = 0; i < TEAM.length; i++) {
            Gfx.text(card, TEAM[i], 20, Color.WHITE, cx, 305 + i * 30);
        }

        Gfx.text(card, "Tekan ENTER untuk kembali ke menu utama", 18, Color.YELLOW, cx, 438);
        return card;
    }

    private GreenfootImage blackScreen() {
        GreenfootImage img = new GreenfootImage(GameState.WIDTH, GameState.HEIGHT);
        img.setColor(Color.BLACK);
        img.fillRect(0, 0, GameState.WIDTH, GameState.HEIGHT);
        return img;
    }

    // ---------------------------------------------------------------- running the ending

    /** Runs every frame: keeps the music going, fades the page in, and watches for ENTER. */
    public void act() {
        Sfx.music(musicTrack());

        if (pageStart < 0) pageStart = System.currentTimeMillis();   // clock starts on the first frame
        showPage();

        // "Edge detection": react only to the moment ENTER goes from up to down,
        // so holding the key down does not skip every page.
        countFrame();                                    // keeps MenuWorld's tap timer running
        boolean enterDown = Controls.isDown("enter");
        if (enterDown && !enterWasDown) {
            onConfirm();
        } else if (tapped()) {
            onConfirm();                                 // touch: tap the screen = ENTER
        }
        enterWasDown = enterDown;
    }

    /** Draw the current page; during the first moments it is blended over the previous one. */
    private void showPage() {
        long inPage = System.currentTimeMillis() - pageStart;
        if (inPage < FADE_MS) {
            GreenfootImage base = (pageIndex == 0) ? blackScreen() : new GreenfootImage(pages[pageIndex - 1]);
            GreenfootImage top = new GreenfootImage(pages[pageIndex]);
            top.setTransparency((int) (255 * inPage / FADE_MS));
            base.drawImage(top, 0, 0);
            setBackground(base);
            fading = true;
        } else if (fading) {
            setBackground(pages[pageIndex]);             // fade finished: show the clean page once
            fading = false;
        }
    }

    /** ENTER: next page; after the last one go back to the title screen. */
    protected void onConfirm() {
        if (pageIndex < pages.length - 1) {
            pageIndex++;
            pageStart = System.currentTimeMillis();      // restart the fade for the new page
            fading = true;
            Sfx.play(Sfx.CLICK);
        } else {
            Greenfoot.setWorld(GameState.buildStage(GameState.STAGE_TITLE));
        }
    }
}
