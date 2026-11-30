import greenfoot.*;

/**
 * SettingsWorld - in-game settings menu.
 * Lets the player adjust Background Music & Sound Effects volume,
 * restart combat (when in BattleWorld), exit a ruin (when in ExplorationWorld),
 * or return to the Start Menu (TitleWorld).
 */
public class SettingsWorld extends MenuWorld {

    private final World back;
    private boolean escWasDown = true;

    private Button bgmMinus, bgmPlus, sfxMinus, sfxPlus;
    private Button restartBtn, exitRuinBtn, menuBtn, backBtn;

    public SettingsWorld(World back) {
        this.back = back;
        redraw();
    }

    private void redraw() {
        removeObjects(getObjects(Actor.class));
        bgmMinus = bgmPlus = sfxMinus = sfxPlus = null;
        restartBtn = exitRuinBtn = menuBtn = backBtn = null;

        GreenfootImage bg = new GreenfootImage(GameState.WIDTH, GameState.HEIGHT);
        bg.setColor(new Color(28, 20, 16));
        bg.fillRect(0, 0, GameState.WIDTH, GameState.HEIGHT);
        bg.setColor(new Color(200, 160, 70));
        bg.drawRect(14, 14, GameState.WIDTH - 29, GameState.HEIGHT - 29);
        bg.drawRect(18, 18, GameState.WIDTH - 37, GameState.HEIGHT - 37);

        Gfx.text(bg, "PENGATURAN", 32, new Color(255, 220, 120), GameState.WIDTH / 2, 42);

        drawVolumeRow(bg, "Musik Latar (BGM)", Sfx.getMusicVolume(), 130);
        drawVolumeRow(bg, "Efek Suara (SFX)", Sfx.getSfxVolume(), 205);

        setBackground(bg);

        bgmMinus = new Button("-", 44, 34);
        bgmPlus  = new Button("+", 44, 34);
        addObject(bgmMinus, 340, 148);
        addObject(bgmPlus,  610, 148);

        sfxMinus = new Button("-", 44, 34);
        sfxPlus  = new Button("+", 44, 34);
        addObject(sfxMinus, 340, 223);
        addObject(sfxPlus,  610, 223);

        int y = 305;

        if (back instanceof BattleWorld) {
            restartBtn = new Button("Ulang Pertarungan", 260, 40);
            addObject(restartBtn, GameState.WIDTH / 2, y);
            y += 54;
        } else if (back instanceof ExplorationWorld) {
            exitRuinBtn = new Button("Keluar Reruntuhan", 260, 40);
            addObject(exitRuinBtn, GameState.WIDTH / 2, y);
            y += 54;
        }

        if (!(back instanceof TitleWorld)) {
            menuBtn = new Button("Menu Awal", 260, 40);
            addObject(menuBtn, GameState.WIDTH / 2, y);
            y += 54;
        }

        backBtn = new Button("Kembali", 260, 40);
        addObject(backBtn, GameState.WIDTH / 2, Math.max(y, 445));
    }

    private void drawVolumeRow(GreenfootImage bg, String label, int vol, int y) {
        Gfx.text(bg, label, 20, new Color(240, 225, 195), 215, y + 14);
        int barX = 375, barY = y + 6, barW = 200, barH = 18;
        bg.setColor(new Color(55, 42, 34));
        bg.fillRect(barX, barY, barW, barH);
        bg.setColor(new Color(210, 165, 65));
        bg.fillRect(barX, barY, barW * vol / 100, barH);
        bg.setColor(new Color(200, 160, 70));
        bg.drawRect(barX, barY, barW, barH);
        Gfx.text(bg, vol + "%", 16, Color.WHITE, barX + barW / 2, barY + barH / 2 - 1);
    }

    @Override
    public void act() {
        super.act();
        Sfx.music(back instanceof BattleWorld ? Sfx.MUSIC_BATTLE : Sfx.MUSIC_CALM);

        boolean escDown = Greenfoot.isKeyDown("escape");
        if (escDown && !escWasDown) {
            close();
            return;
        }
        escWasDown = escDown;

        if (Greenfoot.mouseClicked(null)) {
            MouseInfo mi = Greenfoot.getMouseInfo();
            if (mi == null) return;
            int mx = mi.getX(), my = mi.getY();

            if (bgmMinus != null && bgmMinus.hit(mx, my)) {
                Sfx.setMusicVolume(Sfx.getMusicVolume() - 10);
                Sfx.play(Sfx.CLICK);
                redraw();
            } else if (bgmPlus != null && bgmPlus.hit(mx, my)) {
                Sfx.setMusicVolume(Sfx.getMusicVolume() + 10);
                Sfx.play(Sfx.CLICK);
                redraw();
            } else if (sfxMinus != null && sfxMinus.hit(mx, my)) {
                Sfx.setSfxVolume(Sfx.getSfxVolume() - 10);
                Sfx.play(Sfx.CLICK);
                redraw();
            } else if (sfxPlus != null && sfxPlus.hit(mx, my)) {
                Sfx.setSfxVolume(Sfx.getSfxVolume() + 10);
                Sfx.play(Sfx.CLICK);
                redraw();
            } else if (restartBtn != null && restartBtn.hit(mx, my)) {
                Sfx.play(Sfx.CLICK);
                ((BattleWorld) back).restartBattle();
            } else if (exitRuinBtn != null && exitRuinBtn.hit(mx, my)) {
                Sfx.play(Sfx.CLICK);
                Sfx.stopWalking();
                Greenfoot.setWorld(new MyWorld(GameState.getReturnArea(), GameState.getReturnX(), GameState.getReturnY()));
            } else if (menuBtn != null && menuBtn.hit(mx, my)) {
                Sfx.play(Sfx.CLICK);
                Sfx.stopWalking();
                Greenfoot.setWorld(new TitleWorld());
            } else if (backBtn != null && backBtn.hit(mx, my)) {
                Sfx.play(Sfx.CLICK);
                close();
            }
        }
    }

    @Override
    protected void onConfirm() {
        close();
    }

    private void close() {
        Greenfoot.setWorld(back);
    }
}
